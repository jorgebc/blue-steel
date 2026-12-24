package com.bluesteel.application.session;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.bluesteel.application.event.SessionSubmittedEvent;
import com.bluesteel.application.model.ingestion.ConflictWarning;
import com.bluesteel.application.model.ingestion.ExtractionResult;
import com.bluesteel.application.model.ingestion.ResolutionOutcome;
import com.bluesteel.application.model.ingestion.ResolvedEntity;
import com.bluesteel.application.port.out.campaign.CampaignRepository;
import com.bluesteel.application.port.out.session.NarrativeBlockRepository;
import com.bluesteel.application.port.out.session.SessionRepository;
import com.bluesteel.application.service.session.ConflictDetectionService;
import com.bluesteel.application.service.session.DiffGenerationService;
import com.bluesteel.application.service.session.EntityResolutionService;
import com.bluesteel.application.service.session.ExtractionPipelineService;
import com.bluesteel.application.service.session.SessionIngestionEventListener;
import com.bluesteel.domain.campaign.Campaign;
import com.bluesteel.domain.exception.GeminiQuotaExceededException;
import com.bluesteel.domain.exception.StaleSessionAttemptException;
import com.bluesteel.domain.session.NarrativeBlock;
import com.bluesteel.domain.session.Session;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.RejectedExecutionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;

@ExtendWith(MockitoExtension.class)
@DisplayName("SessionIngestionEventListener")
class SessionIngestionEventListenerTest {

  private static final String CONTENT_LANGUAGE = "es";

  @Mock private SessionRepository sessionRepository;
  @Mock private NarrativeBlockRepository narrativeBlockRepository;
  @Mock private CampaignRepository campaignRepository;
  @Mock private ExtractionPipelineService extractionPipelineService;
  @Mock private EntityResolutionService entityResolutionService;
  @Mock private ConflictDetectionService conflictDetectionService;
  @Mock private DiffGenerationService diffGenerationService;

  private SessionIngestionEventListener sut;

  @BeforeEach
  void setUp() {
    org.mockito.Mockito.lenient()
        .when(
            sessionRepository.claimInitialAttempt(
                org.mockito.ArgumentMatchers.any(UUID.class),
                org.mockito.ArgumentMatchers.any(UUID.class)))
        .thenReturn(1);
    org.mockito.Mockito.lenient()
        .when(
            sessionRepository.saveFailureAttempt(
                org.mockito.ArgumentMatchers.any(UUID.class),
                org.mockito.ArgumentMatchers.any(UUID.class),
                org.mockito.ArgumentMatchers.isA(String.class),
                org.mockito.ArgumentMatchers.isA(String.class)))
        .thenReturn(1);
    sut =
        new SessionIngestionEventListener(
            sessionRepository,
            narrativeBlockRepository,
            campaignRepository,
            extractionPipelineService,
            entityResolutionService,
            conflictDetectionService,
            diffGenerationService,
            Runnable::run);
  }

  private Session claimedSession(UUID sessionId, UUID campaignId, UUID ownerId, UUID attemptId) {
    Session session = Session.create(sessionId, campaignId, ownerId, Instant.now());
    session.claimInitialAttempt(attemptId);
    return session;
  }

  private Campaign campaign(UUID campaignId, UUID ownerId) {
    return Campaign.create(campaignId, "Test Campaign", ownerId, Instant.now(), CONTENT_LANGUAGE);
  }

