package com.bluesteel.adapters.out.ai;

import java.io.IOException;
import okhttp3.Interceptor;
import okhttp3.Response;

/** Applies per-use-case read timeouts and registers real calls for cross-thread cancellation. */
final class ProviderDeadlineInterceptor implements Interceptor {

  @Override
  public Response intercept(Chain chain) throws IOException {
    ProviderCallContext.Operation operation = ProviderCallContext.current();
    if (operation == null) {
      return chain.proceed(chain.request());
    }
    var call = chain.call();
    operation.register(call);
    try {
      return chain
          .withReadTimeout(
              operation.readTimeoutMillis(), java.util.concurrent.TimeUnit.MILLISECONDS)
          .proceed(chain.request());
    } finally {
      operation.unregister(call);
    }
  }
}
