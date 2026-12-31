package com.bluesteel.application.session;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bluesteel.application.model.session.DeleteFailedSessionResult;
import com.bluesteel.application.port.out.campaign.CampaignMembershipPort;
import com.bluesteel.application.port.out.session.SessionRepository;
import com.bluesteel.application.service.session.DeleteSessionService;
import com.bluesteel.domain.campaign.CampaignRole;
import com.bluesteel.domain.exception.SessionDeleteBlockedException;
import com.bluesteel.domain.exception.SessionDeletePreconditionException;
import com.bluesteel.domain.exception.SessionNotFoundException;
import com.bluesteel.domain.exception.UnauthorizedException;
import com.bluesteel.domain.session.Session;
import com.bluesteel.domain.session.SessionStatus;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeleteSessionService")
class DeleteSessionServiceTest {

  @Mock private CampaignMembershipPort membershipPort;
  @Mock private SessionRepository sessionRepository;

  private DeleteSessionService sut;

  private static final UUID CALLER_ID = UUID.randomUUID();
  private static final UUID CAMPAIGN_ID = UUID.randomUUID();
  private static final UUID SESSION_ID = UUID.randomUUID();
  private static final UUID ATTEMPT_ID = UUID.randomUUID();

  @BeforeEach
  void setUp() {
    sut = new DeleteSessionService(membershipPort, sessionRepository);
  }

  @Test
  @DisplayName("should delete a failed session with the GM role and current attempt")
  void delete_gmWithFailedSession_callsGuardedDelete() {
    when(membershipPort.resolveRole(CAMPAIGN_ID, CALLER_ID))
        .thenReturn(Optional.of(CampaignRole.GM));
    Session failed = failedSession();
    when(sessionRepository.findById(SESSION_ID)).thenReturn(Optional.of(failed));
    when(sessionRepository.deleteFailedSession(SESSION_ID, CAMPAIGN_ID, ATTEMPT_ID))
        .thenReturn(DeleteFailedSessionResult.DELETED);

    sut.delete(SESSION_ID, CALLER_ID, CAMPAIGN_ID);

    verify(sessionRepository).deleteFailedSession(SESSION_ID, CAMPAIGN_ID, ATTEMPT_ID);
  }

  @Test
  @DisplayName("should reject failed-session deletion by an editor")
  void delete_editor_throwsUnauthorized() {
    when(membershipPort.resolveRole(CAMPAIGN_ID, CALLER_ID))
        .thenReturn(Optional.of(CampaignRole.EDITOR));

    assertThatThrownBy(() -> sut.delete(SESSION_ID, CALLER_ID, CAMPAIGN_ID))
        .isInstanceOf(UnauthorizedException.class);
  }

  @Test
  @DisplayName("should return not found for a missing or wrong-campaign session")
  void delete_wrongCampaign_throwsNotFound() {
    when(membershipPort.resolveRole(CAMPAIGN_ID, CALLER_ID))
        .thenReturn(Optional.of(CampaignRole.GM));
    when(sessionRepository.findById(SESSION_ID))
        .thenReturn(
            Optional.of(Session.create(SESSION_ID, UUID.randomUUID(), CALLER_ID, Instant.now())));

    assertThatThrownBy(() -> sut.delete(SESSION_ID, CALLER_ID, CAMPAIGN_ID))
        .isInstanceOf(SessionNotFoundException.class);
  }

  @Test
  @DisplayName("should preserve draft discard behavior")
  void delete_draft_transitionsToDiscarded() {
    when(membershipPort.resolveRole(CAMPAIGN_ID, CALLER_ID))
        .thenReturn(Optional.of(CampaignRole.GM));
    Session draft = Session.create(SESSION_ID, CAMPAIGN_ID, CALLER_ID, Instant.now());
    draft.startProcessing();
    draft.toDraft("{}");
    when(sessionRepository.findById(SESSION_ID)).thenReturn(Optional.of(draft));

    sut.delete(SESSION_ID, CALLER_ID, CAMPAIGN_ID);

    verify(sessionRepository).save(draft);
  }

  @Test
  @DisplayName("should reject non-draft and non-failed sessions")
  void delete_committed_throwsInvalidStatus() {
    when(membershipPort.resolveRole(CAMPAIGN_ID, CALLER_ID))
        .thenReturn(Optional.of(CampaignRole.GM));
    Session committed = Session.create(SESSION_ID, CAMPAIGN_ID, CALLER_ID, Instant.now());
    committed.startProcessing();
    committed.toDraft("{}");
    committed.commit(1);
    when(sessionRepository.findById(SESSION_ID)).thenReturn(Optional.of(committed));

    assertThatThrownBy(() -> sut.delete(SESSION_ID, CALLER_ID, CAMPAIGN_ID))
        .isInstanceOf(SessionDeletePreconditionException.class);
  }

  @Test
  @DisplayName("should block failed-session deletion when a protected reference exists")
  void delete_protectedReference_throwsBlocked() {
    when(membershipPort.resolveRole(CAMPAIGN_ID, CALLER_ID))
        .thenReturn(Optional.of(CampaignRole.GM));
    when(sessionRepository.findById(SESSION_ID)).thenReturn(Optional.of(failedSession()));
    when(sessionRepository.deleteFailedSession(SESSION_ID, CAMPAIGN_ID, ATTEMPT_ID))
        .thenReturn(DeleteFailedSessionResult.BLOCKED);

    assertThatThrownBy(() -> sut.delete(SESSION_ID, CALLER_ID, CAMPAIGN_ID))
        .isInstanceOf(SessionDeleteBlockedException.class);
  }

  @Test
  @DisplayName("should allow deleting a session failed by output truncation")
  void delete_outputTruncatedSession_succeedsWhenUnreferenced() {
    when(membershipPort.resolveRole(CAMPAIGN_ID, CALLER_ID))
        .thenReturn(Optional.of(CampaignRole.GM));
    Session failed = failedSession();
    failed =
        Session.reconstitute(
            failed.id(),
            failed.campaignId(),
            failed.ownerId(),
            failed.status(),
            failed.sequenceNumber(),
            "LLM_OUTPUT_TRUNCATED",
            failed.diffPayload(),
            null,
            failed.createdAt(),
            failed.updatedAt(),
            failed.attemptCount(),
            failed.attemptId(),
            failed.failureStage());
    when(sessionRepository.findById(SESSION_ID)).thenReturn(Optional.of(failed));
    when(sessionRepository.deleteFailedSession(SESSION_ID, CAMPAIGN_ID, ATTEMPT_ID))
        .thenReturn(DeleteFailedSessionResult.DELETED);

    sut.delete(SESSION_ID, CALLER_ID, CAMPAIGN_ID);

    verify(sessionRepository).deleteFailedSession(SESSION_ID, CAMPAIGN_ID, ATTEMPT_ID);
  }

  private Session failedSession() {
    Session session =
        Session.reconstitute(
            SESSION_ID,
            CAMPAIGN_ID,
            CALLER_ID,
            SessionStatus.FAILED,
            null,
            "EXTRACTION_FAILED",
            null,
            null,
            Instant.now(),
            Instant.now(),
            1,
            ATTEMPT_ID,
            "EXTRACTION");
    return session;
  }
}
