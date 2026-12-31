package com.bluesteel.adapters.out.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bluesteel.application.port.out.session.SessionRepository;
import com.bluesteel.config.LlmCostLogger;
import com.bluesteel.domain.exception.StaleSessionAttemptException;
import com.bluesteel.domain.session.Session;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.embedding.EmbeddingModel;

@ExtendWith(MockitoExtension.class)
@DisplayName("SpringAiEmbeddingAdapter")
class SpringAiEmbeddingAdapterTest {

  @Mock private EmbeddingModel embeddingModel;
  @Mock private SessionRepository sessionRepository;
  @Mock private LlmCostLogger costLogger;

  private SpringAiEmbeddingAdapter adapter;
  private Session session;

  @BeforeEach
  void setUp() {
    session =
        Session.create(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), Instant.now());
    session.claimInitialAttempt(UUID.randomUUID());
    lenient()
        .when(sessionRepository.heartbeatProcessingAttempt(session.id(), session.attemptId()))
        .thenReturn(1);
    adapter =
        new SpringAiEmbeddingAdapter(
            embeddingModel, sessionRepository, costLogger, new ProviderCallRunner(60, 130, 30, 65));
  }

  @Test
  @DisplayName("should delegate to EmbeddingModel and return its vector")
  void embed_delegatesToEmbeddingModelAndReturnsVector() {
    String content = "The heroes explored an ancient dungeon.";
    float[] expected = {0.1f, 0.2f, 0.3f};
    when(embeddingModel.embed(content)).thenReturn(expected);

    float[] result = adapter.embed(content);

    assertThat(result).isEqualTo(expected);
    verify(embeddingModel).embed(content);
  }

  @Test
  @DisplayName("should rethrow exception from EmbeddingModel without swallowing it")
  void embed_propagatesExceptionFromEmbeddingModel() {
    String content = "Some content.";
    when(embeddingModel.embed(content)).thenThrow(new RuntimeException("provider failure"));

    assertThatThrownBy(() -> adapter.embed(content))
        .isInstanceOf(RuntimeException.class)
        .hasMessageContaining("provider failure");
  }

  @Test
  @DisplayName("should heartbeat an ingestion attempt before embedding")
  void embed_ingestionCallHeartbeatsAttempt() {
    String content = "Ingestion content.";
    float[] expected = {0.5f};
    when(embeddingModel.embed(content)).thenReturn(expected);

    assertThat(adapter.embed(content, session)).isEqualTo(expected);

    verify(sessionRepository).heartbeatProcessingAttempt(session.id(), session.attemptId());
    verify(embeddingModel).embed(content);
  }

  @Test
  @DisplayName("should not call the embedding provider when the attempt heartbeat is fenced")
  void embed_staleAttemptDoesNotCallProvider() {
    String content = "Ingestion content.";
    when(sessionRepository.heartbeatProcessingAttempt(session.id(), session.attemptId()))
        .thenReturn(0);

    assertThatThrownBy(() -> adapter.embed(content, session))
        .isInstanceOf(StaleSessionAttemptException.class);
  }
}
