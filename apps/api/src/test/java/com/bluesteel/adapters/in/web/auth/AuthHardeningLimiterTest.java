package com.bluesteel.adapters.in.web.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.bluesteel.domain.exception.AuthRateLimitExceededException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("AuthHardeningLimiter")
class AuthHardeningLimiterTest {

  private final MutableClock clock = new MutableClock(Instant.parse("2026-06-09T12:00:00Z"));

  @Test
  @DisplayName("should count failed login attempts per normalized email")
  void accountFailureLimiterUsesNormalizedEmail() {
    AuthRateLimiter limiter =
        new AuthRateLimiter(2, 900, 10000, 120, 60, 600, 60, false, 10, 60, 100, clock);

    limiter.checkLogin("  User@Example.com ", "10.0.0.1");
    limiter.recordLoginFailure("user@example.com");
    limiter.checkLogin("USER@EXAMPLE.COM", "10.0.0.1");
    limiter.recordLoginFailure("USER@example.com");

    assertThatThrownBy(() -> limiter.checkLogin(" user@example.COM ", "10.0.0.1"))
        .isInstanceOf(AuthRateLimitExceededException.class);
  }

  @Test
  @DisplayName("should reserve account attempts before credential verification")
  void concurrentAttemptsAreReservedAtomically() {
    AuthRateLimiter limiter =
        new AuthRateLimiter(2, 900, 10000, 120, 60, 600, 60, false, 10, 60, 100, clock);

    limiter.checkLogin("user@example.com", "10.0.0.1");
    limiter.checkLogin("USER@example.com", "10.0.0.1");

    assertThatThrownBy(() -> limiter.checkLogin(" user@example.com ", "10.0.0.1"))
        .isInstanceOf(AuthRateLimitExceededException.class);
  }

  @Test
  @DisplayName("should not create an account key when the global login limit rejects a request")
  void globalRejectionDoesNotCreateAccountKey() {
    AuthRateLimiter limiter =
        new AuthRateLimiter(10, 900, 16, 1, 60, 600, 60, false, 10, 60, 100, clock);

    limiter.checkLogin("first@example.com", "10.0.0.1");

    assertThatThrownBy(() -> limiter.checkLogin("second@example.com", "10.0.0.1"))
        .isInstanceOf(AuthRateLimitExceededException.class);
    assertThat(limiter.accountTrackedKeyCount()).isEqualTo(1);
  }

  @Test
  @DisplayName("should reset failed account attempts after successful login")
  void successResetsAccountFailureCounter() {
    AuthRateLimiter limiter =
        new AuthRateLimiter(2, 900, 10000, 120, 60, 600, 60, false, 10, 60, 100, clock);

    limiter.checkLogin("user@example.com", "10.0.0.1");
    limiter.recordLoginFailure("user@example.com");
    limiter.checkLogin("user@example.com", "10.0.0.1");
    limiter.resetLoginFailures("user@example.com");

    assertThatCode(() -> limiter.checkLogin("user@example.com", "10.0.0.1"))
        .doesNotThrowAnyException();
  }

  @Test
  @DisplayName("should keep account key capacity above the global login capacity in one window")
  void accountKeyCapacityInvariant() {
    assertThatCode(
            () -> new AuthRateLimiter(10, 900, 1801, 120, 60, 600, 60, false, 10, 60, 100, clock))
        .doesNotThrowAnyException();

    assertThatThrownBy(
            () -> new AuthRateLimiter(10, 900, 1800, 120, 60, 600, 60, false, 10, 60, 100, clock))
        .isInstanceOf(IllegalArgumentException.class);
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
