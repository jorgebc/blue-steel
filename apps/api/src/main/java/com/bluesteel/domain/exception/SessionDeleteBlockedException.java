package com.bluesteel.domain.exception;

/** A failed-session deletion cannot proceed safely. */
public class SessionDeleteBlockedException extends DomainException {

  public SessionDeleteBlockedException() {
    super("The session cannot be deleted because protected references exist");
  }
}
