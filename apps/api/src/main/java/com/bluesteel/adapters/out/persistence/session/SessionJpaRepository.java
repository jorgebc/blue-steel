package com.bluesteel.adapters.out.persistence.session;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface SessionJpaRepository extends JpaRepository<SessionJpaEntity, UUID> {

  @Modifying
  @Query(
      value =
          "UPDATE sessions SET status='processing', attempt_count=1, attempt_id=:attemptId, failure_reason=NULL, failure_stage=NULL, diff_payload=NULL, updated_at=now() "
              + "WHERE id=:sessionId AND status='pending' AND attempt_count=0",
      nativeQuery = true)
  int claimInitialAttempt(@Param("sessionId") UUID sessionId, @Param("attemptId") UUID attemptId);

  @Modifying
  @Query(
      value =
          "UPDATE sessions SET status='processing', attempt_count=attempt_count+1, attempt_id=:newAttemptId, failure_reason=NULL, failure_stage=NULL, diff_payload=NULL, updated_at=now() "
              + "WHERE id=:sessionId AND campaign_id=:campaignId AND status='failed' "
              + "AND attempt_id IS NOT DISTINCT FROM :expectedAttemptId "
              + "AND attempt_count=:expectedAttemptCount AND attempt_count < 4 "
              + "AND failure_reason IS NOT DISTINCT FROM :expectedFailureReason "
              + "AND (failure_reason IS NULL OR failure_reason NOT IN ('INVALID_INPUT','CONFIGURATION_ERROR','LLM_OUTPUT_TRUNCATED'))",
      nativeQuery = true)
  int claimRetryAttempt(
      @Param("sessionId") UUID sessionId,
      @Param("campaignId") UUID campaignId,
      @Param("expectedAttemptId") UUID expectedAttemptId,
      @Param("expectedAttemptCount") int expectedAttemptCount,
      @Param("expectedFailureReason") String expectedFailureReason,
      @Param("newAttemptId") UUID newAttemptId);

  @Modifying
  @Query(
      value =
          "UPDATE sessions SET status='processing', updated_at=now() "
              + "WHERE id=:sessionId AND status='processing' AND attempt_id=:attemptId",
      nativeQuery = true)
  int heartbeatProcessingAttempt(
      @Param("sessionId") UUID sessionId, @Param("attemptId") UUID attemptId);

  @Modifying
  @Query(
      value =
          "UPDATE sessions SET status='draft', diff_payload=CAST(:diffPayload AS JSONB), failure_reason=NULL, failure_stage=NULL, updated_at=now() "
              + "WHERE id=:sessionId AND status='processing' AND attempt_id=:attemptId",
      nativeQuery = true)
  int saveDraftAttempt(
      @Param("sessionId") UUID sessionId,
      @Param("attemptId") UUID attemptId,
      @Param("diffPayload") String diffPayload);

  @Modifying
  @Query(
      value =
          "UPDATE sessions SET status='failed', failure_reason=:failureReason, failure_stage=:failureStage, updated_at=now() "
              + "WHERE id=:sessionId AND status IN ('pending','processing') AND attempt_id=:attemptId",
      nativeQuery = true)
  int saveFailureAttempt(
      @Param("sessionId") UUID sessionId,
      @Param("attemptId") UUID attemptId,
      @Param("failureReason") String failureReason,
      @Param("failureStage") String failureStage);

  /** Returns the single session in {@code processing} or {@code draft} status for a campaign. */
  @Query(
      "SELECT s FROM SessionJpaEntity s WHERE s.campaignId = :campaignId"
          + " AND s.status IN ('processing', 'draft')")
  Optional<SessionJpaEntity> findActiveByCampaignId(@Param("campaignId") UUID campaignId);

  /** Returns one page of the campaign's sessions; ordering is supplied via {@link Pageable}. */
  List<SessionJpaEntity> findByCampaignId(UUID campaignId, Pageable pageable);

  /** Returns the total number of sessions in the campaign. */
  long countByCampaignId(UUID campaignId);

  /** Returns {@code COALESCE(MAX(sequenceNumber), 0) + 1} across committed sessions (D-069). */
  @Query(
      "SELECT COALESCE(MAX(s.sequenceNumber), 0) + 1 FROM SessionJpaEntity s"
          + " WHERE s.campaignId = ?1 AND s.status = 'committed'")
  int nextSequenceNumber(UUID campaignId);

  /** Returns the id of the committed session with the highest sequence number (D-107). */
  @Query(
      "SELECT s.id FROM SessionJpaEntity s WHERE s.campaignId = ?1 AND s.status = 'committed'"
          + " AND s.sequenceNumber = (SELECT MAX(s2.sequenceNumber) FROM SessionJpaEntity s2"
          + " WHERE s2.campaignId = ?1 AND s2.status = 'committed')")
  Optional<UUID> findLatestCommittedSessionId(UUID campaignId);
}
