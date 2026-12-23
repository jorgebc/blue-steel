package com.bluesteel.application.session;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.bluesteel.application.event.SessionSubmittedEvent;
import com.bluesteel.application.model.session.RetrySessionCommand;
import com.bluesteel.application.model.session.RetrySessionResult;
import com.bluesteel.application.port.out.campaign.CampaignMembershipPort;
import com.bluesteel.application.port.out.session.SessionRepository;
import com.bluesteel.application.service.session.RetrySessionService;
import com.bluesteel.domain.campaign.CampaignRole;
import com.bluesteel.domain.exception.ActiveSessionExistsException;
import com.bluesteel.domain.exception.SessionNotFoundException;
import com.bluesteel.domain.exception.SessionRetryInProgressException;
import com.bluesteel.domain.exception.SessionRetryPreconditionException;
import com.bluesteel.domain.exception.UnauthorizedException;
import com.bluesteel.domain.session.Session;
import com.bluesteel.domain.session.SessionStatus;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
@DisplayName("RetrySessionService")
class RetrySessionServiceTest {

  private static final UUID CALLER_ID = UUID.randomUUID();
  private static final UUID CAMPAIGN_ID = UUID.randomUUID();
  private static final UUID SESSION_ID = UUID.randomUUID();
  private static final UUID CURRENT_ATTEMPT_ID = UUID.randomUUID();
  private static final UUID OTHER_SESSION_ID = UUID.randomUUID();
  private static final UUID NEW_ATTEMPT_ID = UUID.randomUUID();

  @Mock private CampaignMembershipPort membershipPort;
  @Mock private SessionRepository sessionRepository;
  @Mock private ApplicationEventPublisher eventPublisher;

  private RetrySessionService sut;

  @BeforeEach
  void setUp() {
    sut =
        new RetrySessionService(
            membershipPort, sessionRepository, eventPublisher, () -> NEW_ATTEMPT_ID);
  }

  @Test
  @DisplayName("should claim a new attempt and publish a fenced retry event for a GM")
  void retry_gmFailedSession_claimsAndDispatches() {
    Session failed = failedSession(CAMPAIGN_ID, "EXTRACTION_FAILED", 1, CURRENT_ATTEMPT_ID);
    givenGm();
    when(sessionRepository.findById(SESSION_ID)).thenReturn(Optional.of(failed));
    when(sessionRepository.findActiveByCampaignId(CAMPAIGN_ID)).thenReturn(Optional.empty());
    when(sessionRepository.claimRetryAttempt(
            SESSION_ID, CAMPAIGN_ID, CURRENT_ATTEMPT_ID, 1, "EXTRACTION_FAILED", NEW_ATTEMPT_ID))
        .thenReturn(1);

    RetrySessionResult result = sut.retry(command());

    assertThat(result.sessionId()).isEqualTo(SESSION_ID);
    assertThat(result.status()).isEqualTo(SessionStatus.PROCESSING);
    assertThat(result.attemptCount()).isEqualTo(2);
    verify(sessionRepository)
        .claimRetryAttempt(
            SESSION_ID, CAMPAIGN_ID, CURRENT_ATTEMPT_ID, 1, "EXTRACTION_FAILED", NEW_ATTEMPT_ID);
    ArgumentCaptor<SessionSubmittedEvent> eventCaptor =
        ArgumentCaptor.forClass(SessionSubmittedEvent.class);
    verify(eventPublisher).publishEvent(eventCaptor.capture());
    assertThat(eventCaptor.getValue().sessionId()).isEqualTo(SESSION_ID);
    assertThat(eventCaptor.getValue().campaignId()).isEqualTo(CAMPAIGN_ID);
    assertThat(eventCaptor.getValue().attemptId()).isEqualTo(NEW_ATTEMPT_ID);
    assertThat(eventCaptor.getValue().attemptAlreadyClaimed()).isTrue();
  }

