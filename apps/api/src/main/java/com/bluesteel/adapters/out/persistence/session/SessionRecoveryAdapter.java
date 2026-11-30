package com.bluesteel.adapters.out.persistence.session;

import com.bluesteel.application.port.out.session.SessionRecoveryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** JdbcTemplate-backed implementation of {@link SessionRecoveryPort}. */
@Component
public class SessionRecoveryAdapter implements SessionRecoveryPort {

  private static final Logger log = LoggerFactory.getLogger(SessionRecoveryAdapter.class);

  private final JdbcTemplate jdbcTemplate;

  public SessionRecoveryAdapter(@Lazy JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  @Override
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public int recoverStuckSessions() {
    try {
      return jdbcTemplate.update(
          """
          WITH candidates AS (
            SELECT id, attempt_id
            FROM sessions
            WHERE status = 'processing'
              AND attempt_id IS NOT NULL
              AND updated_at < now() - interval '10 minutes'
          )
          UPDATE sessions s
          SET status = 'failed',
              failure_reason = 'PIPELINE_INTERRUPTED',
              failure_stage = 'RECOVERY',
              updated_at = now()
          FROM candidates c
          WHERE s.id = c.id
            AND s.status = 'processing'
            AND s.attempt_id = c.attempt_id
          """);
    } catch (BadSqlGrammarException e) {
      log.debug("Sessions table not yet present — skipping stuck-session recovery");
      return -1;
    }
  }

  @Override
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public int recoverTimedOutSessions(int timeoutMinutes) {
    try {
      return jdbcTemplate.update(
          """
          WITH candidates AS (
            SELECT id, attempt_id
            FROM sessions
            WHERE status = 'processing'
              AND attempt_id IS NOT NULL
              AND updated_at < now() - make_interval(mins => ?)
          )
          UPDATE sessions s
          SET status = 'failed',
              failure_reason = 'PIPELINE_TIMEOUT',
              failure_stage = 'RECOVERY',
              updated_at = now()
          FROM candidates c
          WHERE s.id = c.id
            AND s.status = 'processing'
            AND s.attempt_id = c.attempt_id
          """,
          timeoutMinutes);
    } catch (BadSqlGrammarException e) {
      log.debug("Sessions table not yet present — skipping timed-out-session recovery");
      return -1;
    }
  }
}
