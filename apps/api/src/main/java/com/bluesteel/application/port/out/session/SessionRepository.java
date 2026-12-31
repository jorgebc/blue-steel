package com.bluesteel.application.port.out.session;

import com.bluesteel.application.model.session.DeleteFailedSessionResult;
import com.bluesteel.domain.session.Session;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Driven port for persisting and querying {@link Session} aggregates. */
public interface SessionRepository {

  /** Persists a new or updated session. */
  void save(Session session);

  /**
   * Atomically consumes a daily slot, returning the new count or zero when the limit is reached.
   */
  int claimDailySubmissionQuota(UUID ownerId, int dailyLimit);

  /** Atomically claims PENDING as one initial attempt. */
  int claimInitialAttempt(UUID sessionId, UUID attemptId);

  /** Atomically claims an eligible FAILED row as the next attempt. */
  int claimRetryAttempt(
      UUID sessionId,
      UUID campaignId,
      UUID expectedAttemptId,
      int expectedAttemptCount,
      String expectedFailureReason,
      UUID newAttemptId);

  /** Commits a fenced processing heartbeat for the current attempt in its own transaction. */
  int heartbeatProcessingAttempt(UUID sessionId, UUID attemptId);

  /** Fenced draft diff write for the current attempt. */
  int saveDraftAttempt(UUID sessionId, UUID attemptId, String diffPayload);

  /** Fenced failure write for the current attempt. */
  int saveFailureAttempt(UUID sessionId, UUID attemptId, String failureReason, String failureStage);

  /** Returns the session by id, or empty if not found. */
  Optional<Session> findById(UUID id);

  /** Deletes an eligible failed session and its narrative in one guarded transaction. */
  DeleteFailedSessionResult deleteFailedSession(
      UUID sessionId, UUID campaignId, UUID currentAttemptId);

  /**
   * Returns one offset-paginated page of the campaign's sessions, ordered by sequence number (nulls
   * last) then creation time. {@code page} is zero-based; {@code size} is the page length (D-055).
   */
  List<Session> findByCampaignId(UUID campaignId, int page, int size);

  /** Returns the total number of sessions in the campaign across all pages. */
  long countByCampaignId(UUID campaignId);

  /**
   * Returns the single active session for a campaign (in {@code processing} or {@code draft}
   * status), or empty if none exists. Backs the D-054 single-active-session enforcement.
   */
  Optional<Session> findActiveByCampaignId(UUID campaignId);

  /**
   * Returns {@code MAX(sequence_number) + 1} across committed sessions for the campaign (D-069).
   * Returns {@code 1} when no committed sessions exist. Must be called inside the commit
   * {@code @Transactional} boundary so the result is serialized by the one-active-draft lock.
   */
  int nextSequenceNumber(UUID campaignId);

  /**
   * Returns the id of the campaign's committed session with the highest {@code sequence_number}, or
   * empty when none has committed. Backs the proposal-approval version stamp, keeping {@code
   * version_number}↔session ordering monotonic (D-107).
   */
  Optional<UUID> findLatestCommittedSessionId(UUID campaignId);
}
