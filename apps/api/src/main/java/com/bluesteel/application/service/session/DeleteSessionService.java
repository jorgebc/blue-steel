package com.bluesteel.application.service.session;

import com.bluesteel.application.model.session.DeleteFailedSessionResult;
import com.bluesteel.application.port.in.session.DeleteSessionUseCase;
import com.bluesteel.application.port.out.campaign.CampaignMembershipPort;
import com.bluesteel.application.port.out.session.SessionRepository;
import com.bluesteel.domain.campaign.CampaignRole;
import com.bluesteel.domain.exception.SessionDeleteBlockedException;
import com.bluesteel.domain.exception.SessionDeletePreconditionException;
import com.bluesteel.domain.exception.SessionNotFoundException;
import com.bluesteel.domain.exception.UnauthorizedException;
import com.bluesteel.domain.session.Session;
import com.bluesteel.domain.session.SessionStatus;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Deletes eligible failed sessions and preserves existing draft discard behavior. */
@Service
public class DeleteSessionService implements DeleteSessionUseCase {

  private final CampaignMembershipPort membershipPort;
  private final SessionRepository sessionRepository;

  public DeleteSessionService(
      CampaignMembershipPort membershipPort, SessionRepository sessionRepository) {
    this.membershipPort = membershipPort;
    this.sessionRepository = sessionRepository;
  }

  @Override
  @Transactional
  public void delete(UUID sessionId, UUID callerId, UUID campaignId) {
    CampaignRole role =
        membershipPort
            .resolveRole(campaignId, callerId)
            .orElseThrow(
                () -> new UnauthorizedException("Caller is not a member of this campaign"));
    if (role != CampaignRole.GM) {
      throw new UnauthorizedException("Only GMs may delete sessions");
    }

    Session session =
        sessionRepository
            .findById(sessionId)
            .filter(found -> found.campaignId().equals(campaignId))
            .orElseThrow(() -> new SessionNotFoundException("Session not found"));

    if (session.status() == SessionStatus.DRAFT) {
      session.discard();
      sessionRepository.save(session);
      return;
    }
    if (session.status() != SessionStatus.FAILED) {
      throw new SessionDeletePreconditionException(
          "SESSION_INVALID_STATUS", "Only draft or failed sessions may be deleted");
    }

    DeleteFailedSessionResult result =
        sessionRepository.deleteFailedSession(sessionId, campaignId, session.attemptId());
    switch (result) {
      case DELETED -> {}
      case NOT_FOUND, ATTEMPT_MISMATCH -> throw new SessionNotFoundException("Session not found");
      case INVALID_STATUS ->
          throw new SessionDeletePreconditionException(
              "SESSION_INVALID_STATUS", "Only failed sessions may be deleted");
      case BLOCKED -> throw new SessionDeleteBlockedException();
    }
  }
}
