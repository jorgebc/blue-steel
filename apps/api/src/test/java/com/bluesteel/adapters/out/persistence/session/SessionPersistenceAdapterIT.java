package com.bluesteel.adapters.out.persistence.session;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.bluesteel.TestcontainersPostgresBaseIT;
import com.bluesteel.adapters.out.persistence.campaign.CampaignPersistenceAdapter;
import com.bluesteel.adapters.out.persistence.user.UserPersistenceAdapter;
import com.bluesteel.application.model.session.DeleteFailedSessionResult;
import com.bluesteel.domain.campaign.Campaign;
import com.bluesteel.domain.session.Session;
import com.bluesteel.domain.session.SessionStatus;
import com.bluesteel.domain.user.User;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

@DisplayName("SessionPersistenceAdapter")
class SessionPersistenceAdapterIT extends TestcontainersPostgresBaseIT {

  @Autowired private SessionPersistenceAdapter adapter;
  @Autowired private SessionRecoveryAdapter recoveryAdapter;
  @Autowired private UserPersistenceAdapter userAdapter;
  @Autowired private CampaignPersistenceAdapter campaignAdapter;
  @Autowired private JdbcTemplate jdbcTemplate;

  private UUID ownerId;
  private UUID campaignId;

  @BeforeEach
  void setUp() {
    UUID userId = UUID.randomUUID();
    User user =
        User.create(
            userId,
            userId + "@example.com",
            "$2a$10$hash",
            false,
            false,
            Instant.now().truncatedTo(ChronoUnit.MICROS));
    userAdapter.save(user);
    ownerId = userId;

    UUID cId = UUID.randomUUID();
    Campaign campaign =
        Campaign.create(
            cId, "Campaign-" + cId, userId, Instant.now().truncatedTo(ChronoUnit.MICROS));
    campaignAdapter.save(campaign);
    campaignId = cId;
  }

  @Test
  @DisplayName("should save and find a session by id")
  void saveAndFindById() {
    UUID id = UUID.randomUUID();
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
    Session session = Session.create(id, campaignId, ownerId, now);

    adapter.save(session);
    Optional<Session> found = adapter.findById(id);

    assertThat(found).isPresent();
    assertThat(found.get().id()).isEqualTo(id);
    assertThat(found.get().campaignId()).isEqualTo(campaignId);
    assertThat(found.get().ownerId()).isEqualTo(ownerId);
    assertThat(found.get().status()).isEqualTo(SessionStatus.PENDING);
    assertThat(found.get().failureReason()).isNull();
    assertThat(found.get().diffPayload()).isNull();
  }

  @Test
  @DisplayName("should commit a heartbeat that prevents recovery of an active attempt")
  void heartbeatProcessingAttempt_recentHeartbeatIsNotRecovered() {
    UUID sessionId = UUID.randomUUID();
    UUID attemptId = UUID.randomUUID();
    adapter.save(Session.create(sessionId, campaignId, ownerId, Instant.now()));
    assertThat(adapter.claimInitialAttempt(sessionId, attemptId)).isEqualTo(1);
    jdbcTemplate.update(
        "UPDATE sessions SET updated_at = now() - interval '11 minutes' WHERE id = ?", sessionId);

    assertThat(adapter.heartbeatProcessingAttempt(sessionId, attemptId)).isEqualTo(1);
    assertThat(recoveryAdapter.recoverTimedOutSessions(10)).isZero();
    assertThat(adapter.findById(sessionId))
        .get()
        .extracting(Session::status)
        .isEqualTo(SessionStatus.PROCESSING);
  }

  @Test
  @DisplayName("should return empty when session is not found by id")
  void findById_notFound_returnsEmpty() {
    assertThat(adapter.findById(UUID.randomUUID())).isEmpty();
  }

  @Test
  @DisplayName("should find active (processing) session by campaign id")
  void findActiveByCampaignId_processing_returnsSession() {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
    Session session = Session.create(UUID.randomUUID(), campaignId, ownerId, now);
    session.startProcessing();
    adapter.save(session);

    Optional<Session> found = adapter.findActiveByCampaignId(campaignId);

    assertThat(found).isPresent();
    assertThat(found.get().status()).isEqualTo(SessionStatus.PROCESSING);
  }

