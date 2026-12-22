package com.bluesteel.adapters.in.web.auth;

import com.bluesteel.domain.exception.AuthRateLimitExceededException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Bounded sliding-window limiters for login and refresh requests. */
@Component
public class AuthRateLimiter {

  private static final Logger log = LoggerFactory.getLogger(AuthRateLimiter.class);

  private final int accountMaxRequests;
  private final Duration accountWindow;
  private final int accountMaxTrackedKeys;
  private final int globalLoginMaxRequests;
  private final Duration globalLoginWindow;
  private final int globalRefreshMaxRequests;
  private final Duration globalRefreshWindow;
  private final boolean ipEnabled;
  private final int ipMaxRequests;
  private final Duration ipWindow;
  private final int ipMaxTrackedKeys;
  private final Clock clock;

  private final Map<String, Deque<Instant>> accountFailures = new LinkedHashMap<>();
  private final Deque<Instant> globalLoginHits = new ArrayDeque<>();
  private final Deque<Instant> globalRefreshHits = new ArrayDeque<>();
  private final Map<String, Deque<Instant>> ipHits = new LinkedHashMap<>();

  @Autowired
  public AuthRateLimiter(
      @Value("${auth.rate-limit.account.max-requests:10}") int accountMaxRequests,
      @Value("${auth.rate-limit.account.window-seconds:900}") long accountWindowSeconds,
      @Value("${auth.rate-limit.account.max-tracked-keys:10000}") int accountMaxTrackedKeys,
      @Value("${auth.rate-limit.global-login.max-requests:120}") int globalLoginMaxRequests,
      @Value("${auth.rate-limit.global-login.window-seconds:60}") long globalLoginWindowSeconds,
      @Value("${auth.rate-limit.global-refresh.max-requests:600}") int globalRefreshMaxRequests,
      @Value("${auth.rate-limit.global-refresh.window-seconds:60}") long globalRefreshWindowSeconds,
      @Value("${auth.rate-limit.ip.enabled:false}") boolean ipEnabled,
      @Value("${auth.rate-limit.ip.max-requests:10}") int ipMaxRequests,
      @Value("${auth.rate-limit.ip.window-seconds:60}") long ipWindowSeconds,
      @Value("${auth.rate-limit.ip.max-tracked-keys:1000}") int ipMaxTrackedKeys) {
    this(
        accountMaxRequests,
        accountWindowSeconds,
        accountMaxTrackedKeys,
        globalLoginMaxRequests,
        globalLoginWindowSeconds,
        globalRefreshMaxRequests,
        globalRefreshWindowSeconds,
        ipEnabled,
        ipMaxRequests,
        ipWindowSeconds,
        ipMaxTrackedKeys,
        Clock.systemUTC());
  }

  AuthRateLimiter(
      int accountMaxRequests,
      long accountWindowSeconds,
      int accountMaxTrackedKeys,
      int globalLoginMaxRequests,
      long globalLoginWindowSeconds,
      int globalRefreshMaxRequests,
      long globalRefreshWindowSeconds,
      boolean ipEnabled,
      int ipMaxRequests,
      long ipWindowSeconds,
      int ipMaxTrackedKeys,
      Clock clock) {
    this.accountMaxRequests = accountMaxRequests;
    this.accountWindow = Duration.ofSeconds(accountWindowSeconds);
    this.accountMaxTrackedKeys = accountMaxTrackedKeys;
    this.globalLoginMaxRequests = globalLoginMaxRequests;
    this.globalLoginWindow = Duration.ofSeconds(globalLoginWindowSeconds);
    this.globalRefreshMaxRequests = globalRefreshMaxRequests;
    this.globalRefreshWindow = Duration.ofSeconds(globalRefreshWindowSeconds);
    this.ipEnabled = ipEnabled;
    this.ipMaxRequests = ipMaxRequests;
    this.ipWindow = Duration.ofSeconds(ipWindowSeconds);
    this.ipMaxTrackedKeys = ipMaxTrackedKeys;
    this.clock = clock;

    long accountWindowMinutes = Math.max(1, (accountWindow.toSeconds() + 59) / 60);
    long minimumAccountKeys = (long) globalLoginMaxRequests * accountWindowMinutes;
    if (accountMaxTrackedKeys <= minimumAccountKeys) {
      throw new IllegalArgumentException(
          "auth.rate-limit.account.max-tracked-keys must exceed global login ceiling times account window minutes");
    }
  }

  /** Compatibility constructor for existing IP-limiter unit tests. */
  AuthRateLimiter(int maxRequests, long windowSeconds, int maxTrackedKeys, Clock clock) {
    this(
        maxRequests,
        windowSeconds,
        10000,
        120,
        windowSeconds,
        600,
        windowSeconds,
        true,
        maxRequests,
        windowSeconds,
        maxTrackedKeys,
        clock);
  }

