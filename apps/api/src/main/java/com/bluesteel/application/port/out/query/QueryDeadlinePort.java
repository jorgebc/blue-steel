package com.bluesteel.application.port.out.query;

import java.util.function.Supplier;

/** Supplies a cross-thread cancellation scope for the complete Query Mode provider operation. */
public interface QueryDeadlinePort {

  Operation open(int deadlineSeconds);

  interface Operation {
    <T> T call(Supplier<T> operation);

    void cancel();
  }
}
