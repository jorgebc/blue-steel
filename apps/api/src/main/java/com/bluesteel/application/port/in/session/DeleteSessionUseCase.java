package com.bluesteel.application.port.in.session;

import java.util.UUID;

/** Driving port for deleting failed sessions or preserving draft discard behavior. */
public interface DeleteSessionUseCase {

  /** Deletes an eligible FAILED session or discards a DRAFT session. */
  void delete(UUID sessionId, UUID callerId, UUID campaignId);
}