  /** Checks login account, global, and optional IP limits. */
  public void checkLogin(String submittedEmail, String clientIp) {
    Instant now = clock.instant();
    String accountKey = normalizeEmail(submittedEmail);

    checkAccount(accountKey, now);
    checkGlobal(globalLoginHits, globalLoginMaxRequests, globalLoginWindow, now);
    if (ipEnabled) {
      checkIp(clientIp, now);
    }
  }

  /** Records one failed login attempt for the normalized submitted email. */
  public void recordLoginFailure(String submittedEmail) {
    String accountKey = normalizeEmail(submittedEmail);
    Instant now = clock.instant();
    synchronized (accountFailures) {
      Deque<Instant> timestamps = accountFailures.remove(accountKey);
      if (timestamps == null) {
        timestamps = new ArrayDeque<>();
      }
      prune(timestamps, now.minus(accountWindow));
      timestamps.addLast(now);
      evictOldestIfNeeded(accountFailures, accountMaxTrackedKeys, accountKey);
      accountFailures.put(accountKey, timestamps);
    }
  }

  /** Resets failed-login state after a successful login. */
  public void resetLoginFailures(String submittedEmail) {
    synchronized (accountFailures) {
      accountFailures.remove(normalizeEmail(submittedEmail));
    }
  }

  /** Checks the global refresh ceiling and optional IP limiter. */
  public void checkRefresh(String clientIp) {
    Instant now = clock.instant();
    checkGlobal(globalRefreshHits, globalRefreshMaxRequests, globalRefreshWindow, now);
    if (ipEnabled) {
      checkIp(clientIp, now);
    }
  }

  /** Compatibility IP-only check used by legacy tests. */
  public void check(String clientIp) {
    checkIp(clientIp, clock.instant());
  }

  private void checkAccount(String accountKey, Instant now) {
    Deque<Instant> timestamps;
    synchronized (accountFailures) {
      timestamps = accountFailures.get(accountKey);
      if (timestamps == null) {
        return;
      }
      prune(timestamps, now.minus(accountWindow));
      if (timestamps.size() >= accountMaxRequests) {
        log.warn(
            "Auth account rate limit tripped maxRequests={} windowSeconds={} ",
            accountMaxRequests,
            accountWindow.toSeconds());
        throw new AuthRateLimitExceededException(accountWindow.toSeconds());
      }
    }
  }

  private void checkGlobal(Deque<Instant> hits, int maxRequests, Duration window, Instant now) {
    synchronized (hits) {
      prune(hits, now.minus(window));
      if (hits.size() >= maxRequests) {
        log.warn(
            "Auth global rate limit tripped maxRequests={} windowSeconds={}",
            maxRequests,
            window.toSeconds());
        throw new AuthRateLimitExceededException(window.toSeconds());
      }
      hits.addLast(now);
    }
  }

  private void checkIp(String clientIp, Instant now) {
    synchronized (ipHits) {
      Deque<Instant> timestamps = ipHits.remove(clientIp);
      if (timestamps == null) {
        timestamps = new ArrayDeque<>();
      }
      prune(timestamps, now.minus(ipWindow));
      if (timestamps.size() >= ipMaxRequests) {
        log.warn(
            "Auth IP rate limit tripped clientIp={} maxRequests={} windowSeconds={}",
            clientIp,
            ipMaxRequests,
            ipWindow.toSeconds());
        evictOldestIfNeeded(ipHits, ipMaxTrackedKeys, clientIp);
        ipHits.put(clientIp, timestamps);
        throw new AuthRateLimitExceededException(ipWindow.toSeconds());
      }
      evictOldestIfNeeded(ipHits, ipMaxTrackedKeys, clientIp);
      timestamps.addLast(now);
      ipHits.put(clientIp, timestamps);
    }
  }

  private static void evictOldestIfNeeded(
      Map<String, Deque<Instant>> map, int maxTrackedKeys, String newKey) {
    if (!map.containsKey(newKey) && map.size() >= maxTrackedKeys) {
      Iterator<String> iterator = map.keySet().iterator();
      if (iterator.hasNext()) {
        iterator.next();
        iterator.remove();
      }
    }
  }

  private static void prune(Deque<Instant> timestamps, Instant cutoff) {
    while (!timestamps.isEmpty() && timestamps.peekFirst().isBefore(cutoff)) {
      timestamps.pollFirst();
    }
  }

  private static String normalizeEmail(String email) {
    return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
  }

  int trackedKeyCount() {
    synchronized (accountFailures) {
      if (!accountFailures.isEmpty()) {
        return accountFailures.size();
      }
    }
    synchronized (ipHits) {
      return ipHits.size();
    }
  }
}
