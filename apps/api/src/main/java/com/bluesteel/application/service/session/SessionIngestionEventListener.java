package com.bluesteel.application.service.session;

import com.bluesteel.application.event.SessionSubmittedEvent;
import com.bluesteel.application.model.ingestion.ConflictWarning;
import com.bluesteel.application.model.ingestion.ExtractionResult;
import com.bluesteel.application.model.ingestion.ResolvedEntity;
import com.bluesteel.application.port.out.campaign.CampaignRepository;
import com.bluesteel.application.port.out.session.NarrativeBlockRepository;
import com.bluesteel.application.port.out.session.SessionRepository;
import com.bluesteel.domain.campaign.Campaign;
import com.bluesteel.domain.exception.GeminiQuotaExceededException;
import com.bluesteel.domain.exception.LlmOutputTruncatedException;
import com.bluesteel.domain.exception.StaleSessionAttemptException;
import com.bluesteel.domain.session.NarrativeBlock;
import com.bluesteel.domain.session.Session;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Async listener that drives a submitted session through the ingestion pipeline. Failures inside
 * stage dispatch and each stage boundary are recorded by this listener before the original pipeline
 * failure is propagated.
 */
@Component
public class SessionIngestionEventListener {

  private static final Logger log = LoggerFactory.getLogger(SessionIngestionEventListener.class);
  private static final String EXTRACTION_FAILED = "EXTRACTION_FAILED";
  private static final String ENTITY_RESOLUTION_FAILED = "ENTITY_RESOLUTION_FAILED";
  private static final String CONFLICT_DETECTION_FAILED = "CONFLICT_DETECTION_FAILED";
  private static final String DIFF_GENERATION_FAILED = "DIFF_GENERATION_FAILED";
  private static final String PIPELINE_DISPATCH_FAILED = "PIPELINE_DISPATCH_FAILED";
  private static final String GEMINI_QUOTA_EXCEEDED = "GEMINI_QUOTA_EXCEEDED";
  private static final String LLM_OUTPUT_TRUNCATED = "LLM_OUTPUT_TRUNCATED";

  private final SessionRepository sessionRepository;
  private final NarrativeBlockRepository narrativeBlockRepository;
  private final CampaignRepository campaignRepository;
  private final ExtractionPipelineService extractionPipelineService;
  private final EntityResolutionService entityResolutionService;
  private final ConflictDetectionService conflictDetectionService;
  private final DiffGenerationService diffGenerationService;
  private final TaskExecutor applicationTaskExecutor;

