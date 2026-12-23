package com.bluesteel.adapters.out.persistence.session;

import com.bluesteel.application.model.session.DeleteFailedSessionResult;
import com.bluesteel.application.port.out.session.SessionRepository;
import com.bluesteel.domain.session.Session;
import com.bluesteel.domain.session.SessionStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** JPA-backed implementation of {@link SessionRepository}. */
@Component
public class SessionPersistenceAdapter implements SessionRepository {

  private final SessionJpaRepository jpaRepository;
  private final JdbcTemplate jdbcTemplate;

  public SessionPersistenceAdapter(
      @Lazy SessionJpaRepository jpaRepository, @Lazy JdbcTemplate jdbcTemplate) {
    this.jpaRepository = jpaRepository;
    this.jdbcTemplate = jdbcTemplate;
  }

  @Override
  public void save(Session session) {
    jpaRepository.save(toEntity(session));
  }

  @Override
  public int claimDailySubmissionQuota(UUID ownerId, int dailyLimit) {
    List<Integer> claimed =
        jdbcTemplate.query(
            """
            INSERT INTO session_submission_quotas
              (user_id, quota_date, accepted_count, created_at, updated_at)
            VALUES (?, (clock_timestamp() AT TIME ZONE 'UTC')::date, 1, now(), now())
            ON CONFLICT (user_id) DO UPDATE
            SET quota_date = EXCLUDED.quota_date,
                accepted_count = CASE
                  WHEN session_submission_quotas.quota_date = EXCLUDED.quota_date
                  THEN session_submission_quotas.accepted_count + 1
                  ELSE 1
                END,
                updated_at = clock_timestamp()
            WHERE session_submission_quotas.quota_date <> EXCLUDED.quota_date
               OR session_submission_quotas.accepted_count < ?
            RETURNING accepted_count
            """,
            (rs, rowNum) -> rs.getInt(1),
            ownerId,
            dailyLimit);
    return claimed.isEmpty() ? 0 : claimed.getFirst();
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
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public int heartbeatProcessingAttempt(UUID sessionId, UUID attemptId) {
    return jpaRepository.heartbeatProcessingAttempt(sessionId, attemptId);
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
  @Transactional
  public DeleteFailedSessionResult deleteFailedSession(
      UUID sessionId, UUID campaignId, UUID currentAttemptId) {
    try {
      List<LockedSession> locked =
          jdbcTemplate.query(
              """
              SELECT status, attempt_id
              FROM sessions
              WHERE id = ? AND campaign_id = ?
              FOR UPDATE
              """,
              (rs, rowNum) -> {
                return new LockedSession(
                    rs.getString("status"), rs.getObject("attempt_id", UUID.class));
              },
              sessionId,
              campaignId);
      if (locked.isEmpty()) {
        return DeleteFailedSessionResult.NOT_FOUND;
      }
      LockedSession session = locked.getFirst();
      if (!"failed".equals(session.status())) {
        return DeleteFailedSessionResult.INVALID_STATUS;
      }
      if (session.attemptId() == null
          || currentAttemptId == null
          || !session.attemptId().equals(currentAttemptId)) {
        return DeleteFailedSessionResult.ATTEMPT_MISMATCH;
      }

      if (hasProtectedReferences(sessionId, campaignId)) {
        return DeleteFailedSessionResult.BLOCKED;
      }

      jdbcTemplate.update("DELETE FROM narrative_blocks WHERE session_id = ?", sessionId);
      int deleted =
          jdbcTemplate.update(
              """
              DELETE FROM sessions
              WHERE id = ? AND campaign_id = ? AND status = 'failed'
                AND attempt_id IS NOT DISTINCT FROM ?
              """,
              sessionId,
              campaignId,
              currentAttemptId);
      return deleted == 1
          ? DeleteFailedSessionResult.DELETED
          : DeleteFailedSessionResult.ATTEMPT_MISMATCH;
    } catch (DataAccessException ex) {
      return DeleteFailedSessionResult.BLOCKED;
    }
  }

  private boolean hasProtectedReferences(UUID sessionId, UUID campaignId) {
    Boolean proposal =
        jdbcTemplate.queryForObject(
            "SELECT EXISTS (SELECT 1 FROM proposals WHERE session_id = ?)",
            Boolean.class,
            sessionId);
    if (Boolean.TRUE.equals(proposal)) {
      return true;
    }

    Boolean worldState =
        jdbcTemplate.queryForObject(
            """
            SELECT EXISTS (
              SELECT 1 FROM actors WHERE created_in_session_id = ?
              UNION ALL SELECT 1 FROM actor_versions WHERE session_id = ?
              UNION ALL SELECT 1 FROM spaces WHERE created_in_session_id = ?
              UNION ALL SELECT 1 FROM space_versions WHERE session_id = ?
              UNION ALL SELECT 1 FROM events WHERE created_in_session_id = ?
              UNION ALL SELECT 1 FROM event_versions WHERE session_id = ?
              UNION ALL SELECT 1 FROM relations WHERE created_in_session_id = ?
              UNION ALL SELECT 1 FROM relation_versions WHERE session_id = ?
              UNION ALL SELECT 1 FROM entity_embeddings WHERE session_id = ?
            )
            """,
            Boolean.class,
            sessionId,
            sessionId,
            sessionId,
            sessionId,
            sessionId,
            sessionId,
            sessionId,
            sessionId,
            sessionId);
    if (Boolean.TRUE.equals(worldState)) {
      return true;
    }

    Boolean citation =
        jdbcTemplate.queryForObject(
            """
            SELECT EXISTS (
              SELECT 1
              FROM query_log
              WHERE campaign_id = ?
                AND citations IS NOT NULL
                AND CASE
                  WHEN jsonb_typeof(citations) = 'array'
                  THEN EXISTS (
                    SELECT 1
                    FROM jsonb_array_elements(citations) item
                    WHERE item ->> 'sessionId' = CAST(? AS text)
                  )
                  ELSE TRUE
                END
            )
            """,
            Boolean.class,
            campaignId,
            sessionId);
    return Boolean.TRUE.equals(citation);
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

  private record LockedSession(String status, UUID attemptId) {}
}