  @Test
  @DisplayName(
      "should load the session and its narrative block then delegate to ExtractionPipelineService with the campaign language")
  void onSessionSubmitted_delegatesToExtractionPipelineService() {
    UUID sessionId = UUID.randomUUID();
    UUID campaignId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    UUID attemptId = UUID.randomUUID();
    String rawText = "The heroes stormed the fortress at dawn.";

    Session session = claimedSession(sessionId, campaignId, ownerId, attemptId);
    NarrativeBlock block =
        NarrativeBlock.create(UUID.randomUUID(), sessionId, rawText, 10, Instant.now());
    ExtractionResult extractionResult =
        new ExtractionResult("Summary.", List.of(), List.of(), List.of(), List.of());

    when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
    when(narrativeBlockRepository.findBySessionId(sessionId)).thenReturn(Optional.of(block));
    when(campaignRepository.findById(campaignId))
        .thenReturn(Optional.of(campaign(campaignId, ownerId)));
    when(extractionPipelineService.run(session, rawText, CONTENT_LANGUAGE))
        .thenReturn(extractionResult);
    when(entityResolutionService.run(session, extractionResult)).thenReturn(List.of());
    when(conflictDetectionService.run(session, extractionResult, List.of(), CONTENT_LANGUAGE))
        .thenReturn(List.of());

    sut.onSessionSubmitted(new SessionSubmittedEvent(sessionId, campaignId, attemptId));

    ArgumentCaptor<Session> sessionCaptor = ArgumentCaptor.forClass(Session.class);
    ArgumentCaptor<String> textCaptor = ArgumentCaptor.forClass(String.class);
    ArgumentCaptor<String> languageCaptor = ArgumentCaptor.forClass(String.class);
    verify(extractionPipelineService)
        .run(sessionCaptor.capture(), textCaptor.capture(), languageCaptor.capture());

    assertThat(sessionCaptor.getValue()).isSameAs(session);
    assertThat(textCaptor.getValue()).isEqualTo(rawText);
    assertThat(languageCaptor.getValue()).isEqualTo(CONTENT_LANGUAGE);
  }

  @Test
  @DisplayName("should quietly stop when the current attempt was recovered before extraction")
  void onSessionSubmitted_recoveredAttempt_doesNotRecordFailureOrRunLaterStages() {
    UUID sessionId = UUID.randomUUID();
    UUID campaignId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    UUID attemptId = UUID.randomUUID();
    Session session = claimedSession(sessionId, campaignId, ownerId, attemptId);
    NarrativeBlock block =
        NarrativeBlock.create(UUID.randomUUID(), sessionId, "A session summary.", 5, Instant.now());

    when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
    when(narrativeBlockRepository.findBySessionId(sessionId)).thenReturn(Optional.of(block));
    when(campaignRepository.findById(campaignId))
        .thenReturn(Optional.of(campaign(campaignId, ownerId)));
    when(extractionPipelineService.run(session, block.rawSummaryText(), CONTENT_LANGUAGE))
        .thenThrow(new StaleSessionAttemptException());

    sut.onSessionSubmitted(new SessionSubmittedEvent(sessionId, campaignId, attemptId));

    verify(sessionRepository, org.mockito.Mockito.never())
        .saveFailureAttempt(sessionId, attemptId, "EXTRACTION_FAILED", "EXTRACTION");
    verifyNoInteractions(entityResolutionService, conflictDetectionService, diffGenerationService);
  }

  @Test
  @DisplayName("should stop a queued event when its session was already marked failed")
  void onSessionSubmitted_queuedAttemptAlreadyFailed_doesNotRunPipeline() {
    UUID sessionId = UUID.randomUUID();
    UUID campaignId = UUID.randomUUID();
    UUID attemptId = UUID.randomUUID();
    when(sessionRepository.claimInitialAttempt(sessionId, attemptId)).thenReturn(0);

    sut.onSessionSubmitted(new SessionSubmittedEvent(sessionId, campaignId, attemptId));

    verifyNoInteractions(
        narrativeBlockRepository,
        campaignRepository,
        extractionPipelineService,
        entityResolutionService,
        conflictDetectionService,
        diffGenerationService);
  }

  @Test
  @DisplayName("should stop an old attempt after a manual retry claims a new attempt id")
  void onSessionSubmitted_retriedSessionOldAttempt_doesNotRunPipeline() {
    UUID sessionId = UUID.randomUUID();
    UUID campaignId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    UUID oldAttemptId = UUID.randomUUID();
    UUID currentAttemptId = UUID.randomUUID();
    Session currentSession = Session.create(sessionId, campaignId, ownerId, Instant.now());
    currentSession.claimInitialAttempt(currentAttemptId);
    when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(currentSession));

    sut.onSessionSubmitted(new SessionSubmittedEvent(sessionId, campaignId, oldAttemptId, true));

