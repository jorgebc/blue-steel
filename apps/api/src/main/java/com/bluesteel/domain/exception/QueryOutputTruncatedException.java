package com.bluesteel.domain.exception;

/** A query answer was truncated by the provider's output-token limit. */
public class QueryOutputTruncatedException extends RuntimeException {

  public QueryOutputTruncatedException() {
    super("The answer could not be completed within the response limit");
  }
}
