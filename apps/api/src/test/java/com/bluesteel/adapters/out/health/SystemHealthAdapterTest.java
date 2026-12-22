package com.bluesteel.adapters.out.health;

import static org.assertj.core.api.Assertions.assertThat;

import com.bluesteel.application.model.health.ComponentStatus;
import com.bluesteel.application.model.health.SystemHealth;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.StatementCallback;

@DisplayName("SystemHealthAdapter")
class SystemHealthAdapterTest {

  private final MutableClock clock = new MutableClock(Instant.parse("2026-06-09T12:00:00Z"));

  @Test
  @DisplayName("should cache database health for the configured interval")
  void cachedHealthAvoidsRepeatedDbCheck() {
    AtomicInteger calls = new AtomicInteger();
    JdbcTemplate jdbcTemplate =
        new JdbcTemplate() {
          @Override
          public <T> T execute(StatementCallback<T> action) {
            calls.incrementAndGet();
            return (T) Boolean.TRUE;
          }
        };
    SystemHealthAdapter adapter = new SystemHealthAdapter(jdbcTemplate, 5, 2, clock);

    SystemHealth first = adapter.check();
    SystemHealth second = adapter.check();

    assertThat(first.db()).isEqualTo(ComponentStatus.UP);
    assertThat(second.db()).isEqualTo(ComponentStatus.UP);
    assertThat(calls.get()).isEqualTo(1);

    clock.advance(Duration.ofSeconds(6));
    adapter.check();
    assertThat(calls.get()).isEqualTo(2);
  }

  private static final class MutableClock extends Clock {
    private Instant now;

    MutableClock(Instant now) {
      this.now = now;
    }

    void advance(Duration amount) {
      now = now.plus(amount);
    }

    @Override
    public Instant instant() {
      return now;
    }

    @Override
    public ZoneOffset getZone() {
      return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(java.time.ZoneId zone) {
      return this;
    }
  }
}
