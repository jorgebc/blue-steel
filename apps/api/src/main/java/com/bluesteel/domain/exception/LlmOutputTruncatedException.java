package com.bluesteel.domain.exception;

/** The provider stopped generation because its configured output-token limit was reached. */
public class LlmOutputTruncatedException extends RuntimeException {

  public LlmOutputTruncatedException() {
    super("LLM output reached the configured token limit");
  }
}
