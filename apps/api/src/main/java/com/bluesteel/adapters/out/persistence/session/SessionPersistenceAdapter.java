package com.bluesteel.adapters.out.persistence.session;

import com.bluesteel.application.port.out.session.SessionRepository;
import com.bluesteel.domain.session.Session;
import com.bluesteel.domain.session.SessionStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** JPA-backed implementation of {@link SessionRepository}. */
@Component
public class SessionPersistenceAdapter implements SessionRepository {

  private final SessionJpaRepository jpaRepository;

  public SessionPersistenceAdapter(@Lazy SessionJpaRepository jpaRepository) {
    this.jpaRepository = jpaRepository;
  }

  @Override
  public void save(Session session) {
    jpaRepository.save(toEntity(session));
  }

  @Override
  @Transactional
  public int claimInitialAttempt(UUID sessionId, UUID attemptId) {
    return jpaRepository.claimInitialAttempt(sessionId, attemptId);
  }

  @Override
  @Transactional
  public int claimRetryAttempt(
      UUID sessionId,
      UUID campaignId,
      UUID expectedAttemptId,
      int expectedAttemptCount,
      String expectedFailureReason,
      UUID newAttemptId) {
    return jpaRepository.claimRetryAttempt(
        sessionId,
        campaignId,
        expectedAttemptId,
        expectedAttemptCount,
        expectedFailureReason,
        newAttemptId);
  }

  @Override
  @Transactional
  public int saveProcessingAttempt(UUID sessionId, UUID attemptId) {
    return jpaRepository.saveProcessingAttempt(sessionId, attemptId);
  }

  @Override
  @Transactional
  public int saveDraftAttempt(UUID sessionId, UUID attemptId, String diffPayload) {
    return jpaRepository.saveDraftAttempt(sessionId, attemptId, diffPayload);
  }

  @Override
  @Transactional
  public int saveFailureAttempt(
      UUID sessionId, UUID attemptId, String failureReason, String failureStage) {
    return jpaRepository.saveFailureAttempt(sessionId, attemptId, failureReason, failureStage);
  }

  @Override
  public Optional<Session> findById(UUID id) {
    return jpaRepository.findById(id).map(this::toDomain);
  }

  @Override
  public Optional<Session> findActiveByCampaignId(UUID campaignId) {
    return jpaRepository.findActiveByCampaignId(campaignId).map(this::toDomain);
  }

  @Override
  public List<Session> findByCampaignId(UUID campaignId, int page, int size) {
    Sort sort =
        Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("sequenceNumber").nullsLast());
    return jpaRepository.findByCampaignId(campaignId, PageRequest.of(page, size, sort)).stream()
        .map(this::toDomain)
        .toList();
  }

  @Override
  public long countByCampaignId(UUID campaignId) {
    return jpaRepository.countByCampaignId(campaignId);
  }

  @Override
  public int nextSequenceNumber(UUID campaignId) {
    return jpaRepository.nextSequenceNumber(campaignId);
  }

  @Override
  public Optional<UUID> findLatestCommittedSessionId(UUID campaignId) {
    return jpaRepository.findLatestCommittedSessionId(campaignId);
  }

  private Session toDomain(SessionJpaEntity e) {
    return Session.reconstitute(
        e.getId(),
        e.getCampaignId(),
        e.getOwnerId(),
        SessionStatus.valueOf(e.getStatus().toUpperCase()),
        e.getSequenceNumber(),
        e.getFailureReason(),
        e.getDiffPayload(),
        e.getCommittedAt(),
        e.getCreatedAt(),
        e.getUpdatedAt(),
        e.getAttemptCount(),
        e.getAttemptId(),
        e.getFailureStage());
  }

  private SessionJpaEntity toEntity(Session s) {
    return new SessionJpaEntity(
        s.id(),
        s.campaignId(),
        s.ownerId(),
        s.status().name().toLowerCase(),
        s.sequenceNumber(),
        s.failureReason(),
        s.diffPayload(),
        s.committedAt(),
        s.createdAt(),
        s.updatedAt(),
        s.attemptCount(),
        s.attemptId(),
        s.failureStage());
  }
}