  @Test
  @DisplayName("should reject a caller who is not a campaign member")
  void retry_nonMember_throwsForbidden() {
    when(membershipPort.resolveRole(CAMPAIGN_ID, CALLER_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> sut.retry(command())).isInstanceOf(UnauthorizedException.class);
    verifyNoInteractions(sessionRepository, eventPublisher);
  }

  @Test
  @DisplayName("should reject an Editor because retry is GM-only")
  void retry_editor_throwsForbidden() {
    when(membershipPort.resolveRole(CAMPAIGN_ID, CALLER_ID))
        .thenReturn(Optional.of(CampaignRole.EDITOR));

    assertThatThrownBy(() -> sut.retry(command())).isInstanceOf(UnauthorizedException.class);
    verifyNoInteractions(sessionRepository, eventPublisher);
  }

  @Test
  @DisplayName("should return not found when the session does not exist")
  void retry_missingSession_throwsNotFound() {
    givenGm();
    when(sessionRepository.findById(SESSION_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> sut.retry(command())).isInstanceOf(SessionNotFoundException.class);
  }

  @Test
  @DisplayName("should return not found when the session belongs to another campaign")
  void retry_wrongCampaign_throwsNotFound() {
    givenGm();
    when(sessionRepository.findById(SESSION_ID))
        .thenReturn(
            Optional.of(
                failedSession(UUID.randomUUID(), "EXTRACTION_FAILED", 1, CURRENT_ATTEMPT_ID)));

    assertThatThrownBy(() -> sut.retry(command())).isInstanceOf(SessionNotFoundException.class);
  }

  @Test
  @DisplayName("should reject sessions that are not failed")
  void retry_sessionNotFailed_throwsInvalidStatus() {
    givenGm();
    when(sessionRepository.findById(SESSION_ID))
        .thenReturn(
            Optional.of(
                Session.reconstitute(
                    SESSION_ID,
                    CAMPAIGN_ID,
                    CALLER_ID,
                    SessionStatus.DRAFT,
                    null,
                    null,
                    "{}",
                    null,
                    Instant.now(),
                    Instant.now(),
                    1,
                    CURRENT_ATTEMPT_ID,
                    null)));

    assertRetryPrecondition("SESSION_INVALID_STATUS");
  }

  @Test
  @DisplayName("should reject permanent failures as non-retryable")
  void retry_permanentFailure_throwsNonRetryable() {
    givenFailed("CONFIGURATION_ERROR", 1);

    assertRetryPrecondition("SESSION_NOT_RETRYABLE");
  }

  @Test
  @DisplayName("should reject sessions that have used three manual retries")
  void retry_atAttemptLimit_throwsLimitReached() {
    givenFailed("PIPELINE_TIMEOUT", 4);

    assertRetryPrecondition("SESSION_RETRY_LIMIT_REACHED");
  }

  @Test
  @DisplayName("should allow the third manual retry after the initial attempt")
  void retry_thirdManualRetry_claimsFourthTotalAttempt() {
    givenGm();
    when(sessionRepository.findById(SESSION_ID))
        .thenReturn(
            Optional.of(failedSession(CAMPAIGN_ID, "PIPELINE_TIMEOUT", 3, CURRENT_ATTEMPT_ID)));
    when(sessionRepository.findActiveByCampaignId(CAMPAIGN_ID)).thenReturn(Optional.empty());
    when(sessionRepository.claimRetryAttempt(
            SESSION_ID, CAMPAIGN_ID, CURRENT_ATTEMPT_ID, 3, "PIPELINE_TIMEOUT", NEW_ATTEMPT_ID))
        .thenReturn(1);

    RetrySessionResult result = sut.retry(command());

    assertThat(result.attemptCount()).isEqualTo(4);
    verify(sessionRepository)
        .claimRetryAttempt(
            SESSION_ID, CAMPAIGN_ID, CURRENT_ATTEMPT_ID, 3, "PIPELINE_TIMEOUT", NEW_ATTEMPT_ID);
  }

  @Test
  @DisplayName("should reject retry when another session is active in the campaign")
  void retry_activeCampaignSession_throwsConflict() {
    givenGm();
    when(sessionRepository.findById(SESSION_ID))
        .thenReturn(
            Optional.of(failedSession(CAMPAIGN_ID, "PIPELINE_TIMEOUT", 1, CURRENT_ATTEMPT_ID)));
    when(sessionRepository.findActiveByCampaignId(CAMPAIGN_ID))
        .thenReturn(
            Optional.of(Session.create(OTHER_SESSION_ID, CAMPAIGN_ID, CALLER_ID, Instant.now())));

    assertThatThrownBy(() -> sut.retry(command())).isInstanceOf(ActiveSessionExistsException.class);
  }

  @Test
  @DisplayName("should map the active-session unique-index race to a safe conflict")
  void retry_uniqueIndexRace_throwsActiveSessionConflict() {
    givenGm();
    when(sessionRepository.findById(SESSION_ID))
        .thenReturn(
            Optional.of(failedSession(CAMPAIGN_ID, "PIPELINE_TIMEOUT", 1, CURRENT_ATTEMPT_ID)));
    when(sessionRepository.findActiveByCampaignId(CAMPAIGN_ID)).thenReturn(Optional.empty());
    when(sessionRepository.claimRetryAttempt(
            SESSION_ID, CAMPAIGN_ID, CURRENT_ATTEMPT_ID, 1, "PIPELINE_TIMEOUT", NEW_ATTEMPT_ID))
        .thenThrow(
            new DataIntegrityViolationException("database detail", new SQLException("", "23505")));

    assertThatThrownBy(() -> sut.retry(command()))
        .isInstanceOf(ActiveSessionExistsException.class)
        .hasMessage("An active session already exists for this campaign");
    verifyNoInteractions(eventPublisher);
  }

  @Test
  @DisplayName("should return conflict when a concurrent retry already claimed the session")
  void retry_lostClaimToConcurrentRequest_throwsInProgress() {
    givenGm();
    Session failed = failedSession(CAMPAIGN_ID, "PIPELINE_TIMEOUT", 1, CURRENT_ATTEMPT_ID);
    Session processing =
        Session.reconstitute(
            SESSION_ID,
            CAMPAIGN_ID,
            CALLER_ID,
            SessionStatus.PROCESSING,
            null,
            null,
            null,
            null,
            Instant.now(),
            Instant.now(),
            2,
            UUID.randomUUID(),
            null);
    when(sessionRepository.findById(SESSION_ID))
        .thenReturn(Optional.of(failed), Optional.of(processing));
    when(sessionRepository.findActiveByCampaignId(CAMPAIGN_ID)).thenReturn(Optional.empty());
    when(sessionRepository.claimRetryAttempt(
            SESSION_ID, CAMPAIGN_ID, CURRENT_ATTEMPT_ID, 1, "PIPELINE_TIMEOUT", NEW_ATTEMPT_ID))
        .thenReturn(0);

    assertThatThrownBy(() -> sut.retry(command()))
        .isInstanceOf(SessionRetryInProgressException.class);
    verifyNoInteractions(eventPublisher);
  }

  private void givenFailed(String failureCode, int attemptCount) {
    givenGm();
    when(sessionRepository.findById(SESSION_ID))
        .thenReturn(
            Optional.of(failedSession(CAMPAIGN_ID, failureCode, attemptCount, CURRENT_ATTEMPT_ID)));
  }

  private void givenGm() {
    when(membershipPort.resolveRole(CAMPAIGN_ID, CALLER_ID))
        .thenReturn(Optional.of(CampaignRole.GM));
  }

  private void assertRetryPrecondition(String expectedCode) {
    assertThatThrownBy(() -> sut.retry(command()))
        .isInstanceOfSatisfying(
            SessionRetryPreconditionException.class,
            exception -> assertThat(exception.code()).isEqualTo(expectedCode));
  }

  private RetrySessionCommand command() {
    return new RetrySessionCommand(SESSION_ID, CALLER_ID, CAMPAIGN_ID);
  }

  private Session failedSession(
      UUID campaignId, String failureCode, int attemptCount, UUID attemptId) {
    return Session.reconstitute(
        SESSION_ID,
        campaignId,
        CALLER_ID,
        SessionStatus.FAILED,
        null,
        failureCode,
        null,
        null,
        Instant.now(),
        Instant.now(),
        attemptCount,
        attemptId,
        "EXTRACTION");
  }
}
