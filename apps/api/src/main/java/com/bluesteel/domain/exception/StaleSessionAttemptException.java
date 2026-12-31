package com.bluesteel.domain.exception;

/** Signals that a session ingestion attempt no longer owns the processing session. */
public class StaleSessionAttemptException extends RuntimeException {

  public StaleSessionAttemptException() {
    super("Session attempt is no longer active");
  }
}
