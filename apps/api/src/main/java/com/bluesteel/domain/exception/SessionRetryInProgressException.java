package com.bluesteel.domain.exception;

/** A retry attempt for this session is already in progress. */
public class SessionRetryInProgressException extends DomainException {

  public SessionRetryInProgressException() {
    super("A retry attempt is already in progress");
  }
}
