package com.bluesteel.adapters.out.ai;

import com.bluesteel.application.port.out.embedding.EmbeddingPort;
import com.bluesteel.application.port.out.session.SessionRepository;
import com.bluesteel.config.LlmCostLogger;
import com.bluesteel.domain.session.Session;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Real embedding adapter using Spring AI {@link EmbeddingModel}. Active on {@code llm-real} or
 * {@code llm-ollama} profiles; the active model is auto-configured per profile in {@link AiConfig}
 * (D-088, D-093). ERROR-logs and rethrows on provider failure so pipeline callers can transition
 * sessions to {@code FAILED} (LOG-02).
 */
@Component
@Profile("llm-real | llm-ollama")
public class SpringAiEmbeddingAdapter implements EmbeddingPort {

  private static final Logger log = LoggerFactory.getLogger(SpringAiEmbeddingAdapter.class);

  private final EmbeddingModel embeddingModel;
  private final SessionRepository sessionRepository;
  private final LlmCostLogger costLogger;
  private final ProviderCallRunner callRunner;

  public SpringAiEmbeddingAdapter(
      EmbeddingModel embeddingModel,
      SessionRepository sessionRepository,
      LlmCostLogger costLogger,
      ProviderCallRunner callRunner) {
    this.embeddingModel = embeddingModel;
    this.sessionRepository = sessionRepository;
    this.costLogger = costLogger;
    this.callRunner = callRunner;
  }

  @Override
  public float[] embed(String content) {
    costLogger.assertWithinDailyCap();
    Instant started = Instant.now();
    int inputTokens = TokenEstimator.estimate(content);
    try {
      float[] vector =
          callRunner.ingestionIfUnbounded(
              () -> GeminiQuotaExceptionMapper.execute(() -> embeddingModel.embed(content)));
      costLogger.logLlmCall("embedding", inputTokens, 0, started);
      return vector;
    } catch (Exception e) {
      costLogger.logLlmCall("embedding", inputTokens, 0, started);
      log.error(
          "Embedding generation failed content_length={} exception_type={}",
          content.length(),
          e.getClass().getName());
      throw e;
    }
  }

  @Override
  public float[] embed(String content, Session session) {
    SessionAttemptHeartbeat.beforeProviderCall(sessionRepository, session);
    return embed(content);
  }
}
