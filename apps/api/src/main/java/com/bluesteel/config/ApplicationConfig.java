package com.bluesteel.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.util.Arrays;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Cross-cutting infrastructure beans: async executor and shared UTC clock. */
@Configuration
@EnableAsync
@EnableScheduling
public class ApplicationConfig {

  // @Primary keeps unqualified @Async resolving here now that a second TaskExecutor bean
  // (queryTaskExecutor) exists — without it Spring falls back to an unbounded executor.
  @Bean
  @Primary
  public TaskExecutor applicationTaskExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    // Keep background work bounded so embedding tasks (D-063) cannot grow heap without limit.
    executor.setCorePoolSize(1);
    executor.setMaxPoolSize(3);
    executor.setQueueCapacity(50);
    executor.setThreadNamePrefix("blue-steel-async-");
    // Let in-flight embedding work drain on deploy/restart instead of being dropped.
    executor.setWaitForTasksToCompleteOnShutdown(true);
    executor.setAwaitTerminationSeconds(30);
    executor.initialize();
    return executor;
  }

  @Bean
  public TaskExecutor queryTaskExecutor(
      @Value("${query.executor.pool-size:2}") int poolSize,
      @Value("${query.executor.queue-capacity:20}") int queueCapacity) {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    // Dedicated pool for the synchronous Query Mode LLM call (D-052): keeps it off the JVM-wide
    // commonPool and isolated from the embedding executor. Pool + queue bound worst-case
    // cost-cap overshoot (D-096); saturation rejects rather than growing heap.
    executor.setCorePoolSize(poolSize);
    executor.setMaxPoolSize(poolSize);
    executor.setQueueCapacity(queueCapacity);
    executor.setThreadNamePrefix("blue-steel-query-");
    executor.initialize();
    return executor;
  }

  /** Fails production startup if any {@code Mock*Adapter} bean is registered. */
  @Bean
  @Profile("prod")
  public SmartInitializingSingleton productionMockAdapterGuard(
      ConfigurableListableBeanFactory beanFactory) {
    return () -> {
      String[] mockAdapters =
          Arrays.stream(beanFactory.getBeanDefinitionNames())
              .map(beanFactory::getType)
              .filter(
                  beanType ->
                      beanType != null
                          && beanType.getSimpleName().startsWith("Mock")
                          && beanType.getSimpleName().endsWith("Adapter"))
              .map(Class::getSimpleName)
              .distinct()
              .sorted()
              .toArray(String[]::new);
      if (mockAdapters.length > 0) {
        throw new IllegalStateException(
            "Unsafe production profile: mock adapters are active: "
                + String.join(", ", mockAdapters)
                + ". Activate llm-real and email-real.");
      }
    };
  }

  /** Fails production startup if the configured embedding dimension is not 1536 (D-093). */
  @Bean
  @Profile("prod")
  public SmartInitializingSingleton productionEmbeddingDimensionGuard(
      @Value("${spring.liquibase.parameters.embeddingDimension}") int embeddingDimension) {
    return () -> {
      if (embeddingDimension != 1536) {
        throw new IllegalStateException(
            "Unsafe production profile: EMBEDDING_DIMENSION must be 1536 but was "
                + embeddingDimension
                + ".");
      }
    };
  }

  @Bean
  public Clock clock() {
    return Clock.systemUTC();
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public ObjectMapper objectMapper() {
    return new ObjectMapper();
  }
}
