# F10.1.4 — Add guarded hard delete for failed sessions

**Estimate:** M · **Status:** Not started · **Depends on:** F10.1.2

## Goal

Add a campaign-scoped GM-only operation that permanently deletes an eligible `FAILED` session and
its retained narrative input, but only after attempt fencing and transactional checks establish
that no protected provenance or world-state references would be lost. Preserve the existing
`DRAFT → DISCARDED` behavior.

## Safety contract

- Require the owning campaign's GM, an existing session in `FAILED`, and the current attempt ID.
- Serialize deletion with related writes and perform eligibility/reference checks and deletion in
  one transaction.
- Fail closed with `409 SESSION_DELETE_BLOCKED` if proposal, world-state, embedding, query-history,
  or any other protected reference exists, or if a check cannot establish safety. Do not null
  provenance, remove query citations, or rely on cascading FKs to clean up world-state data.
- The session's `narrative_blocks` row is intentionally deleted with the session. No other
  cascaded data is presumed safe to remove.
- Pipeline writes and recovery updates remain conditional on `PROCESSING` plus the current
  attempt ID. A late worker may continue an external provider call, but cannot persist into a
  deleted session. This does not claim physical worker cancellation.
- The delete is a narrow exception to D-001's append-only rationale for discarded submissions and
  must be explicitly recorded before shipping.

## Verified files

- `apps/api/src/main/java/com/bluesteel/adapters/in/web/session/SessionController.java`
- New `apps/api/src/main/java/com/bluesteel/application/service/session/DeleteFailedSessionService.java`
- `apps/api/src/main/java/com/bluesteel/application/service/session/DiscardSessionService.java`
- `apps/api/src/main/java/com/bluesteel/application/service/session/ListSessionsService.java`
- `apps/api/src/main/java/com/bluesteel/application/service/session/GetSessionDetailService.java`
- `apps/api/src/main/java/com/bluesteel/application/service/session/GetSessionStatusService.java`
- `apps/api/src/main/java/com/bluesteel/application/service/session/GetSessionDiffService.java`
- `apps/api/src/main/java/com/bluesteel/adapters/out/persistence/session/SessionJpaRepository.java`
- `apps/api/src/main/java/com/bluesteel/adapters/out/persistence/session/SessionPersistenceAdapter.java`
- Verify proposal, world-state, embedding, narrative and query-citation references using migrations
  0021, 0022, 0025, 0026 and 0028 and their current persistence adapters.
- Tests: `SessionControllerTest`, `SessionPersistenceAdapterIT`, plus focused proposal,
  world-state/export and query-history integration coverage.

## Tasks

1. Extend existing `DELETE /{sid}` behavior: preserve draft discard as-is, and dispatch `FAILED`
   to a GM-authorized, campaign-scoped conditional physical delete. Repeated deletion returns
   `404 SESSION_NOT_FOUND`.
2. Lock/claim the session in `FAILED` for its current attempt and verify all protected references
   before deletion. Check proposal FKs, session-linked world-state/embedding relationships that
   otherwise cascade, and query-log citation JSON. A detected reference or inconclusive check
   returns `409 SESSION_DELETE_BLOCKED`; never leak SQL/constraint details. Keep checks and delete
   in one transaction, and verify concurrent reference creation cannot bypass the guard.
3. Delete only the session and its intended narrative input. Do not cascade/delete world-state,
   proposal, embedding, export, or query-history data. If a cascade relationship would remove
   protected data, the guard must reject the delete before issuing SQL `DELETE`.
4. Verify ordinary list/count/detail/status/diff/export and session appearance reads naturally omit
   the physically deleted row. Do not add soft-hide columns or visibility filters.
5. Keep existing DRAFT discard state transition and authorization unchanged. Return `422
   SESSION_INVALID_STATUS` for non-FAILED, non-DRAFT states, and preserve campaign-scoping and
   not-found concealment.
6. Confirm every pipeline output/failure write is fenced by attempt ID and `PROCESSING` status;
   deleting an eligible failed row must leave no route by which a late worker can recreate or mutate
   it.

## Tests

- `DeleteFailedSessionServiceTest`: GM success; non-GM 403; missing/wrong campaign/deleted 404;
  non-FAILED status 422; protected or unverifiable references return 409.
- Controller: `DELETE /{sid}` preserves draft discard; for `FAILED`, deletes and returns the
  existing success envelope with `data: null`; repeat delete returns 404.
- PostgreSQL integration tests: successful delete removes session and narrative; each protected
  reference (proposal FK, world-state/cascaded relation, embedding and query citation) blocks
  deletion and preserves all involved rows; concurrent reference creation cannot race past the
  check; late attempt writes cannot recreate or update the deleted session.
- Verify list/count/detail/status/diff/export/appearance behavior after deletion without introducing
  soft-hide filters.

Use `@DisplayName` on every new backend `@Test`.

## Acceptance criteria

- Only an existing `FAILED` session in the owning campaign can be permanently deleted, and only by
  a GM.
- Existing `DRAFT → DISCARDED` behavior remains unchanged.
- Any protected reference or inconclusive reference audit blocks deletion with the stable 409
  contract; no protected data is removed or orphaned.
- The session and its narrative input are removed only when all checks pass.
- Late attempt writes cannot modify or recreate the deleted session.
- The D-001 policy exception is recorded before shipping.

## Rollback

Disable the failed-session deletion endpoint only after confirming no delete transaction is in
flight. Deleted rows and narrative cannot be restored by application rollback; do not imply
reversibility. Retain the additive attempt metadata required by F10.1.2 and use an explicit backup
restore procedure only if recovery is required.

## Skills

Read `skills/SKILLS_INDEX.md`, `skills/backend-endpoint/SKILL.md`,
`skills/backend-testing/SKILL.md`, `skills/database-migration/SKILL.md`, and `apps/api/CLAUDE.md`.
No new FK cleanup or destructive migration is permitted.

## Kickoff prompt

```text
Implement F10.1.4 only: add a GM-only campaign-scoped DELETE operation for FAILED sessions, while
preserving existing DRAFT discard behavior. Read CLAUDE.md, apps/api/CLAUDE.md, skills/SKILLS_INDEX.md,
backend-endpoint, backend-testing, and database-migration. Verify F10.1.2 attempt fencing exists
first. Perform current-attempt/state checks and all protected-reference checks in the deletion
transaction. Fail closed with 409 SESSION_DELETE_BLOCKED for proposal, world-state, embedding,
query-history references or inconclusive checks; do not null provenance or rely on cascades.
Deleting the session's narrative input is intended. Verify late workers cannot write/recreate the
row and that concurrent reference creation cannot bypass guards. Preserve list/detail/export behavior
by physical absence; do not add deleted_at/soft-hide filters. Add PostgreSQL integration tests,
@DisplayName on every test, and run focused API tests plus spotless:check. Do not edit historical
migrations, ROADMAP_V2.md, or .ai files. Ensure the D-001 exception is recorded before shipping.
```
