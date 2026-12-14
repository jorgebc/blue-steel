package com.bluesteel.domain.exception;

/** A delete request does not satisfy the session lifecycle precondition. */
public class SessionDeletePreconditionException extends DomainException {

  private final String code;

  public SessionDeletePreconditionException(String code, String message) {
    super(message);
    this.code = code;
  }

  public String code() {
    return code;
  }
}
