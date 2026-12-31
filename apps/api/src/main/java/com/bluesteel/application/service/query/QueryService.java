package com.bluesteel.application.service.query;

import com.bluesteel.application.model.ingestion.EntityContext;
import com.bluesteel.application.model.query.Citation;
import com.bluesteel.application.model.query.QueryLogEntry;
import com.bluesteel.application.model.query.QueryResponse;
import com.bluesteel.application.port.in.query.AnswerQueryUseCase;
import com.bluesteel.application.port.out.campaign.CampaignMembershipPort;
import com.bluesteel.application.port.out.campaign.CampaignRepository;
import com.bluesteel.application.port.out.cost.LlmCostAccountingPort;
import com.bluesteel.application.port.out.embedding.EmbeddingPort;
import com.bluesteel.application.port.out.query.QueryAnsweringPort;
import com.bluesteel.application.port.out.query.QueryContextRetrievalPort;
import com.bluesteel.application.port.out.query.QueryDeadlinePort;
import com.bluesteel.application.port.out.query.QueryLogRepository;
import com.bluesteel.domain.campaign.Campaign;
import com.bluesteel.domain.exception.CostCapExceededException;
import com.bluesteel.domain.exception.QueryTimeoutException;
import com.bluesteel.domain.exception.UnauthorizedException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Answers a free-text question against a campaign's world state for any campaign member, enforcing
 * a hard synchronous deadline (D-052). Embeds the question, retrieves the top-N most similar
 * committed entity-version snapshots (D-062, D-034), then delegates to the answering port on the
 * dedicated bounded query executor.
 *
 * <p>Known cost-cap limits, accepted for the single-instance free-tier deployment (D-096): the
 * daily cap check is read-then-act, so concurrent queries may overshoot the cap by the calls
 * admitted before their cost is recorded — bounded by the query executor's pool plus queue and by
 * the per-user rate limit. On timeout the future is cancelled, but the blocking LLM call is not
 * interrupted: it completes on its pool thread and still records its cost (the spend was genuinely
 * incurred).
 */
@Service
public class QueryService implements AnswerQueryUseCase {

  private static final Logger log = LoggerFactory.getLogger(QueryService.class);

  private final CampaignMembershipPort membershipPort;
  private final CampaignRepository campaignRepository;
  private final EmbeddingPort embeddingPort;
  private final QueryContextRetrievalPort retrievalPort;
  private final QueryAnsweringPort queryAnsweringPort;
  private final LlmCostAccountingPort costAccountingPort;
  private final QueryLogRepository queryLogRepository;
  private final Executor queryExecutor;
  private final QueryDeadlinePort queryDeadlinePort;
  private final int timeoutSeconds;
  private final int topN;
  private final double dailyCapUsd;

  public QueryService(
      CampaignMembershipPort membershipPort,
      CampaignRepository campaignRepository,
      EmbeddingPort embeddingPort,
      QueryContextRetrievalPort retrievalPort,
      QueryAnsweringPort queryAnsweringPort,
      LlmCostAccountingPort costAccountingPort,
      QueryLogRepository queryLogRepository,
      @Qualifier("queryTaskExecutor") Executor queryExecutor,
      QueryDeadlinePort queryDeadlinePort,
      @Value("${query.timeout-seconds:20}") int timeoutSeconds,
      @Value("${query.retrieval.top-n:8}") int topN,
      @Value("${query.cost-cap.daily-usd:1.00}") double dailyCapUsd) {
    this.membershipPort = membershipPort;
    this.campaignRepository = campaignRepository;
    this.embeddingPort = embeddingPort;
    this.retrievalPort = retrievalPort;
    this.queryAnsweringPort = queryAnsweringPort;
    this.costAccountingPort = costAccountingPort;
    this.queryLogRepository = queryLogRepository;
    this.queryExecutor = queryExecutor;
    this.queryDeadlinePort = queryDeadlinePort;
    this.timeoutSeconds = timeoutSeconds;
    this.topN = topN;
    this.dailyCapUsd = dailyCapUsd;
  }

