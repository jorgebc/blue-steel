package com.bluesteel.adapters.out.health;

import com.bluesteel.application.model.health.ComponentStatus;
import com.bluesteel.application.model.health.SystemHealth;
import com.bluesteel.application.port.out.health.HealthPort;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Aggregates infrastructure health checks and exposes them via {@link HealthPort}. Add a new
 * private check method and include it in {@link #check()} when a new component is introduced.
 * JdbcTemplate is optional so the adapter registers safely when the datasource is absent (e.g.
 * web-layer tests), in which case DB is reported as {@link ComponentStatus#DOWN}.
 */
@Component
public class SystemHealthAdapter implements HealthPort {

  private static final Logger log = LoggerFactory.getLogger(SystemHealthAdapter.class);

  private final JdbcTemplate jdbcTemplate;
  private final Duration cacheDuration;
  private final int queryTimeoutSeconds;
  private final Clock clock;
  private volatile SystemHealth lastHealth;
  private volatile Instant lastCheckedAt;
  private final AtomicBoolean refreshing = new AtomicBoolean();

  @Autowired
  public SystemHealthAdapter(
      @Autowired(required = false) JdbcTemplate jdbcTemplate,
      @Value("${health.db-cache-seconds:5}") long cacheSeconds,
      @Value("${health.db-check-timeout-seconds:2}") int queryTimeoutSeconds) {
    this(jdbcTemplate, cacheSeconds, queryTimeoutSeconds, Clock.systemUTC());
  }

  SystemHealthAdapter(
      JdbcTemplate jdbcTemplate, long cacheSeconds, int queryTimeoutSeconds, Clock clock) {
    this.jdbcTemplate = jdbcTemplate;
    this.cacheDuration = Duration.ofSeconds(cacheSeconds);
    this.queryTimeoutSeconds = queryTimeoutSeconds;
    this.clock = clock;
  }

  @Override
  public SystemHealth check() {
    Instant now = clock.instant();
    if (lastHealth == null
        || lastCheckedAt == null
        || now.minus(cacheDuration).isAfter(lastCheckedAt)) {
      if (refreshing.compareAndSet(false, true)) {
        try {
          SystemHealth refreshed = SystemHealth.of(checkDb());
          lastHealth = refreshed;
          lastCheckedAt = clock.instant();
          return refreshed;
        } finally {
          refreshing.set(false);
        }
      }
    }
    if (lastHealth == null) {
      if (refreshing.compareAndSet(false, true)) {
        try {
          SystemHealth refreshed = SystemHealth.of(checkDb());
          lastHealth = refreshed;
          lastCheckedAt = clock.instant();
          return refreshed;
        } finally {
          refreshing.set(false);
        }
      }
    }
    return lastHealth;
  }

  private ComponentStatus checkDb() {
    if (jdbcTemplate == null) {
      log.warn("[Adapter] JdbcTemplate not available - datasource was not initialised");
      return ComponentStatus.DOWN;
    }
    try {
      Boolean connected =
          jdbcTemplate.execute(
              (java.sql.Statement statement) -> {
                statement.setQueryTimeout(queryTimeoutSeconds);
                try (java.sql.ResultSet resultSet = statement.executeQuery("SELECT 1")) {
                  return resultSet.next();
                }
              });
      return Boolean.TRUE.equals(connected) ? ComponentStatus.UP : ComponentStatus.DOWN;
    } catch (Exception e) {
      log.error("[Adapter] Database connectivity check failed", e);
      return ComponentStatus.DOWN;
    }
  }
}