  @Test
  @DisplayName("should return empty when no active session exists for the campaign")
  void findActiveByCampaignId_noActive_returnsEmpty() {
    assertThat(adapter.findActiveByCampaignId(campaignId)).isEmpty();
  }

  @Test
  @DisplayName("should not return a failed session as active")
  void findActiveByCampaignId_failed_returnsEmpty() {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
    Session session = Session.create(UUID.randomUUID(), campaignId, ownerId, now);
    session.markFailed("TEST");
    adapter.save(session);

    assertThat(adapter.findActiveByCampaignId(campaignId)).isEmpty();
  }

  @Test
  @DisplayName("should persist status transitions")
  void save_afterTransition_persistsNewStatus() {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
    Session session = Session.create(UUID.randomUUID(), campaignId, ownerId, now);
    adapter.save(session);

    session.markFailed("PIPELINE_NOT_IMPLEMENTED");
    adapter.save(session);

    Optional<Session> found = adapter.findById(session.id());
    assertThat(found).isPresent();
    assertThat(found.get().status()).isEqualTo(SessionStatus.FAILED);
    assertThat(found.get().failureReason()).isEqualTo("PIPELINE_NOT_IMPLEMENTED");
  }

  @Test
  @DisplayName("should throw when saving a second active session for the same campaign (D-054)")
  void save_secondActiveSession_throwsDataIntegrityViolation() {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
    Session first = Session.create(UUID.randomUUID(), campaignId, ownerId, now);
    first.startProcessing();
    adapter.save(first);

    Session second = Session.create(UUID.randomUUID(), campaignId, ownerId, now);
    second.startProcessing();

    assertThatThrownBy(() -> adapter.save(second))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  @DisplayName("should return 1 when no committed sessions exist for the campaign")
  void nextSequenceNumber_noneCommitted_returnsOne() {
    assertThat(adapter.nextSequenceNumber(campaignId)).isEqualTo(1);
  }

  @Test
  @DisplayName("should return MAX(sequence_number)+1 across committed sessions (D-069)")
  void nextSequenceNumber_withCommittedSessions_returnsMaxPlusOne() {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);

    for (int i = 1; i <= 3; i++) {
      Session s = Session.create(UUID.randomUUID(), campaignId, ownerId, now);
      s.startProcessing();
      s.toDraft("{}");
      s.commit(i);
      adapter.save(s);
    }

    assertThat(adapter.nextSequenceNumber(campaignId)).isEqualTo(4);
  }

  @Test
  @DisplayName("should not count non-committed sessions when computing next sequence number")
  void nextSequenceNumber_ignoresNonCommittedSessions() {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);

    Session committed = Session.create(UUID.randomUUID(), campaignId, ownerId, now);
    committed.startProcessing();
    committed.toDraft("{}");
    committed.commit(1);
    adapter.save(committed);

    Session failed = Session.create(UUID.randomUUID(), campaignId, ownerId, now);
    failed.markFailed("REASON");
    adapter.save(failed);

