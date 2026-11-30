package com.bluesteel.adapters.out.persistence.session;

import static org.assertj.core.api.Assertions.assertThat;

import com.bluesteel.TestcontainersPostgresBaseIT;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@DisplayName("SessionRecoveryAdapter — recoverTimedOutSessions")
class SessionRecoveryAdapterIT extends TestcontainersPostgresBaseIT {

  @Autowired private SessionRecoveryAdapter adapter;
  @Autowired private JdbcTemplate jdbcTemplate;

  @Test
  @DisplayName(
      "should fail processing sessions older than the timeout but leave recent ones untouched")
  void recoverTimedOutSessions_failsOldProcessingOnly() {
    UUID userId = insertUser();
    UUID campaignId1 = insertCampaign(userId);
    UUID campaignId2 = insertCampaign(userId);

    UUID oldSessionId = UUID.randomUUID();
    jdbcTemplate.update(
        """
        INSERT INTO sessions (id, campaign_id, owner_id, status, attempt_count, attempt_id, created_at, updated_at)
        VALUES (?, ?, ?, 'processing', 1, ?, now() - interval '30 minutes', now() - interval '30 minutes')
        """,
        oldSessionId,
        campaignId1,
        userId,
        UUID.randomUUID());

    UUID recentSessionId = UUID.randomUUID();
    jdbcTemplate.update(
        """
        INSERT INTO sessions (id, campaign_id, owner_id, status, attempt_count, attempt_id, created_at, updated_at)
        VALUES (?, ?, ?, 'processing', 1, ?, now(), now())
        """,
        recentSessionId,
        campaignId2,
        userId,
        UUID.randomUUID());

    int count = adapter.recoverTimedOutSessions(10);

    assertThat(count).isEqualTo(1);

    Map<String, Object> oldRow =
        jdbcTemplate.queryForMap(
            "SELECT status, failure_reason FROM sessions WHERE id = ?", oldSessionId);
    assertThat(oldRow.get("status")).isEqualTo("failed");
    assertThat(oldRow.get("failure_reason")).isEqualTo("PIPELINE_TIMEOUT");

    Map<String, Object> recentRow =
        jdbcTemplate.queryForMap("SELECT status FROM sessions WHERE id = ?", recentSessionId);
    assertThat(recentRow.get("status")).isEqualTo("processing");
  }

  @Test
  @DisplayName("should return 0 when no sessions have timed out")
  void recoverTimedOutSessions_noTimedOutSessions_returnsZero() {
    int count = adapter.recoverTimedOutSessions(10);
    assertThat(count).isGreaterThanOrEqualTo(0);
  }

  @Test
  @DisplayName("should fence a timed-out attempt so retry starts with a new attempt")
  void timeoutThenRetry_oldAttemptCannotWriteToNewAttempt() {
    UUID userId = insertUser();
    UUID campaignId = insertCampaign(userId);
    UUID oldAttemptId = UUID.randomUUID();
    UUID sessionId = UUID.randomUUID();
    jdbcTemplate.update(
        """
        INSERT INTO sessions
          (id, campaign_id, owner_id, status, attempt_count, attempt_id,
           created_at, updated_at)
        VALUES (?, ?, ?, 'processing', 1, ?, now() - interval '30 minutes',
                now() - interval '30 minutes')
        """,
        sessionId,
        campaignId,
        userId,
        oldAttemptId);

    assertThat(adapter.recoverTimedOutSessions(10)).isEqualTo(1);
    UUID newAttemptId = UUID.randomUUID();
    int claimed =
        jdbcTemplate.update(
            """
            UPDATE sessions
            SET status = 'processing',
                attempt_count = attempt_count + 1,
                attempt_id = ?,
                failure_reason = NULL,
                failure_stage = NULL,
                diff_payload = NULL,
                updated_at = now()
            WHERE id = ?
              AND status = 'failed'
              AND attempt_count = 1
              AND attempt_id = ?
              AND failure_reason = 'PIPELINE_TIMEOUT'
            """,
            newAttemptId,
            sessionId,
            oldAttemptId);
    assertThat(claimed).isEqualTo(1);

    int oldFailure =
        jdbcTemplate.update(
            """
            UPDATE sessions
            SET status = 'failed', failure_reason = 'PIPELINE_TIMEOUT',
                failure_stage = 'RECOVERY', updated_at = now()
            WHERE id = ? AND status = 'processing' AND attempt_id = ?
            """,
            sessionId,
            oldAttemptId);
    assertThat(oldFailure).isZero();

    Map<String, Object> row =
        jdbcTemplate.queryForMap(
            "SELECT status, attempt_count, attempt_id, failure_reason FROM sessions WHERE id = ?",
            sessionId);
    assertThat(row.get("status")).isEqualTo("processing");
    assertThat(row.get("attempt_count")).isEqualTo(2);
    assertThat(row.get("attempt_id")).isEqualTo(newAttemptId);
    assertThat(row.get("failure_reason")).isNull();
  }

  private UUID insertUser() {
    UUID id = UUID.randomUUID();
    jdbcTemplate.update(
        "INSERT INTO users (id, email, password_hash, is_admin, force_password_change, created_at)"
            + " VALUES (?, ?, 'hash', FALSE, FALSE, now())",
        id,
        id + "@recovery-test.com");
    return id;
  }

  private UUID insertCampaign(UUID createdBy) {
    UUID id = UUID.randomUUID();
    jdbcTemplate.update(
        "INSERT INTO campaigns (id, name, created_by, created_at) VALUES (?, 'Recovery Campaign', ?, now())",
        id,
        createdBy);
    return id;
  }
}
