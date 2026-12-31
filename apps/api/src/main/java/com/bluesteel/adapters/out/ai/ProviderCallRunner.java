package com.bluesteel.adapters.out.ai;

import com.bluesteel.application.port.out.query.QueryDeadlinePort;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Value;

/** Starts bounded provider operations using the configured per-use-case deadlines. */
public class ProviderCallRunner implements QueryDeadlinePort {

  private final int extractionReadTimeoutSeconds;
  private final int extractionTimeoutSeconds;
  private final int ingestionReadTimeoutSeconds;
  private final int ingestionTimeoutSeconds;

  public ProviderCallRunner(
      @Value("${blue-steel.llm.extraction-read-timeout-seconds:60}")
          int extractionReadTimeoutSeconds,
      @Value("${blue-steel.llm.extraction-timeout-seconds:130}") int extractionTimeoutSeconds,
      @Value("${blue-steel.llm.ingestion-read-timeout-seconds:30}") int ingestionReadTimeoutSeconds,
      @Value("${blue-steel.llm.ingestion-timeout-seconds:65}") int ingestionTimeoutSeconds) {
    this.extractionReadTimeoutSeconds = extractionReadTimeoutSeconds;
    this.extractionTimeoutSeconds = extractionTimeoutSeconds;
    this.ingestionReadTimeoutSeconds = ingestionReadTimeoutSeconds;
    this.ingestionTimeoutSeconds = ingestionTimeoutSeconds;
  }

  public <T> T extraction(Supplier<T> operation) {
    return new ProviderCallContext.Operation(extractionReadTimeoutSeconds, extractionTimeoutSeconds)
        .call(operation);
  }

  public <T> T ingestion(Supplier<T> operation) {
    return new ProviderCallContext.Operation(ingestionReadTimeoutSeconds, ingestionTimeoutSeconds)
        .call(operation);
  }

  public <T> T ingestionIfUnbounded(Supplier<T> operation) {
    return ProviderCallContext.current() == null ? ingestion(operation) : operation.get();
  }

  @Override
  public ProviderCallContext.Operation open(int deadlineSeconds) {
    return new ProviderCallContext.Operation(deadlineSeconds, deadlineSeconds);
  }
}
