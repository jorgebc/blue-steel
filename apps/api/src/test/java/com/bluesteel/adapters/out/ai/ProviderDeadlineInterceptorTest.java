package com.bluesteel.adapters.out.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Provider deadline interceptor")
class ProviderDeadlineInterceptorTest {

  @Test
  @DisplayName("should stop a real provider call at its deadline on a worker thread")
  void deadline_cancelsRealCallFromAnotherThread() throws Exception {
    try (ServerSocket server = new ServerSocket(0)) {
      CompletableFuture<Void> serverTask =
          CompletableFuture.runAsync(
              () -> {
                try (var socket = server.accept()) {
                  BufferedReader request =
                      new BufferedReader(
                          new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                  while (!request.readLine().isEmpty()) {}
                  Thread.sleep(5_000);
                } catch (IOException ignored) {
                  // The client is expected to close the socket when its operation deadline expires.
                } catch (InterruptedException interrupted) {
                  Thread.currentThread().interrupt();
                }
              });
      OkHttpClient client = AiConfig.createProviderHttpClient();
      ProviderCallContext.Operation operation = new ProviderCallContext.Operation(5, 1);

      CompletableFuture<Void> providerCall =
          CompletableFuture.runAsync(
              () ->
                  operation.call(
                      () -> {
                        try {
                          client
                              .newCall(
                                  new Request.Builder()
                                      .url("http://localhost:" + server.getLocalPort())
                                      .build())
                              .execute()
                              .close();
                        } catch (IOException expected) {
                          throw new RuntimeException(expected);
                        }
                        return null;
                      }));

      assertThatThrownBy(() -> providerCall.get(3, TimeUnit.SECONDS))
          .hasRootCauseInstanceOf(IOException.class);
      assertThat(serverTask.isDone()).isFalse();
      client.dispatcher().executorService().shutdownNow();
    }
  }

  @Test
  @DisplayName("should make one request and not follow an automatic redirect")
  void oneLogicalAttempt_doesNotFollowRedirect() throws Exception {
    AtomicInteger requests = new AtomicInteger();
    HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
    server.createContext(
        "/",
        exchange -> {
          requests.incrementAndGet();
          exchange.getResponseHeaders().add("Location", "/follow-up");
          exchange.sendResponseHeaders(302, -1);
          exchange.close();
        });
    server.start();
    OkHttpClient client = AiConfig.createProviderHttpClient();
    try {
      assertThat(client.retryOnConnectionFailure()).isFalse();
      assertThat(client.followRedirects()).isFalse();
      try (var response =
          client
              .newCall(
                  new Request.Builder()
                      .url("http://localhost:" + server.getAddress().getPort() + "/")
                      .build())
              .execute()) {
        assertThat(response.code()).isEqualTo(302);
      }
      assertThat(requests).hasValue(1);
    } finally {
      server.stop(0);
      client.dispatcher().executorService().shutdownNow();
    }
  }
}
