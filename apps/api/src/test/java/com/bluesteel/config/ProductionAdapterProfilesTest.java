package com.bluesteel.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.bluesteel.adapters.out.ai.AiConfig;
import com.bluesteel.adapters.out.ai.MockConflictDetectionAdapter;
import com.bluesteel.adapters.out.ai.MockEmbeddingAdapter;
import com.bluesteel.adapters.out.ai.MockEntityResolutionAdapter;
import com.bluesteel.adapters.out.ai.MockNarrativeExtractionAdapter;
import com.bluesteel.adapters.out.ai.MockQueryAnsweringAdapter;
import com.bluesteel.adapters.out.ai.QueryPromptAssembler;
import com.bluesteel.adapters.out.ai.QueryResponseParser;
import com.bluesteel.adapters.out.ai.SpringAiConflictDetectionAdapter;
import com.bluesteel.adapters.out.ai.SpringAiEmbeddingAdapter;
import com.bluesteel.adapters.out.ai.SpringAiEntityResolutionAdapter;
import com.bluesteel.adapters.out.ai.SpringAiNarrativeExtractionAdapter;
import com.bluesteel.adapters.out.ai.SpringAiQueryAnsweringAdapter;
import com.bluesteel.adapters.out.email.BrevoEmailAdapter;
import com.bluesteel.adapters.out.email.MockEmailAdapter;
import com.bluesteel.application.port.out.cost.LlmCostAccountingPort;
import com.bluesteel.application.port.out.session.SessionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.model.google.genai.autoconfigure.chat.GoogleGenAiConnectionProperties;
import org.springframework.ai.model.google.genai.autoconfigure.embedding.GoogleGenAiEmbeddingConnectionProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.web.client.RestClient;

@DisplayName("Production adapter profiles")
class ProductionAdapterProfilesTest {

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withInitializer(new ConfigDataApplicationContextInitializer())
          .withUserConfiguration(AdapterConfiguration.class)
          .withPropertyValues(
              "spring.profiles.active=prod",
              "DATABASE_URL=jdbc:postgresql://localhost/test",
              "DB_USERNAME=test-user",
              "DB_PASSWORD=test-password",
              "JWT_SECRET=test-only-secret-with-more-than-32-characters",
              "ADMIN_EMAIL=admin@example.test",
              "ADMIN_PASSWORD=test-password",
              "CORS_ALLOWED_ORIGIN=https://example.test",
              "GEMINI_API_KEY=test-gemini-key",
              "BREVO_API_KEY=test-brevo-key");

  @Test
  @DisplayName("should wire real AI and Brevo adapters without any mock adapters in prod")
  void prod_wiresRealAdaptersOnly() {
    contextRunner.run(
        context -> {
          assertThat(context)
              .hasSingleBean(SpringAiNarrativeExtractionAdapter.class)
              .hasSingleBean(SpringAiEntityResolutionAdapter.class)
              .hasSingleBean(SpringAiConflictDetectionAdapter.class)
              .hasSingleBean(SpringAiQueryAnsweringAdapter.class)
              .hasSingleBean(SpringAiEmbeddingAdapter.class)
              .hasSingleBean(BrevoEmailAdapter.class)
              .doesNotHaveBean(MockNarrativeExtractionAdapter.class)
              .doesNotHaveBean(MockEntityResolutionAdapter.class)
              .doesNotHaveBean(MockConflictDetectionAdapter.class)
              .doesNotHaveBean(MockQueryAnsweringAdapter.class)
              .doesNotHaveBean(MockEmbeddingAdapter.class)
              .doesNotHaveBean(MockEmailAdapter.class);
        });
  }

  @Test
  @DisplayName("should fail startup when a mock adapter is registered under prod")
  void prodWithMockAdapter_failsStartup() {
    contextRunner
        .withUserConfiguration(ForcedMockAdapterConfiguration.class)
        .run(
            context -> {
              assertThat(context).hasFailed();
              assertThat(context.getStartupFailure())
                  .hasStackTraceContaining("Unsafe production profile")
                  .hasStackTraceContaining("MockNarrativeExtractionAdapter");
            });
  }

  @Test
  @DisplayName("should fail prod startup when EMBEDDING_DIMENSION is not 1536")
  void prodWithNon1536EmbeddingDimension_failsStartup() {
    contextRunner
        .withPropertyValues("EMBEDDING_DIMENSION=1024")
        .run(
            context -> {
              assertThat(context).hasFailed();
              assertThat(context.getStartupFailure())
                  .hasStackTraceContaining("EMBEDDING_DIMENSION must be 1536")
                  .hasStackTraceContaining("1024");
            });
  }

  @Test
  @DisplayName("should fail prod,render-dev startup when EMBEDDING_DIMENSION is not 1536")
  void prodRenderDevWithNon1536EmbeddingDimension_failsStartup() {
    contextRunner
        .withPropertyValues("spring.profiles.active=prod,render-dev", "EMBEDDING_DIMENSION=1024")
        .run(
            context -> {
              assertThat(context).hasFailed();
              assertThat(context.getStartupFailure())
                  .hasStackTraceContaining("EMBEDDING_DIMENSION must be 1536")
                  .hasStackTraceContaining("1024");
            });
  }

  @Configuration(proxyBeanMethods = false)
  @EnableConfigurationProperties({
    GoogleGenAiConnectionProperties.class,
    GoogleGenAiEmbeddingConnectionProperties.class
  })
  @Import({
    ApplicationConfig.class,
    LlmCostLogger.class,
    AiConfig.class,
    SpringAiNarrativeExtractionAdapter.class,
    SpringAiEntityResolutionAdapter.class,
    SpringAiConflictDetectionAdapter.class,
    SpringAiQueryAnsweringAdapter.class,
    SpringAiEmbeddingAdapter.class,
    MockNarrativeExtractionAdapter.class,
    MockEntityResolutionAdapter.class,
    MockConflictDetectionAdapter.class,
    MockQueryAnsweringAdapter.class,
    MockEmbeddingAdapter.class,
    BrevoEmailAdapter.class,
    MockEmailAdapter.class,
    QueryPromptAssembler.class,
    QueryResponseParser.class
  })
  static class AdapterConfiguration {

    @Bean
    ChatModel chatModel() {
      return mock(ChatModel.class);
    }

    @Bean
    EmbeddingModel embeddingModel() {
      return mock(EmbeddingModel.class);
    }

    @Bean
    LlmCostAccountingPort llmCostAccountingPort() {
      return mock(LlmCostAccountingPort.class);
    }

    @Bean
    SessionRepository sessionRepository() {
      return mock(SessionRepository.class);
    }

    @Bean
    RestClient.Builder restClientBuilder() {
      return RestClient.builder();
    }
  }

  @TestConfiguration(proxyBeanMethods = false)
  static class ForcedMockAdapterConfiguration {

    @Bean
    MockNarrativeExtractionAdapter mockNarrativeExtractionAdapter() {
      return new MockNarrativeExtractionAdapter();
    }
  }
}