    assertThat(adapter.nextSequenceNumber(campaignId)).isEqualTo(2);
  }

  @Test
  @DisplayName("should order sessions newest-first by creation time")
  void findByCampaignId_ordersNewestFirst() {
    Instant base = Instant.now().truncatedTo(ChronoUnit.MICROS);
    committedSession(1, base.minusSeconds(30));
    committedSession(2, base.minusSeconds(20));
    // the most recently created session — an active draft with no sequence number yet
    Session draft = Session.create(UUID.randomUUID(), campaignId, ownerId, base.minusSeconds(10));
    draft.startProcessing();
    draft.toDraft("{}");
    adapter.save(draft);

    List<Session> page = adapter.findByCampaignId(campaignId, 0, 10);

    assertThat(page).hasSize(3);
    assertThat(page.get(0).sequenceNumber()).isNull(); // newest (draft)
    assertThat(page.get(1).sequenceNumber()).isEqualTo(2);
    assertThat(page.get(2).sequenceNumber()).isEqualTo(1); // oldest
  }

  @Test
  @DisplayName("should paginate sessions by page and size")
  void findByCampaignId_paginates() {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
    committedSession(1, now);
    committedSession(2, now);
    committedSession(3, now);

    assertThat(adapter.findByCampaignId(campaignId, 0, 2)).hasSize(2);
    assertThat(adapter.findByCampaignId(campaignId, 1, 2)).hasSize(1);
  }

  @Test
  @DisplayName("should count all sessions for the campaign")
  void countByCampaignId_returnsTotal() {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
    committedSession(1, now);
    committedSession(2, now);

    assertThat(adapter.countByCampaignId(campaignId)).isEqualTo(2);
  }

  @Test
  @DisplayName("should return empty latest-committed-session id when none has committed (D-107)")
  void findLatestCommittedSessionId_noneCommitted_returnsEmpty() {
    assertThat(adapter.findLatestCommittedSessionId(campaignId)).isEmpty();
  }

  @Test
  @DisplayName("should return the committed session with the highest sequence number (D-107)")
  void findLatestCommittedSessionId_returnsHighestSequence() {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
    committedSession(1, now);
    Session latest = committedSession(2, now);

    // a later non-committed draft must not win over the committed session
    Session draft = Session.create(UUID.randomUUID(), campaignId, ownerId, now);
    draft.startProcessing();
    draft.toDraft("{}");
    adapter.save(draft);

    assertThat(adapter.findLatestCommittedSessionId(campaignId)).contains(latest.id());
  }

  @Test
  @DisplayName("should reject stale diff and failure writes from an old attempt")
  void staleAttemptWrites_areRejected() {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
    Session session = Session.create(UUID.randomUUID(), campaignId, ownerId, now);
    adapter.save(session);

    UUID currentAttempt = UUID.randomUUID();
    assertThat(adapter.claimInitialAttempt(session.id(), currentAttempt)).isEqualTo(1);
    assertThat(adapter.saveDraftAttempt(session.id(), UUID.randomUUID(), "{}")).isEqualTo(0);
    assertThat(
            adapter.saveFailureAttempt(
                session.id(), UUID.randomUUID(), "EXTRACTION_FAILED", "EXTRACTION"))
        .isEqualTo(0);

    Map<String, Object> row =
        jdbcTemplate.queryForMap(
            "SELECT status, attempt_id, failure_reason FROM sessions WHERE id = ?", session.id());
    assertThat(row.get("status")).isEqualTo("processing");
    assertThat(row.get("attempt_id")).isEqualTo(currentAttempt);
    assertThat(row.get("failure_reason")).isNull();
  }

  @Test
  @DisplayName("should allow exactly one concurrent initial attempt claim")
  void duplicateInitialClaims_haveOneWinner() {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
    Session session = Session.create(UUID.randomUUID(), campaignId, ownerId, now);
    adapter.save(session);

    UUID firstAttempt = UUID.randomUUID();
    UUID secondAttempt = UUID.randomUUID();
    int first = adapter.claimInitialAttempt(session.id(), firstAttempt);
    int second = adapter.claimInitialAttempt(session.id(), secondAttempt);

    assertThat(first + second).isEqualTo(1);
    assertThat(adapter.findById(session.id()).orElseThrow().status())
        .isEqualTo(SessionStatus.PROCESSING);
  }

  @Test
  @DisplayName("should allow exactly one concurrent retry claim for a failed session")
  void duplicateRetryClaims_haveOneWinner() throws Exception {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
    UUID currentAttemptId = UUID.randomUUID();
    Session failed =
        Session.reconstitute(
            UUID.randomUUID(),
            campaignId,
            ownerId,
            SessionStatus.FAILED,
            null,
            "PIPELINE_TIMEOUT",
            null,
            null,
            now,
            now,
            1,
            currentAttemptId,
            "RECOVERY");
    adapter.save(failed);

    UUID firstAttemptId = UUID.randomUUID();
    UUID secondAttemptId = UUID.randomUUID();
    CountDownLatch ready = new CountDownLatch(2);
    CountDownLatch start = new CountDownLatch(1);
    ExecutorService executor = Executors.newFixedThreadPool(2);
    try {
      Future<Integer> first =
          executor.submit(
              () -> {
                ready.countDown();
                start.await();
                return adapter.claimRetryAttempt(
                    failed.id(),
                    campaignId,
                    currentAttemptId,
                    1,
                    "PIPELINE_TIMEOUT",
                    firstAttemptId);
              });
      Future<Integer> second =
          executor.submit(
              () -> {
                ready.countDown();
                start.await();
                return adapter.claimRetryAttempt(
                    failed.id(),
                    campaignId,
                    currentAttemptId,
                    1,
                    "PIPELINE_TIMEOUT",
                    secondAttemptId);
              });
      ready.await();
      start.countDown();

      int firstResult = first.get();
      int secondResult = second.get();

      assertThat(firstResult + secondResult).isEqualTo(1);
      Session claimed = adapter.findById(failed.id()).orElseThrow();
      assertThat(claimed.status()).isEqualTo(SessionStatus.PROCESSING);
      assertThat(claimed.attemptCount()).isEqualTo(2);
      assertThat(claimed.attemptId()).isIn(firstAttemptId, secondAttemptId);
      assertThat(claimed.failureReason()).isNull();
      assertThat(claimed.failureStage()).isNull();
      assertThat(claimed.diffPayload()).isNull();
    } finally {
      executor.shutdownNow();
    }
  }

  @Test
  @DisplayName("should allow the third manual retry as the fourth total attempt")
  void thirdManualRetry_claimsFourthAttempt() {
    UUID currentAttemptId = UUID.randomUUID();
    UUID nextAttemptId = UUID.randomUUID();
    Session failed =
        Session.reconstitute(
            UUID.randomUUID(),
            campaignId,
            ownerId,
            SessionStatus.FAILED,
            null,
            "PIPELINE_TIMEOUT",
            null,
            null,
            Instant.now(),
            Instant.now(),
            3,
            currentAttemptId,
            "RECOVERY");
    adapter.save(failed);

    assertThat(
            adapter.claimRetryAttempt(
                failed.id(), campaignId, currentAttemptId, 3, "PIPELINE_TIMEOUT", nextAttemptId))
        .isEqualTo(1);
    assertThat(adapter.findById(failed.id()).orElseThrow().attemptCount()).isEqualTo(4);
  }

  @Test
  @DisplayName("should enforce the daily submission quota atomically under concurrent requests")
  void dailySubmissionQuota_concurrentClaimsNeverExceedLimit() throws Exception {
    int quotaLimit = 10;
    int requestCount = 20;
    CountDownLatch ready = new CountDownLatch(requestCount);
    CountDownLatch start = new CountDownLatch(1);
    ExecutorService executor = Executors.newFixedThreadPool(requestCount);
    try {
      List<Future<Integer>> claims = new ArrayList<>();
      for (int i = 0; i < requestCount; i++) {
        claims.add(
            executor.submit(
                () -> {
                  ready.countDown();
                  start.await();
                  return adapter.claimDailySubmissionQuota(ownerId, quotaLimit);
                }));
      }

      ready.await();
      start.countDown();
      long accepted = 0;
      for (Future<Integer> claim : claims) {
        if (claim.get() > 0) {
          accepted++;
        }
      }

      assertThat(accepted).isEqualTo(quotaLimit);
      assertThat(
              jdbcTemplate.queryForObject(
                  "SELECT accepted_count FROM session_submission_quotas WHERE user_id = ?",
                  Integer.class,
                  ownerId))
          .isEqualTo(quotaLimit);
    } finally {
      executor.shutdownNow();
    }
  }

  @Test
  @DisplayName("should not reset the daily quota when a failed session row is deleted")
  void dailySubmissionQuota_failedSessionDeletionDoesNotRestoreSlot() {
    assertThat(adapter.claimDailySubmissionQuota(ownerId, 1)).isEqualTo(1);

    UUID attemptId = UUID.randomUUID();
    Session failed = failedSession(attemptId);
    adapter.save(failed);
    assertThat(adapter.deleteFailedSession(failed.id(), campaignId, attemptId))
        .isEqualTo(DeleteFailedSessionResult.DELETED);

    assertThat(adapter.claimDailySubmissionQuota(ownerId, 1)).isZero();
  }

  @Test
  @DisplayName(
      "should delete a failed session and its narrative when no protected references exist")
  void deleteFailedSession_noReferences_removesSessionAndNarrative() {
    UUID attemptId = UUID.randomUUID();
    Session failed = failedSession(attemptId);
    adapter.save(failed);
    jdbcTemplate.update(
        """
        INSERT INTO narrative_blocks
          (id, session_id, raw_summary_text, token_count, created_at)
        VALUES (?, ?, 'raw summary', 2, now())
        """,
        UUID.randomUUID(),
        failed.id());

    assertThat(adapter.deleteFailedSession(failed.id(), campaignId, attemptId))
        .isEqualTo(DeleteFailedSessionResult.DELETED);
    assertThat(adapter.findById(failed.id())).isEmpty();
    assertThat(
            jdbcTemplate.queryForObject(
                "SELECT count(*) FROM narrative_blocks WHERE session_id = ?",
                Integer.class,
                failed.id()))
        .isZero();
  }

  @Test
  @DisplayName("should block deletion when a proposal references the failed session")
  void deleteFailedSession_proposalReference_isBlocked() {
    UUID attemptId = UUID.randomUUID();
    Session failed = failedSession(attemptId);
    adapter.save(failed);
    jdbcTemplate.update(
        """
        INSERT INTO proposals
          (id, campaign_id, author_id, status, created_at, session_id)
        VALUES (?, ?, ?, 'open', now(), ?)
        """,
        UUID.randomUUID(),
        campaignId,
        ownerId,
        failed.id());

    assertThat(adapter.deleteFailedSession(failed.id(), campaignId, attemptId))
        .isEqualTo(DeleteFailedSessionResult.BLOCKED);
    assertThat(adapter.findById(failed.id())).isPresent();
  }

  @Test
  @DisplayName("should block deletion when a cascade-backed world-state row references the session")
  void deleteFailedSession_worldStateReference_isBlocked() {
    UUID attemptId = UUID.randomUUID();
    Session failed = failedSession(attemptId);
    adapter.save(failed);
    jdbcTemplate.update(
        """
        INSERT INTO actors
          (id, campaign_id, owner_id, name, created_at, created_in_session_id)
        VALUES (?, ?, ?, 'Protected Actor', now(), ?)
        """,
        UUID.randomUUID(),
        campaignId,
        ownerId,
        failed.id());

    assertThat(adapter.deleteFailedSession(failed.id(), campaignId, attemptId))
        .isEqualTo(DeleteFailedSessionResult.BLOCKED);
    assertThat(adapter.findById(failed.id())).isPresent();
  }

  @Test
  @DisplayName("should block deletion when an entity embedding references the session")
  void deleteFailedSession_embeddingReference_isBlocked() {
    UUID attemptId = UUID.randomUUID();
    Session failed = failedSession(attemptId);
    adapter.save(failed);
    String vector = "[" + String.join(",", Collections.nCopies(1024, "0")) + "]";
    jdbcTemplate.update(
        """
        INSERT INTO entity_embeddings
          (id, entity_type, entity_id, entity_version_id, session_id, embedding, created_at)
        VALUES (?, 'actor', ?, NULL, ?, ?::vector, now())
        """,
        UUID.randomUUID(),
        UUID.randomUUID(),
        failed.id(),
        vector);

    assertThat(adapter.deleteFailedSession(failed.id(), campaignId, attemptId))
        .isEqualTo(DeleteFailedSessionResult.BLOCKED);
    assertThat(adapter.findById(failed.id())).isPresent();
  }

  @Test
  @DisplayName("should block deletion when query-citation JSON references the session")
  void deleteFailedSession_queryCitation_isBlocked() {
    UUID attemptId = UUID.randomUUID();
    Session failed = failedSession(attemptId);
    adapter.save(failed);
    String citations =
        "[{\"sessionId\":\"" + failed.id() + "\",\"sequenceNumber\":1,\"snippet\":\"grounded\"}]";
    jdbcTemplate.update(
        """
        INSERT INTO query_log
          (id, campaign_id, asker_id, question, answer, citations, created_at)
        VALUES (?, ?, ?, 'question', 'answer', ?::jsonb, now())
        """,
        UUID.randomUUID(),
        campaignId,
        ownerId,
        citations);

    assertThat(adapter.deleteFailedSession(failed.id(), campaignId, attemptId))
        .isEqualTo(DeleteFailedSessionResult.BLOCKED);
    assertThat(adapter.findById(failed.id())).isPresent();
  }

  @Test
  @DisplayName("should reject stale or repeated failed-session deletion")
  void deleteFailedSession_wrongAttemptAndRepeat_areRejected() {
    UUID attemptId = UUID.randomUUID();
    Session failed = failedSession(attemptId);
    adapter.save(failed);

    assertThat(adapter.deleteFailedSession(failed.id(), campaignId, UUID.randomUUID()))
        .isEqualTo(DeleteFailedSessionResult.ATTEMPT_MISMATCH);
    assertThat(adapter.deleteFailedSession(failed.id(), campaignId, attemptId))
        .isEqualTo(DeleteFailedSessionResult.DELETED);
    assertThat(adapter.deleteFailedSession(failed.id(), campaignId, attemptId))
        .isEqualTo(DeleteFailedSessionResult.NOT_FOUND);
  }

  @Test
  @DisplayName("should reject late failure writes after failed-session deletion")
  void deleteFailedSession_lateFailureWrite_cannotRecreateOrUpdate() {
    UUID attemptId = UUID.randomUUID();
    Session failed = failedSession(attemptId);
    adapter.save(failed);
    assertThat(adapter.deleteFailedSession(failed.id(), campaignId, attemptId))
        .isEqualTo(DeleteFailedSessionResult.DELETED);

    assertThat(adapter.saveFailureAttempt(failed.id(), attemptId, "PIPELINE_TIMEOUT", "RECOVERY"))
        .isZero();
    assertThat(adapter.findById(failed.id())).isEmpty();
  }

  @Test
  @DisplayName("should reject old-attempt writes after a successful retry claim")
  void retryClaim_oldAttemptWritesAreRejected() {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
    UUID oldAttemptId = UUID.randomUUID();
    UUID newAttemptId = UUID.randomUUID();
    Session failed =
        Session.reconstitute(
            UUID.randomUUID(),
            campaignId,
            ownerId,
            SessionStatus.FAILED,
            null,
            "PIPELINE_TIMEOUT",
            null,
            null,
            now,
            now,
            1,
            oldAttemptId,
            "RECOVERY");
    adapter.save(failed);

    assertThat(
            adapter.claimRetryAttempt(
                failed.id(), campaignId, oldAttemptId, 1, "PIPELINE_TIMEOUT", newAttemptId))
        .isEqualTo(1);
    assertThat(adapter.saveDraftAttempt(failed.id(), oldAttemptId, "{\"oldAttempt\":true}"))
        .isZero();
    assertThat(
            adapter.saveFailureAttempt(
                failed.id(), oldAttemptId, "EXTRACTION_FAILED", "EXTRACTION"))
        .isZero();

    Map<String, Object> row =
        jdbcTemplate.queryForMap(
            "SELECT status, attempt_count, attempt_id, diff_payload, failure_reason "
                + "FROM sessions WHERE id = ?",
            failed.id());
    assertThat(row.get("status")).isEqualTo("processing");
    assertThat(row.get("attempt_count")).isEqualTo(2);
    assertThat(row.get("attempt_id")).isEqualTo(newAttemptId);
    assertThat(row.get("diff_payload")).isNull();
    assertThat(row.get("failure_reason")).isNull();
  }

  @Test
  @DisplayName("should reject a manual retry for an output-truncated session")
  void retryClaim_outputTruncatedFailureIsNotRetryable() {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
    UUID attemptId = UUID.randomUUID();
    Session failed =
        Session.reconstitute(
            UUID.randomUUID(),
            campaignId,
            ownerId,
            SessionStatus.FAILED,
            null,
            "LLM_OUTPUT_TRUNCATED",
            null,
            null,
            now,
            now,
            1,
            attemptId,
            "EXTRACTION");
    adapter.save(failed);

    assertThat(
            adapter.claimRetryAttempt(
                failed.id(), campaignId, attemptId, 1, "LLM_OUTPUT_TRUNCATED", UUID.randomUUID()))
        .isZero();
  }

  @Test
  @DisplayName("should map an active-session conflict against concurrent retry to an index race")
  void retryClaim_activeSessionRace_hasExactlyOneWinner() throws Exception {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
    UUID oldAttemptId = UUID.randomUUID();
    UUID retryAttemptId = UUID.randomUUID();
    Session failed =
        Session.reconstitute(
            UUID.randomUUID(),
            campaignId,
            ownerId,
            SessionStatus.FAILED,
            null,
            "PIPELINE_TIMEOUT",
            null,
            null,
            now,
            now,
            1,
            oldAttemptId,
            "RECOVERY");
    adapter.save(failed);

    CountDownLatch ready = new CountDownLatch(2);
    CountDownLatch start = new CountDownLatch(1);
    ExecutorService executor = Executors.newFixedThreadPool(2);
    try {
      Future<Integer> retry =
          executor.submit(
              () -> {
                ready.countDown();
                start.await();
                try {
                  return adapter.claimRetryAttempt(
                      failed.id(), campaignId, oldAttemptId, 1, "PIPELINE_TIMEOUT", retryAttemptId);
                } catch (DataIntegrityViolationException ex) {
                  assertThat(ex).hasMessageContaining("sessions_one_active_per_campaign");
                  return 0;
                }
              });
      Future<Integer> activeInsert =
          executor.submit(
              () -> {
                ready.countDown();
                start.await();
                try {
                  Session active = Session.create(UUID.randomUUID(), campaignId, ownerId, now);
                  active.startProcessing();
                  adapter.save(active);
                  return 1;
                } catch (DataIntegrityViolationException ex) {
                  assertThat(ex).hasMessageContaining("sessions_one_active_per_campaign");
                  return 0;
                }
              });

      ready.await();
      start.countDown();
      int retryResult = retry.get();
      int activeResult = activeInsert.get();

      assertThat(retryResult + activeResult).isGreaterThanOrEqualTo(1);
      assertThat(retryResult + activeResult).isLessThanOrEqualTo(1);
      if (retryResult == 1) {
        assertThat(activeResult).isZero();
        assertThat(adapter.findById(failed.id()).orElseThrow().status())
            .isEqualTo(SessionStatus.PROCESSING);
      } else {
        assertThat(activeResult).isEqualTo(1);
        assertThat(adapter.findById(failed.id()).orElseThrow().status())
            .isEqualTo(SessionStatus.FAILED);
      }
    } finally {
      executor.shutdownNow();
    }
  }

  @Test
  @DisplayName("should serialize concurrent proposal creation against the delete eligibility audit")
  void deleteFailedSession_concurrentProposalCreation_cannotRacePastGuard() throws Exception {
    UUID attemptId = UUID.randomUUID();
    Session failed = failedSession(attemptId);
    adapter.save(failed);

    CountDownLatch ready = new CountDownLatch(2);
    CountDownLatch start = new CountDownLatch(1);
    ExecutorService executor = Executors.newFixedThreadPool(2);
    try {
      Future<DeleteFailedSessionResult> delete =
          executor.submit(
              () -> {
                ready.countDown();
                start.await();
                return adapter.deleteFailedSession(failed.id(), campaignId, attemptId);
              });
      Future<Boolean> proposalInsert =
          executor.submit(
              () -> {
                ready.countDown();
                start.await();
                try {
                  jdbcTemplate.update(
                      """
                      INSERT INTO proposals
                        (id, campaign_id, author_id, status, created_at, session_id)
                      VALUES (?, ?, ?, 'open', now(), ?)
                      """,
                      UUID.randomUUID(),
                      campaignId,
                      ownerId,
                      failed.id());
                  return true;
                } catch (DataIntegrityViolationException ex) {
                  return false;
                }
              });

      ready.await();
      start.countDown();
      DeleteFailedSessionResult deleteResult = delete.get();
      boolean proposalCommitted = proposalInsert.get();

      if (deleteResult == DeleteFailedSessionResult.DELETED) {
        assertThat(proposalCommitted).isFalse();
        assertThat(
                jdbcTemplate.queryForObject(
                    "SELECT count(*) FROM proposals WHERE session_id = ?",
                    Integer.class,
                    failed.id()))
            .isZero();
      } else {
        assertThat(deleteResult).isEqualTo(DeleteFailedSessionResult.BLOCKED);
        assertThat(proposalCommitted).isTrue();
        assertThat(
                jdbcTemplate.queryForObject(
                    "SELECT count(*) FROM proposals WHERE session_id = ?",
                    Integer.class,
                    failed.id()))
            .isEqualTo(1);
      }
    } finally {
      executor.shutdownNow();
    }
  }

  private Session failedSession(UUID attemptId) {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
    return Session.reconstitute(
        UUID.randomUUID(),
        campaignId,
        ownerId,
        SessionStatus.FAILED,
        null,
        "PIPELINE_TIMEOUT",
        null,
        null,
        now,
        now,
        1,
        attemptId,
        "RECOVERY");
  }

  private Session committedSession(int sequenceNumber, Instant now) {
    Session s = Session.create(UUID.randomUUID(), campaignId, ownerId, now);
    s.startProcessing();
    s.toDraft("{}");
    s.commit(sequenceNumber);
    adapter.save(s);
    return s;
  }
}
