package com.bluesteel.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.core.env.Environment;

@DisplayName("Production profile properties")
class ProductionProfilePropertiesTest {

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner().withInitializer(new ConfigDataApplicationContextInitializer());

  @Test
  @DisplayName("should load NAS port, Hikari settings, and real provider profiles for prod")
  void prod_usesNasSettingsAndRealProviders() {
    contextRunner
        .withPropertyValues("spring.profiles.active=prod")
        .run(
            context -> {
              Environment environment = context.getEnvironment();

              assertThat(environment.getProperty("server.port")).isEqualTo("8080");
              assertThat(environment.getProperty("spring.datasource.hikari.maximum-pool-size"))
                  .isEqualTo("10");
              assertThat(environment.getProperty("spring.datasource.hikari.minimum-idle"))
                  .isEqualTo("2");
              assertThat(environment.getProperty("spring.datasource.hikari.connection-timeout"))
                  .isEqualTo("10000");
              assertThat(environment.containsProperty("spring.datasource.hikari.idle-timeout"))
                  .isFalse();
              assertThat(environment.containsProperty("spring.datasource.hikari.max-lifetime"))
                  .isFalse();
              assertThat(environment.containsProperty("spring.datasource.hikari.keepalive-time"))
                  .isFalse();
              assertThat(environment.getActiveProfiles())
                  .contains("prod", "llm-real", "email-real");
            });
  }

  @Test
  @DisplayName("should let render-dev override prod port and Hikari settings")
  void prodWithRenderDev_usesRenderSettings() {
    contextRunner
        .withPropertyValues("spring.profiles.active=prod,render-dev", "PORT=10000")
        .run(
            context -> {
              Environment environment = context.getEnvironment();

              assertThat(environment.getProperty("server.port")).isEqualTo("10000");
              assertThat(environment.getProperty("spring.datasource.hikari.maximum-pool-size"))
                  .isEqualTo("3");
              assertThat(environment.getProperty("spring.datasource.hikari.minimum-idle"))
                  .isEqualTo("1");
              assertThat(environment.getProperty("spring.datasource.hikari.connection-timeout"))
                  .isEqualTo("10000");
              assertThat(environment.getProperty("spring.datasource.hikari.idle-timeout"))
                  .isEqualTo("30000");
              assertThat(environment.getProperty("spring.datasource.hikari.max-lifetime"))
                  .isEqualTo("300000");
              assertThat(environment.getProperty("spring.datasource.hikari.keepalive-time"))
                  .isEqualTo("120000");
              assertThat(environment.getActiveProfiles())
                  .contains("prod", "render-dev", "llm-real", "email-real");
            });
  }

  @Test
  @DisplayName("should derive Gemini embedding dimensions from EMBEDDING_DIMENSION in llm-real")
  void llmReal_usesEmbeddingDimensionEnvVar() {
    contextRunner
        .withPropertyValues("spring.profiles.active=llm-real", "EMBEDDING_DIMENSION=1024")
        .run(
            context -> {
              Environment environment = context.getEnvironment();
              assertThat(
                      environment.getProperty(
                          "spring.ai.google.genai.embedding.text.options.dimensions"))
                  .isEqualTo("1024");
              assertThat(environment.getProperty("spring.liquibase.parameters.embeddingDimension"))
                  .isEqualTo("1024");
            });
  }

  @Test
  @DisplayName("should derive Gemini embedding dimensions from EMBEDDING_DIMENSION in prod")
  void prod_usesEmbeddingDimensionEnvVar() {
    contextRunner
        .withPropertyValues("spring.profiles.active=prod", "EMBEDDING_DIMENSION=1024")
        .run(
            context -> {
              Environment environment = context.getEnvironment();
              assertThat(
                      environment.getProperty(
                          "spring.ai.google.genai.embedding.text.options.dimensions"))
                  .isEqualTo("1024");
              assertThat(environment.getProperty("spring.liquibase.parameters.embeddingDimension"))
                  .isEqualTo("1024");
            });
  }
}