    verifyNoInteractions(
        narrativeBlockRepository,
        campaignRepository,
        extractionPipelineService,
        entityResolutionService,
        conflictDetectionService,
        diffGenerationService);
  }

  @Test
  @DisplayName(
      "should invoke EntityResolutionService with campaignId and extraction output after extraction")
  void onSessionSubmitted_delegatesToEntityResolutionServiceAfterExtraction() {
    UUID sessionId = UUID.randomUUID();
    UUID campaignId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    UUID attemptId = UUID.randomUUID();
    String rawText = "The heroes discovered an ancient temple.";

    Session session = claimedSession(sessionId, campaignId, ownerId, attemptId);
    NarrativeBlock block =
        NarrativeBlock.create(UUID.randomUUID(), sessionId, rawText, 10, Instant.now());
    ExtractionResult extractionResult =
        new ExtractionResult("Temple discovered.", List.of(), List.of(), List.of(), List.of());

    when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
    when(narrativeBlockRepository.findBySessionId(sessionId)).thenReturn(Optional.of(block));
    when(campaignRepository.findById(campaignId))
        .thenReturn(Optional.of(campaign(campaignId, ownerId)));
    when(extractionPipelineService.run(session, rawText, CONTENT_LANGUAGE))
        .thenReturn(extractionResult);
    when(entityResolutionService.run(session, extractionResult)).thenReturn(List.of());
    when(conflictDetectionService.run(session, extractionResult, List.of(), CONTENT_LANGUAGE))
        .thenReturn(List.of());

    sut.onSessionSubmitted(new SessionSubmittedEvent(sessionId, campaignId, attemptId));

    ArgumentCaptor<Session> sessionCaptor = ArgumentCaptor.forClass(Session.class);
    ArgumentCaptor<ExtractionResult> extractionCaptor =
        ArgumentCaptor.forClass(ExtractionResult.class);
    verify(entityResolutionService).run(sessionCaptor.capture(), extractionCaptor.capture());

    assertThat(sessionCaptor.getValue()).isSameAs(session);
    assertThat(extractionCaptor.getValue()).isSameAs(extractionResult);
  }

  @Test
  @DisplayName(
      "should invoke ConflictDetectionService with campaignId, extraction output, resolved entities, and campaign language after resolution")
  void onSessionSubmitted_delegatesToConflictDetectionServiceAfterResolution() {
    UUID sessionId = UUID.randomUUID();
    UUID campaignId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    UUID attemptId = UUID.randomUUID();
    String rawText = "Mira appeared at the castle gates.";

    Session session = claimedSession(sessionId, campaignId, ownerId, attemptId);
    NarrativeBlock block =
        NarrativeBlock.create(UUID.randomUUID(), sessionId, rawText, 10, Instant.now());
    ExtractionResult extractionResult =
        new ExtractionResult("Mira appeared.", List.of(), List.of(), List.of(), List.of());
    ResolvedEntity resolved = new ResolvedEntity(null, ResolutionOutcome.MATCH, UUID.randomUUID());

    when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
    when(narrativeBlockRepository.findBySessionId(sessionId)).thenReturn(Optional.of(block));
    when(campaignRepository.findById(campaignId))
        .thenReturn(Optional.of(campaign(campaignId, ownerId)));
    when(extractionPipelineService.run(session, rawText, CONTENT_LANGUAGE))
        .thenReturn(extractionResult);
    when(entityResolutionService.run(session, extractionResult)).thenReturn(List.of(resolved));
    when(conflictDetectionService.run(
            session, extractionResult, List.of(resolved), CONTENT_LANGUAGE))
        .thenReturn(List.of(new ConflictWarning("Mira", "Contradiction found.")));

    sut.onSessionSubmitted(new SessionSubmittedEvent(sessionId, campaignId, attemptId));

    ArgumentCaptor<Session> sessionCaptor = ArgumentCaptor.forClass(Session.class);
    ArgumentCaptor<ExtractionResult> extractionCaptor =
        ArgumentCaptor.forClass(ExtractionResult.class);
    ArgumentCaptor<List<ResolvedEntity>> resolvedCaptor =
        ArgumentCaptor.forClass((Class<List<ResolvedEntity>>) (Class<?>) List.class);
    ArgumentCaptor<String> languageCaptor = ArgumentCaptor.forClass(String.class);
    verify(conflictDetectionService)
        .run(
            sessionCaptor.capture(),
            extractionCaptor.capture(),
            resolvedCaptor.capture(),
            languageCaptor.capture());

    assertThat(sessionCaptor.getValue()).isSameAs(session);
    assertThat(extractionCaptor.getValue()).isSameAs(extractionResult);
    assertThat(resolvedCaptor.getValue()).containsExactly(resolved);
    assertThat(languageCaptor.getValue()).isEqualTo(CONTENT_LANGUAGE);
  }

  @Test
  @DisplayName(
      "should invoke DiffGenerationService with session, extraction output, resolved entities, and conflicts after conflict detection")
  void onSessionSubmitted_delegatesToDiffGenerationServiceAfterConflictDetection()
      throws Exception {
    UUID sessionId = UUID.randomUUID();
    UUID campaignId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    UUID attemptId = UUID.randomUUID();
    String rawText = "The dragon descended upon the village.";

    Session session = claimedSession(sessionId, campaignId, ownerId, attemptId);
    NarrativeBlock block =
        NarrativeBlock.create(UUID.randomUUID(), sessionId, rawText, 10, Instant.now());
    ExtractionResult extractionResult =
        new ExtractionResult("Dragon attack.", List.of(), List.of(), List.of(), List.of());
    ResolvedEntity resolved = new ResolvedEntity(null, ResolutionOutcome.NEW, null);
    ConflictWarning conflict = new ConflictWarning("Dragon", "Unknown origin.");

    when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
    when(narrativeBlockRepository.findBySessionId(sessionId)).thenReturn(Optional.of(block));
    when(campaignRepository.findById(campaignId))
        .thenReturn(Optional.of(campaign(campaignId, ownerId)));
    when(extractionPipelineService.run(session, rawText, CONTENT_LANGUAGE))
        .thenReturn(extractionResult);
    when(entityResolutionService.run(session, extractionResult)).thenReturn(List.of(resolved));
    when(conflictDetectionService.run(
            session, extractionResult, List.of(resolved), CONTENT_LANGUAGE))
        .thenReturn(List.of(conflict));

    sut.onSessionSubmitted(new SessionSubmittedEvent(sessionId, campaignId, attemptId));

    ArgumentCaptor<Session> sessionCaptor = ArgumentCaptor.forClass(Session.class);
    ArgumentCaptor<ExtractionResult> extractionCaptor =
        ArgumentCaptor.forClass(ExtractionResult.class);
    ArgumentCaptor<List<ResolvedEntity>> resolvedCaptor =
        ArgumentCaptor.forClass((Class<List<ResolvedEntity>>) (Class<?>) List.class);
    ArgumentCaptor<List<ConflictWarning>> conflictsCaptor =
        ArgumentCaptor.forClass((Class<List<ConflictWarning>>) (Class<?>) List.class);
    verify(diffGenerationService)
        .run(
            sessionCaptor.capture(),
            extractionCaptor.capture(),
            resolvedCaptor.capture(),
            conflictsCaptor.capture());

    assertThat(sessionCaptor.getValue()).isSameAs(session);
    assertThat(extractionCaptor.getValue()).isSameAs(extractionResult);
    assertThat(resolvedCaptor.getValue()).containsExactly(resolved);
    assertThat(conflictsCaptor.getValue()).containsExactly(conflict);
  }

  @Test
  @DisplayName(
      "should mark session FAILED with ENTITY_RESOLUTION_FAILED and preserve the original failure")
  void onSessionSubmitted_entityResolutionThrows_marksFailed() {
    UUID sessionId = UUID.randomUUID();
    UUID campaignId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    String rawText = "Mira entered the hall.";

    UUID attemptId = UUID.randomUUID();
    Session session = claimedSession(sessionId, campaignId, ownerId, attemptId);
    NarrativeBlock block =
        NarrativeBlock.create(UUID.randomUUID(), sessionId, rawText, 10, Instant.now());
    ExtractionResult extraction =
        new ExtractionResult("Mira entered.", List.of(), List.of(), List.of(), List.of());
    RuntimeException resolutionFailure = new RuntimeException("Resolution provider unavailable");

    when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
    when(narrativeBlockRepository.findBySessionId(sessionId)).thenReturn(Optional.of(block));
    when(campaignRepository.findById(campaignId))
        .thenReturn(Optional.of(campaign(campaignId, ownerId)));
    when(extractionPipelineService.run(session, rawText, CONTENT_LANGUAGE)).thenReturn(extraction);
    when(entityResolutionService.run(session, extraction)).thenThrow(resolutionFailure);

    sut.onSessionSubmitted(new SessionSubmittedEvent(sessionId, campaignId, attemptId));

    assertThat(session.status()).isEqualTo(com.bluesteel.domain.session.SessionStatus.FAILED);
    assertThat(session.failureReason()).isEqualTo("ENTITY_RESOLUTION_FAILED");
    verify(sessionRepository)
        .saveFailureAttempt(sessionId, attemptId, "ENTITY_RESOLUTION_FAILED", "ENTITY_RESOLUTION");
  }

  @Test
  @DisplayName("should identify Gemini quota exhaustion as a retryable ingestion failure")
  void onSessionSubmitted_geminiQuotaExceeded_recordsRetryableFailure() {
    UUID sessionId = UUID.randomUUID();
    UUID campaignId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    String rawText = "The party reached the observatory.";
    UUID attemptId = UUID.randomUUID();
    Session session = claimedSession(sessionId, campaignId, ownerId, attemptId);
    NarrativeBlock block =
        NarrativeBlock.create(UUID.randomUUID(), sessionId, rawText, 10, Instant.now());
    GeminiQuotaExceededException quotaException =
        new GeminiQuotaExceededException(new RuntimeException("synthetic quota"));

    when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
    when(narrativeBlockRepository.findBySessionId(sessionId)).thenReturn(Optional.of(block));
    when(campaignRepository.findById(campaignId))
        .thenReturn(Optional.of(campaign(campaignId, ownerId)));
    when(extractionPipelineService.run(session, rawText, CONTENT_LANGUAGE))
        .thenThrow(quotaException);

    sut.onSessionSubmitted(new SessionSubmittedEvent(sessionId, campaignId, attemptId));

    assertThat(session.status()).isEqualTo(com.bluesteel.domain.session.SessionStatus.FAILED);
    assertThat(session.failureReason()).isEqualTo("GEMINI_QUOTA_EXCEEDED");
    verify(sessionRepository)
        .saveFailureAttempt(sessionId, attemptId, "GEMINI_QUOTA_EXCEEDED", "EXTRACTION");
  }

  @Test
  @DisplayName(
      "should mark session FAILED with CONFLICT_DETECTION_FAILED and preserve the original failure")
  void onSessionSubmitted_conflictDetectionThrows_marksFailed() {
    UUID sessionId = UUID.randomUUID();
    UUID campaignId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    String rawText = "The queen refused the decree.";

    UUID attemptId = UUID.randomUUID();
    Session session = claimedSession(sessionId, campaignId, ownerId, attemptId);
    NarrativeBlock block =
        NarrativeBlock.create(UUID.randomUUID(), sessionId, rawText, 10, Instant.now());
    ExtractionResult extraction =
        new ExtractionResult("The decree was refused.", List.of(), List.of(), List.of(), List.of());
    List<ResolvedEntity> resolved = List.of();
    RuntimeException conflictFailure = new RuntimeException("Conflict provider unavailable");

    when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
    when(narrativeBlockRepository.findBySessionId(sessionId)).thenReturn(Optional.of(block));
    when(campaignRepository.findById(campaignId))
        .thenReturn(Optional.of(campaign(campaignId, ownerId)));
    when(extractionPipelineService.run(session, rawText, CONTENT_LANGUAGE)).thenReturn(extraction);
    when(entityResolutionService.run(session, extraction)).thenReturn(resolved);
    when(conflictDetectionService.run(session, extraction, resolved, CONTENT_LANGUAGE))
        .thenThrow(conflictFailure);

    sut.onSessionSubmitted(new SessionSubmittedEvent(sessionId, campaignId, attemptId));

    assertThat(session.status()).isEqualTo(com.bluesteel.domain.session.SessionStatus.FAILED);
    assertThat(session.failureReason()).isEqualTo("CONFLICT_DETECTION_FAILED");
    verify(sessionRepository)
        .saveFailureAttempt(
            sessionId, attemptId, "CONFLICT_DETECTION_FAILED", "CONFLICT_DETECTION");
  }

  @Test
  @DisplayName("should mark dispatch failures before a stage begins with PIPELINE_DISPATCH_FAILED")
  void onSessionSubmitted_missingNarrativeBlock_marksDispatchFailed() {
    UUID sessionId = UUID.randomUUID();
    UUID campaignId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    UUID attemptId = UUID.randomUUID();
    Session session = claimedSession(sessionId, campaignId, ownerId, attemptId);

    when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
    when(narrativeBlockRepository.findBySessionId(sessionId)).thenReturn(Optional.empty());

    sut.onSessionSubmitted(new SessionSubmittedEvent(sessionId, campaignId, attemptId));

    assertThat(session.status()).isEqualTo(com.bluesteel.domain.session.SessionStatus.FAILED);
    assertThat(session.failureReason()).isEqualTo("PIPELINE_DISPATCH_FAILED");
    verify(sessionRepository)
        .saveFailureAttempt(sessionId, attemptId, "PIPELINE_DISPATCH_FAILED", "PIPELINE_DISPATCH");
  }

  @Test
  @DisplayName("should contain pipeline failures when failure persistence also fails")
  void onSessionSubmitted_failurePersistenceThrows_containsPipelineFailure() {
    UUID sessionId = UUID.randomUUID();
    UUID campaignId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    String rawText = "Mira entered the hall.";

    UUID attemptId = UUID.randomUUID();
    Session session = claimedSession(sessionId, campaignId, ownerId, attemptId);
    NarrativeBlock block =
        NarrativeBlock.create(UUID.randomUUID(), sessionId, rawText, 10, Instant.now());
    ExtractionResult extraction =
        new ExtractionResult("Mira entered.", List.of(), List.of(), List.of(), List.of());
    RuntimeException resolutionFailure = new RuntimeException("Resolution provider unavailable");
    RuntimeException persistenceFailure = new RuntimeException("Database unavailable");

    when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
    when(narrativeBlockRepository.findBySessionId(sessionId)).thenReturn(Optional.of(block));
    when(campaignRepository.findById(campaignId))
        .thenReturn(Optional.of(campaign(campaignId, ownerId)));
    when(extractionPipelineService.run(session, rawText, CONTENT_LANGUAGE)).thenReturn(extraction);
    when(entityResolutionService.run(session, extraction)).thenThrow(resolutionFailure);
    when(sessionRepository.saveFailureAttempt(
            sessionId, attemptId, "ENTITY_RESOLUTION_FAILED", "ENTITY_RESOLUTION"))
        .thenThrow(persistenceFailure);

    sut.onSessionSubmitted(new SessionSubmittedEvent(sessionId, campaignId, attemptId));
    verify(sessionRepository)
        .saveFailureAttempt(sessionId, attemptId, "ENTITY_RESOLUTION_FAILED", "ENTITY_RESOLUTION");
  }

  @Test
  @DisplayName("should mark only the claimed retry attempt failed when dispatch is rejected")
  void onSessionSubmitted_retryDispatchRejected_recordsFencedFailure() {
    UUID sessionId = UUID.randomUUID();
    UUID campaignId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    UUID attemptId = UUID.randomUUID();
    SessionIngestionEventListener rejectingListener =
        new SessionIngestionEventListener(
            sessionRepository,
            narrativeBlockRepository,
            campaignRepository,
            extractionPipelineService,
            entityResolutionService,
            conflictDetectionService,
            diffGenerationService,
            task -> {
              throw new RejectedExecutionException("executor unavailable");
            });

    rejectingListener.onSessionSubmitted(
        new SessionSubmittedEvent(sessionId, campaignId, attemptId, true));

    verify(sessionRepository)
        .saveFailureAttempt(sessionId, attemptId, "PIPELINE_DISPATCH_FAILED", "DISPATCH");
  }

  @Test
  @DisplayName("should restart a claimed retry from the retained original narrative")
  void onSessionSubmitted_claimedRetryLoadsOriginalNarrative() {
    UUID sessionId = UUID.randomUUID();
    UUID campaignId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    UUID attemptId = UUID.randomUUID();
    String rawText = "The original session account remains stored.";
    Session processing =
        Session.reconstitute(
            sessionId,
            campaignId,
            ownerId,
            com.bluesteel.domain.session.SessionStatus.PROCESSING,
            null,
            null,
            null,
            null,
            Instant.now(),
            Instant.now(),
            2,
            attemptId,
            null);
    NarrativeBlock block =
        NarrativeBlock.create(UUID.randomUUID(), sessionId, rawText, 10, Instant.now());
    ExtractionResult extraction =
        new ExtractionResult(
            "Original account reprocessed.", List.of(), List.of(), List.of(), List.of());

    when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(processing));
    when(narrativeBlockRepository.findBySessionId(sessionId)).thenReturn(Optional.of(block));
    when(campaignRepository.findById(campaignId))
        .thenReturn(Optional.of(campaign(campaignId, ownerId)));
    when(extractionPipelineService.run(processing, rawText, CONTENT_LANGUAGE))
        .thenReturn(extraction);
    when(entityResolutionService.run(processing, extraction)).thenReturn(List.of());
    when(conflictDetectionService.run(processing, extraction, List.of(), CONTENT_LANGUAGE))
        .thenReturn(List.of());

    sut.onSessionSubmitted(new SessionSubmittedEvent(sessionId, campaignId, attemptId, true));

    verify(extractionPipelineService).run(processing, rawText, CONTENT_LANGUAGE);
    verify(sessionRepository, org.mockito.Mockito.never())
        .claimInitialAttempt(sessionId, attemptId);
  }

  @Test
  @DisplayName(
      "should abort quietly without ERROR log or markFailed when saveFailureAttempt updates 0 rows")
  void onSessionSubmitted_staleFailureWrite_abortsQuietlyWithoutErrorLog() {
    UUID sessionId = UUID.randomUUID();
    UUID campaignId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    UUID attemptId = UUID.randomUUID();
    String rawText = "Mira entered the hall.";
    Session processing =
        Session.reconstitute(
            sessionId,
            campaignId,
            ownerId,
            com.bluesteel.domain.session.SessionStatus.PROCESSING,
            null,
            null,
            null,
            null,
            Instant.now(),
            Instant.now(),
            1,
            attemptId,
            null);
    NarrativeBlock block =
        NarrativeBlock.create(UUID.randomUUID(), sessionId, rawText, 10, Instant.now());
    ExtractionResult extraction =
        new ExtractionResult("Mira entered.", List.of(), List.of(), List.of(), List.of());

    when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(processing));
    when(narrativeBlockRepository.findBySessionId(sessionId)).thenReturn(Optional.of(block));
    when(campaignRepository.findById(campaignId))
        .thenReturn(Optional.of(campaign(campaignId, ownerId)));
    when(extractionPipelineService.run(processing, rawText, CONTENT_LANGUAGE))
        .thenReturn(extraction);
    when(entityResolutionService.run(processing, extraction))
        .thenThrow(new RuntimeException("Resolution provider unavailable"));
    when(sessionRepository.saveFailureAttempt(
            sessionId, attemptId, "ENTITY_RESOLUTION_FAILED", "ENTITY_RESOLUTION"))
        .thenReturn(0);

    Logger logger = (Logger) LoggerFactory.getLogger(SessionIngestionEventListener.class);
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
    try {
      sut.onSessionSubmitted(new SessionSubmittedEvent(sessionId, campaignId, attemptId, true));
    } finally {
      logger.detachAppender(appender);
    }

    assertThat(processing.status())
        .isEqualTo(com.bluesteel.domain.session.SessionStatus.PROCESSING);
    assertThat(processing.failureReason()).isNull();
    assertThat(appender.list).noneMatch(event -> event.getLevel() == Level.ERROR);
  }
}
