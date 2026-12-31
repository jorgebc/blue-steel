package com.bluesteel.adapters.out.ai;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import okhttp3.Call;

/** Carries an operation deadline to the OkHttp call made on the provider thread. */
final class ProviderCallContext {

  private static final ThreadLocal<Operation> CURRENT = new ThreadLocal<>();
  private static final ScheduledExecutorService DEADLINE_EXECUTOR =
      Executors.newSingleThreadScheduledExecutor(
          task -> {
            Thread thread = new Thread(task, "provider-call-deadlines");
            thread.setDaemon(true);
            return thread;
          });

  private ProviderCallContext() {}

  static Operation current() {
    return CURRENT.get();
  }

  static final class Operation
      implements com.bluesteel.application.port.out.query.QueryDeadlinePort.Operation {
    private final int readTimeoutMillis;
    private final long deadlineNanos;
    private final Set<Call> activeCalls = ConcurrentHashMap.newKeySet();
    private volatile boolean cancelled;

    Operation(int readTimeoutSeconds, int deadlineSeconds) {
      this.readTimeoutMillis = Math.multiplyExact(readTimeoutSeconds, 1000);
      this.deadlineNanos = System.nanoTime() + TimeUnit.SECONDS.toNanos((long) deadlineSeconds);
    }

    @Override
    public <T> T call(Supplier<T> operation) {
      Operation previous = CURRENT.get();
      CURRENT.set(this);
      long remainingNanos = Math.max(0, deadlineNanos - System.nanoTime());
      ScheduledFuture<?> deadline =
          DEADLINE_EXECUTOR.schedule(this::cancel, remainingNanos, TimeUnit.NANOSECONDS);
      try {
        return operation.get();
      } finally {
        deadline.cancel(false);
        if (previous == null) {
          CURRENT.remove();
        } else {
          CURRENT.set(previous);
        }
        activeCalls.clear();
      }
    }

    int readTimeoutMillis() {
      return readTimeoutMillis;
    }

    void register(Call call) {
      if (cancelled) {
        call.cancel();
      } else {
        activeCalls.add(call);
        if (cancelled && activeCalls.remove(call)) {
          call.cancel();
        }
      }
    }

    void unregister(Call call) {
      activeCalls.remove(call);
    }

    @Override
    public void cancel() {
      cancelled = true;
      activeCalls.forEach(Call::cancel);
      activeCalls.clear();
    }
  }
}
