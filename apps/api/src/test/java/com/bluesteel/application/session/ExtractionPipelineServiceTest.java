package com.bluesteel.application.session;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bluesteel.application.model.ingestion.ExtractedMention;
import com.bluesteel.application.model.ingestion.ExtractionResult;
import com.bluesteel.application.port.out.ingestion.NarrativeExtractionPort;
import com.bluesteel.application.service.session.ExtractionPipelineService;
import com.bluesteel.domain.session.Session;
import com.bluesteel.domain.session.SessionStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("ExtractionPipelineService")
class ExtractionPipelineServiceTest {

  @Mock private NarrativeExtractionPort narrativeExtractionPort;
  private ExtractionPipelineService sut;

  @BeforeEach
  void setUp() {
    sut = new ExtractionPipelineService(narrativeExtractionPort);
  }

  @Test
  @DisplayName("should delegate extraction for the current processing session")
  void run_onEntry_transitionsToProcessing() {
    Session session =
        Session.create(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), Instant.now());
    UUID attemptId = UUID.randomUUID();
    session.claimInitialAttempt(attemptId);
    ExtractionResult result =
        new ExtractionResult("Header.", List.of(), List.of(), List.of(), List.of());

    String rawText = "Some summary text.";
    when(narrativeExtractionPort.extract(rawText, "en", session)).thenReturn(result);

    sut.run(session, rawText, "en");

    verify(narrativeExtractionPort).extract(rawText, "en", session);
  }

  @Test
  @DisplayName("should forward the campaign content language to the extraction port")
  void run_forwardsContentLanguageToPort() {
    Session session =
        Session.create(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), Instant.now());
    UUID attemptId = UUID.randomUUID();
    session.claimInitialAttempt(attemptId);
    ExtractionResult result =
        new ExtractionResult("Header.", List.of(), List.of(), List.of(), List.of());

    String rawText = "Una sesión de prueba.";
    when(narrativeExtractionPort.extract(rawText, "es", session)).thenReturn(result);

    sut.run(session, rawText, "es");

    verify(narrativeExtractionPort).extract(rawText, "es", session);
  }

  @Test
  @DisplayName("should rethrow the original port failure without recording it as a second owner")
  void run_portThrows_rethrowsOriginalWithoutRecordingFailure() {
    Session session =
        Session.create(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), Instant.now());
    UUID attemptId = UUID.randomUUID();
    session.claimInitialAttempt(attemptId);
    RuntimeException portError = new RuntimeException("LLM error");
    String rawText = "Some summary text.";

    when(narrativeExtractionPort.extract(rawText, "en", session)).thenThrow(portError);

    assertThatThrownBy(() -> sut.run(session, rawText, "en")).isSameAs(portError);

    assertThat(session.status()).isEqualTo(SessionStatus.PROCESSING);
    assertThat(session.failureReason()).isNull();
    verify(narrativeExtractionPort).extract(rawText, "en", session);
  }

  @Test
  @DisplayName("should return the ExtractionResult from the port on success")
  void run_portReturnsResult_returnsIt() {
    Session session =
        Session.create(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), Instant.now());
    UUID attemptId = UUID.randomUUID();
    session.claimInitialAttempt(attemptId);
    ExtractionResult expected =
        new ExtractionResult(
            "The heroes entered the dungeon.",
            List.of(new ExtractedMention("Kira", "A rogue", "the rogue")),
            List.of(),
            List.of(),
            List.of());
    String rawText = "The heroes entered the dungeon.";

    when(narrativeExtractionPort.extract(rawText, "en", session)).thenReturn(expected);

    ExtractionResult result = sut.run(session, rawText, "en");

    assertThat(result).isEqualTo(expected);
    verify(narrativeExtractionPort).extract(rawText, "en", session);
  }
}
