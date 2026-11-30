package com.bluesteel.application.port.in.session;

import com.bluesteel.application.model.session.RetrySessionCommand;
import com.bluesteel.application.model.session.RetrySessionResult;

/** Manually restarts a retryable failed session from its retained narrative input. */
public interface RetrySessionUseCase {

  RetrySessionResult retry(RetrySessionCommand command);
}