  @Override
  public QueryResponse answer(UUID campaignId, UUID callerId, String question) {
    log.info("Answering query campaignId={} callerId={}", campaignId, callerId);

    membershipPort
        .resolveRole(campaignId, callerId)
        .orElseThrow(() -> new UnauthorizedException("Caller is not a member of this campaign"));

    MDC.put("user_id", callerId.toString());
    MDC.put("campaign_id", campaignId.toString());
    try {
      double currentDailyCostUsd = costAccountingPort.currentDailyCostUsd();
      if (currentDailyCostUsd >= dailyCapUsd) {
        log.warn(
            "Query cost cap tripped callerId={} campaignId={} currentDailyCostUsd={} dailyCapUsd={}",
            callerId,
            campaignId,
            currentDailyCostUsd,
            dailyCapUsd);
        throw new CostCapExceededException();
      }

      QueryDeadlinePort.Operation deadline = queryDeadlinePort.open(timeoutSeconds);
      long deadlineNanos = System.nanoTime() + TimeUnit.SECONDS.toNanos(timeoutSeconds);
      Map<String, String> mdc = MDC.getCopyOfContextMap();
      CompletableFuture<float[]> embeddingFuture =
          CompletableFuture.supplyAsync(
              () -> {
                if (mdc != null) {
                  MDC.setContextMap(mdc);
                }
                try {
                  return deadline.call(() -> embeddingPort.embed(question));
                } finally {
                  MDC.clear();
                }
              },
              queryExecutor);
      CompletableFuture<?> activeFuture = embeddingFuture;
      try {
        float[] questionEmbedding = embeddingFuture.get(timeoutSeconds, TimeUnit.SECONDS);
        List<EntityContext> context =
            retrievalPort.retrieveRelevantContext(campaignId, questionEmbedding, topN);
        Campaign campaign =
            campaignRepository
                .findById(campaignId)
                .orElseThrow(() -> new IllegalStateException("Campaign not found: " + campaignId));
        CompletableFuture<QueryResponse> future =
            CompletableFuture.supplyAsync(
                () -> {
                  if (mdc != null) {
                    MDC.setContextMap(mdc);
                  }
                  try {
                    return deadline.call(
                        () ->
                            queryAnsweringPort.answer(
                                question, context, campaign.contentLanguage()));
                  } finally {
                    MDC.clear();
                  }
                },
                queryExecutor);
        activeFuture = future;
        long remainingNanos = deadlineNanos - System.nanoTime();
        if (remainingNanos <= 0) {
          throw new TimeoutException("Query deadline elapsed before answer generation");
        }
        QueryResponse response = future.get(remainingNanos, TimeUnit.NANOSECONDS);
        log.info("Answered query campaignId={} callerId={}", campaignId, callerId);
        QueryResponse grounded = withGroundedCitations(response, context, campaignId);
        persistLog(campaignId, callerId, question, grounded);
        return grounded;
      } catch (TimeoutException e) {
        deadline.cancel();
        activeFuture.cancel(true);
        throw new QueryTimeoutException();
      } catch (ExecutionException e) {
        Throwable cause = e.getCause();
        if (cause instanceof RuntimeException re) {
          throw re;
        }
        throw new IllegalStateException("Query answering failed", cause);
      } catch (InterruptedException e) {
        deadline.cancel();
        activeFuture.cancel(true);
        Thread.currentThread().interrupt();
        throw new IllegalStateException("Query answering was interrupted", e);
      }
    } finally {
      MDC.remove("user_id");
      MDC.remove("campaign_id");
    }
  }

  /**
   * Drops any citation whose session is not among the retrieved context: the LLM may only cite
   * sessions it was given, so an unknown session id is a hallucination that would otherwise resolve
   * to a broken citation link (D-003).
   */
  private QueryResponse withGroundedCitations(
      QueryResponse response, List<EntityContext> context, UUID campaignId) {
    Set<UUID> retrievedSessions =
        context.stream().map(EntityContext::sessionId).collect(Collectors.toSet());
    List<Citation> grounded =
        response.citations().stream()
            .filter(citation -> retrievedSessions.contains(citation.sessionId()))
            .toList();
    if (grounded.size() != response.citations().size()) {
      log.warn(
          "Dropped {} ungrounded citation(s) from query answer campaignId={}",
          response.citations().size() - grounded.size(),
          campaignId);
      return new QueryResponse(response.answer(), grounded);
    }
    return response;
  }

  /**
   * Records a successful grounded answer in the Q&amp;A log (D-058). Persistence never affects the
   * answer path: a log-write failure is caught, logged at ERROR, and swallowed so the caller still
   * receives the answer. Only reached on success — timeouts and cost-cap trips throw earlier.
   */
  private void persistLog(UUID campaignId, UUID callerId, String question, QueryResponse grounded) {
    try {
      queryLogRepository.save(
          new QueryLogEntry(
              UUID.randomUUID(),
              campaignId,
              callerId,
              question,
              grounded.answer(),
              grounded.citations(),
              Instant.now()));
    } catch (RuntimeException e) {
      log.error(
          "Failed to persist Q&A log entry campaignId={} callerId={} exception_type={}",
          campaignId,
          callerId,
          e.getClass().getName());
    }
  }
}
