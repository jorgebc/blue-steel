package com.bluesteel.domain.exception;

/**
 * Thrown when the configured daily LLM cost cap has been reached, blocking provider calls (D-096).
 * Mapped to {@code 503 QUERY_COST_CAP}.
 */
public class CostCapExceededException extends RuntimeException {
  public CostCapExceededException() {
    super("The daily AI usage limit has been reached. Please try again tomorrow.");
  }
}
