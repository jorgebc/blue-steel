package com.bluesteel.application.model.session;

/** Result of a guarded failed-session deletion attempt. */
public enum DeleteFailedSessionResult {
  DELETED,
  NOT_FOUND,
  INVALID_STATUS,
  ATTEMPT_MISMATCH,
  BLOCKED
}