  public SessionIngestionEventListener(
      SessionRepository sessionRepository,
      NarrativeBlockRepository narrativeBlockRepository,
      CampaignRepository campaignRepository,
      ExtractionPipelineService extractionPipelineService,
      EntityResolutionService entityResolutionService,
      ConflictDetectionService conflictDetectionService,
      DiffGenerationService diffGenerationService,
      TaskExecutor applicationTaskExecutor) {
    this.sessionRepository = sessionRepository;
    this.narrativeBlockRepository = narrativeBlockRepository;
    this.campaignRepository = campaignRepository;
    this.extractionPipelineService = extractionPipelineService;
    this.entityResolutionService = entityResolutionService;
    this.conflictDetectionService = conflictDetectionService;
    this.diffGenerationService = diffGenerationService;
    this.applicationTaskExecutor = applicationTaskExecutor;
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
  public void onSessionSubmitted(SessionSubmittedEvent event) {
    log.info("Received SessionSubmittedEvent for session {} after commit.", event.sessionId());
    try {
      applicationTaskExecutor.execute(
          () -> {
            log.info("Executing pipeline thread for session {}", event.sessionId());
            try {
              runPipeline(event);
            } catch (StaleSessionAttemptException ignored) {
              log.debug(
                  "Aborted stale session ingestion attempt sessionId={} attemptId={}",
                  event.sessionId(),
                  event.attemptId());
            } catch (Exception e) {
              log.error(
                  "Execution failed inside pipeline thread sessionId={} exception_type={}",
                  event.sessionId(),
                  e.getClass().getName());
            }
          });
    } catch (RuntimeException dispatchFailure) {
      recordDispatchFailure(event, dispatchFailure);
    }
  }

  private void runPipeline(SessionSubmittedEvent event) throws Exception {
    if (!event.attemptAlreadyClaimed()) {
      int claimed = sessionRepository.claimInitialAttempt(event.sessionId(), event.attemptId());
      if (claimed != 1) {
        log.warn(
            "Ignored duplicate or stale session submission sessionId={} attemptId={}",
            event.sessionId(),
            event.attemptId());
        return;
      }
    }

    Session session =
        sessionRepository
            .findById(event.sessionId())
            .orElseThrow(
                () ->
                    new IllegalStateException(
                        "Session not found for submitted event: " + event.sessionId()));

    if (event.attemptAlreadyClaimed()
        && (session.status() != com.bluesteel.domain.session.SessionStatus.PROCESSING
            || !Objects.equals(session.attemptId(), event.attemptId()))) {
      log.warn(
          "Ignored stale retry dispatch sessionId={} attemptId={}",
          event.sessionId(),
          event.attemptId());
      return;
    }

    NarrativeBlock block;
    Campaign campaign;
    try {
      block =
          narrativeBlockRepository
              .findBySessionId(event.sessionId())
              .orElseThrow(
                  () ->
                      new IllegalStateException(
                          "NarrativeBlock not found for session: " + event.sessionId()));

      campaign =
          campaignRepository
              .findById(session.campaignId())
              .orElseThrow(
                  () ->
                      new IllegalStateException(
                          "Campaign not found for session: " + event.sessionId()));
    } catch (Exception e) {
      log.error(
          "Pipeline dispatch failed before session load sessionId={} exception_type={}",
          event.sessionId(),
          e.getClass().getName());
      recordFailure(session, PIPELINE_DISPATCH_FAILED, "PIPELINE_DISPATCH", event.attemptId(), e);
      throw e;
    }

    String contentLanguage = campaign.contentLanguage();

    ExtractionResult extractionResult;
    try {
      extractionResult =
          extractionPipelineService.run(session, block.rawSummaryText(), contentLanguage);
    } catch (Exception e) {
      if (e instanceof StaleSessionAttemptException) {
        throw e;
      }
      recordFailure(session, EXTRACTION_FAILED, "EXTRACTION", event.attemptId(), e);
      throw e;
    }

    List<ResolvedEntity> resolved;
    try {
      resolved = entityResolutionService.run(session, extractionResult);
    } catch (Exception e) {
      if (e instanceof StaleSessionAttemptException) {
        throw e;
      }
      recordFailure(session, ENTITY_RESOLUTION_FAILED, "ENTITY_RESOLUTION", event.attemptId(), e);
      throw e;
    }

    List<ConflictWarning> conflicts;
    try {
      conflicts =
          conflictDetectionService.run(session, extractionResult, resolved, contentLanguage);
    } catch (Exception e) {
      if (e instanceof StaleSessionAttemptException) {
        throw e;
      }
      recordFailure(session, CONFLICT_DETECTION_FAILED, "CONFLICT_DETECTION", event.attemptId(), e);
      throw e;
    }

    try {
      diffGenerationService.run(session, extractionResult, resolved, conflicts);
    } catch (Exception e) {
      if (e instanceof StaleSessionAttemptException) {
        throw e;
      }
      recordFailure(session, DIFF_GENERATION_FAILED, "DIFF_GENERATION", event.attemptId(), e);
      throw e;
    }
  }

  private void recordDispatchFailure(SessionSubmittedEvent event, RuntimeException failure) {
    try {
      int updated =
          sessionRepository.saveFailureAttempt(
              event.sessionId(), event.attemptId(), PIPELINE_DISPATCH_FAILED, "DISPATCH");
      if (updated != 1) {
        log.warn(
            "Ignored stale dispatch failure sessionId={} attemptId={}",
            event.sessionId(),
            event.attemptId());
        return;
      }
      log.error(
          "Could not dispatch session ingestion sessionId={} failureCode={} exception_type={}",
          event.sessionId(),
          PIPELINE_DISPATCH_FAILED,
          failure.getClass().getName());
    } catch (RuntimeException persistenceFailure) {
      persistenceFailure.addSuppressed(failure);
      log.error(
          "Could not record session dispatch failure sessionId={} failureCode={} exception_type={}",
          event.sessionId(),
          PIPELINE_DISPATCH_FAILED,
          persistenceFailure.getClass().getName());
    }
  }

  private void recordFailure(
      Session session,
      String failureCode,
      String failureStage,
      UUID attemptId,
      Exception originalFailure)
      throws Exception {
    String recordedFailureCode =
        originalFailure instanceof GeminiQuotaExceededException
            ? GEMINI_QUOTA_EXCEEDED
            : originalFailure instanceof LlmOutputTruncatedException
                ? LLM_OUTPUT_TRUNCATED
                : failureCode;
    int updated;
    try {
      updated =
          sessionRepository.saveFailureAttempt(
              session.id(), attemptId, recordedFailureCode, failureStage);
    } catch (Exception persistenceFailure) {
      persistenceFailure.addSuppressed(originalFailure);
      log.error(
          "Failed to persist pipeline failure sessionId={} failureCode={} "
              + "pipelineFailure={} persistenceFailure={}",
          session.id(),
          recordedFailureCode,
          originalFailure.getClass().getName(),
          persistenceFailure.getClass().getName());
      throw persistenceFailure;
    }
    if (updated != 1) {
      throw new StaleSessionAttemptException();
    }
    session.markFailed(recordedFailureCode);
    log.error(
        "Pipeline stage failed sessionId={} failureCode={} exception_type={}",
        session.id(),
        recordedFailureCode,
        originalFailure.getClass().getName());
    throw originalFailure;
  }
}
