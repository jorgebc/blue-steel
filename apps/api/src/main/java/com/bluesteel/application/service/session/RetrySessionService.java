package com.bluesteel.application.service.session;

import com.bluesteel.application.event.SessionSubmittedEvent;
import com.bluesteel.application.model.session.RetrySessionCommand;
import com.bluesteel.application.model.session.RetrySessionResult;
import com.bluesteel.application.port.in.session.RetrySessionUseCase;
import com.bluesteel.application.port.out.campaign.CampaignMembershipPort;
import com.bluesteel.application.port.out.session.SessionRepository;
import com.bluesteel.domain.campaign.CampaignRole;
import com.bluesteel.domain.exception.ActiveSessionExistsException;
import com.bluesteel.domain.exception.SessionNotFoundException;
import com.bluesteel.domain.exception.SessionRetryInProgressException;
import com.bluesteel.domain.exception.SessionRetryPreconditionException;
import com.bluesteel.domain.exception.UnauthorizedException;
import com.bluesteel.domain.session.Session;
import com.bluesteel.domain.session.SessionFailurePolicy;
import com.bluesteel.domain.session.SessionStatus;
import java.sql.SQLException;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Claims and dispatches a GM-authorized manual retry for a failed session. */
@Service
public class RetrySessionService implements RetrySessionUseCase {

  private static final Logger log = LoggerFactory.getLogger(RetrySessionService.class);

  private final CampaignMembershipPort membershipPort;
  private final SessionRepository sessionRepository;
  private final ApplicationEventPublisher eventPublisher;
  private final Supplier<UUID> attemptIdSupplier;

  @Autowired
  public RetrySessionService(
      CampaignMembershipPort membershipPort,
      SessionRepository sessionRepository,
      ApplicationEventPublisher eventPublisher) {
    this(membershipPort, sessionRepository, eventPublisher, UUID::randomUUID);
  }

  public RetrySessionService(
      CampaignMembershipPort membershipPort,
      SessionRepository sessionRepository,
      ApplicationEventPublisher eventPublisher,
      Supplier<UUID> attemptIdSupplier) {
    this.membershipPort = membershipPort;
    this.sessionRepository = sessionRepository;
    this.eventPublisher = eventPublisher;
    this.attemptIdSupplier = attemptIdSupplier;
  }

  @Override
  @Transactional
  public RetrySessionResult retry(RetrySessionCommand command) {
    CampaignRole role =
        membershipPort
            .resolveRole(command.campaignId(), command.callerId())
            .orElseThrow(
                () -> new UnauthorizedException("Caller is not a member of this campaign"));
    if (role != CampaignRole.GM) {
      throw new UnauthorizedException("Only GMs may retry failed sessions");
    }

    Session session = findCampaignSession(command.sessionId(), command.campaignId());
    if (session.status() == SessionStatus.PROCESSING) {
      throw new SessionRetryInProgressException();
    }
    if (session.status() != SessionStatus.FAILED) {
      throw new SessionRetryPreconditionException(
          "SESSION_INVALID_STATUS", "Only failed sessions may be retried");
    }
    if (session.attemptCount() >= SessionFailurePolicy.MAX_ATTEMPTS) {
      throw new SessionRetryPreconditionException(
          "SESSION_RETRY_LIMIT_REACHED", "The session has reached its retry limit");
    }
    if (!SessionFailurePolicy.isRetryable(session.failureReason(), session.attemptCount())) {
      throw new SessionRetryPreconditionException(
          "SESSION_NOT_RETRYABLE", "This session failure cannot be retried");
    }

    sessionRepository
        .findActiveByCampaignId(command.campaignId())
        .ifPresent(
            active -> {
              throw new ActiveSessionExistsException(active.id());
            });

    UUID newAttemptId = attemptIdSupplier.get();
    int claimed;
    try {
      claimed =
          sessionRepository.claimRetryAttempt(
              session.id(),
              command.campaignId(),
              session.attemptId(),
              session.attemptCount(),
              session.failureReason(),
              newAttemptId);
    } catch (DataIntegrityViolationException e) {
      if (isUniqueConstraintViolation(e)) {
        throw new ActiveSessionExistsException(null);
      }
      throw e;
    }
    if (claimed != 1) {
      handleLostClaim(command, session);
    }

    eventPublisher.publishEvent(
        new SessionSubmittedEvent(session.id(), session.campaignId(), newAttemptId, true));

    log.info(
        "Session retry claimed sessionId={} campaignId={} attemptCount={}",
        session.id(),
        session.campaignId(),
        session.attemptCount() + 1);
    return new RetrySessionResult(
        session.id(), SessionStatus.PROCESSING, session.attemptCount() + 1);
  }

  private Session findCampaignSession(UUID sessionId, UUID campaignId) {
    return sessionRepository
        .findById(sessionId)
        .filter(session -> session.campaignId().equals(campaignId))
        .orElseThrow(() -> new SessionNotFoundException("Session not found"));
  }

  private void handleLostClaim(RetrySessionCommand command, Session previousState) {
    Session current = findCampaignSession(command.sessionId(), command.campaignId());
    if (current.status() == SessionStatus.PROCESSING) {
      throw new SessionRetryInProgressException();
    }
    if (current.attemptCount() >= SessionFailurePolicy.MAX_ATTEMPTS) {
      throw new SessionRetryPreconditionException(
          "SESSION_RETRY_LIMIT_REACHED", "The session has reached its retry limit");
    }
    if (current.status() == SessionStatus.FAILED
        && !Objects.equals(current.attemptId(), previousState.attemptId())) {
      throw new SessionRetryInProgressException();
    }
    throw new SessionRetryPreconditionException(
        "SESSION_INVALID_STATUS", "The session is no longer eligible for retry");
  }

  private boolean isUniqueConstraintViolation(DataIntegrityViolationException exception) {
    Throwable cause = exception;
    while (cause != null) {
      if (cause instanceof SQLException sqlException
          && "23505".equals(sqlException.getSQLState())) {
        return true;
      }
      cause = cause.getCause();
    }
    return false;
  }
}
