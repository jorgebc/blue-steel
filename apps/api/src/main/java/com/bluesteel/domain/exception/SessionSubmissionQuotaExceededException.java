package com.bluesteel.domain.exception;

/** Thrown when a user has consumed the daily quota for new session submissions. */
public class SessionSubmissionQuotaExceededException extends RuntimeException {

  private final int dailyLimit;
  private final long retryAfterSeconds;

  public SessionSubmissionQuotaExceededException(int dailyLimit, long retryAfterSeconds) {
    super("The daily limit of " + dailyLimit + " new sessions has been reached");
    this.dailyLimit = dailyLimit;
    this.retryAfterSeconds = retryAfterSeconds;
  }

  public int dailyLimit() {
    return dailyLimit;
  }

  public long retryAfterSeconds() {
    return retryAfterSeconds;
  }
}
