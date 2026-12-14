package com.bluesteel.domain.exception;

/** A retry request cannot proceed because a session retry precondition was not met. */
public class SessionRetryPreconditionException extends DomainException {

  private final String code;

  public SessionRetryPreconditionException(String code, String message) {
    super(message);
    this.code = code;
  }

  public String code() {
    return code;
  }
}
