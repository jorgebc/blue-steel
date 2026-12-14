# F10.1 Copilot CLI Implementation Prompts

Copy one phase prompt into a new Copilot CLI session from the repository root. Implement one phase
per session and follow its phase plan as the detailed source of truth. Do not start a later phase
until its dependencies are present and verified.

## Phase order

```text
F10.1.1 Failure accounting
        |
F10.1.2 Attempt persistence and fencing
       / \
F10.1.3  F10.1.4
Retry    Guarded hard delete
       \ /
F10.1.5 Frontend API
        |
F10.1.6 List/detail UI
        |
F10.1.7 Regression hardening
```

F10.1.3 and F10.1.4 may proceed independently after F10.1.2. Frontend API work requires both
backend contracts. UI work requires the frontend API work.

## Shared instructions

Each phase prompt below is standalone and includes the required constraints:

- Read root `CLAUDE.md`, the relevant `apps/api/CLAUDE.md` or `apps/web/CLAUDE.md`,
  `skills/SKILLS_INDEX.md`, the applicable skills, and the referenced phase plan before editing.
- Check the current worktree and actual implementation state. Preserve unrelated user changes.
  Verify prerequisites instead of assuming earlier phases are complete. If a prerequisite or
  contract is missing or inconsistent, stop and report the blocker rather than improvising.
- Implement only the named phase and its directly required call sites/tests. Do not add automatic
  retries, stage resume, a durable queue/outbox, or unrelated behavior.
- Keep V3 inactive. Do not edit `ROADMAP_V2.md`, `.ai/` files, or historical Liquibase migrations.
  Update roadmap status only after the relevant work is merged and documentation changes are
  explicitly authorized.
- Keep API failure details safe: never return raw exception text, prompts, narrative, stack traces,
  SQL details, or constraint names.
- For failed-session deletion, preserve existing `DRAFT -> DISCARDED` behavior. A `FAILED` session
  may be physically deleted only after current-attempt fencing and fail-closed checks for proposal,
  world-state, embedding, query-history, and other protected references. Any protected reference
  or inconclusive check blocks deletion with `409 SESSION_DELETE_BLOCKED`. Do not null provenance
  or rely on cascades to remove protected data; deleting the session's own narrative input is
  intentional.
- Do not claim attempt fencing cancels an in-flight provider call. The selected delete behavior is
  a narrow exception to D-001's append-only rationale; ensure an explicit policy exception is
  recorded before shipping. Do not edit `DECISIONS.md` without authorization.
- Follow project test conventions, including `@DisplayName` on every backend `@Test`, and run the
  focused checks listed in the phase plan.

## F10.1.1 - Correct pipeline failure accounting

```text
Implement F10.1.1 only: make ingestion failures consistently reach a safe FAILED state. Read root
CLAUDE.md, apps/api/CLAUDE.md, skills/SKILLS_INDEX.md, the session-ingestion-pipeline and
backend-testing skills, and docs/plans/f10-1-session-failure-recovery/01-failure-accounting.md.
Trace the current listener and each stage's failure behavior. Ensure extraction, entity resolution,
conflict detection, diff generation, and pre-stage dispatch failures are recorded by one
well-defined owner with a stable safe code/stage, then propagate the original failure. If failure
persistence also fails, report both failures without turning the pipeline into a success. Do not
add schema, retry/delete APIs, frontend behavior, or change pre-session validation. Add focused
tests with @DisplayName and run the phase's targeted backend tests and spotless:check from apps/api.
```

## F10.1.2 - Add attempt persistence and fencing

```text
Implement F10.1.2 only: add the attempt metadata and conditional write fencing required by retry
and guarded deletion. Read root CLAUDE.md, apps/api/CLAUDE.md, skills/SKILLS_INDEX.md, the
session-ingestion-pipeline, database-migration, and backend-testing skills, and
docs/plans/f10-1-session-failure-recovery/02-attempt-fencing.md plus 00-overview.md. Verify
F10.1.1 is complete. Confirm the current Liquibase sequence, then add an append-only migration for
attempt_count, attempt_id, and failure_stage only; do not add deleted_at. Backfill existing rows
safely, preserve the active-session partial unique index, atomically claim initial attempts, carry
the attempt UUID through events, and fence all pipeline/recovery writes by current attempt and
status. Cover stale workers/schedulers, concurrent claims, backfill, and index behavior with
PostgreSQL tests. Document the worker-drain rollout constraint; do not claim fencing cancels
provider work. Run focused tests, relevant integration tests, and spotless:check from apps/api.
```

## F10.1.3 - Add bounded manual retry

```text
Implement F10.1.3 only: add a GM-authorized, campaign-scoped manual retry for FAILED sessions.
Read root CLAUDE.md, apps/api/CLAUDE.md, skills/SKILLS_INDEX.md, the backend-endpoint,
backend-testing, and session-ingestion-pipeline skills, and
docs/plans/f10-1-session-failure-recovery/03-manual-retry.md plus 00-overview.md. Verify the
F10.1.2 attempt fencing and schema exist before coding; stop if they do not. Retry from retained
original narrative input, with an atomic claim, a maximum of three total attempts, a new attempt
UUID, and safe failure reset. Return the documented 202 response without the UUID. Map duplicate
claims and active-session conflicts to documented 409 errors; use documented 403/404/422 errors for
other preconditions. Dispatch after the claim commits and fence dispatch failure handling. Do not
implement deletion, frontend changes, automatic retry, stage resume, or a queue/outbox. Add focused
service/controller/PostgreSQL concurrent-claim tests with @DisplayName. Run focused API tests and
spotless:check from apps/api.
```

## F10.1.4 - Add guarded hard delete for failed sessions

```text
Implement F10.1.4 only: add the guarded hard-delete behavior in
docs/plans/f10-1-session-failure-recovery/04-guarded-hard-delete.md. Read root CLAUDE.md,
apps/api/CLAUDE.md, skills/SKILLS_INDEX.md, backend-endpoint, backend-testing, database-migration,
and 00-overview.md. Verify F10.1.2 fencing exists. Preserve existing DRAFT -> DISCARDED behavior.
For FAILED, require the owning campaign's GM and current attempt; serialize eligibility checks and
deletion in one transaction. Check proposal FKs, all cascade-backed world-state/embedding
relationships, query-citation JSON, and other protected references. Any reference or inconclusive
check returns 409 SESSION_DELETE_BLOCKED without deleting protected data. The session's own
narrative input may be removed with it. Verify concurrent reference creation cannot bypass checks
and a late worker cannot write or recreate the session. Do not add deleted_at, soft hiding,
visibility filters, FK cleanup, or destructive cascade behavior. Preserve all unrelated changes.
Add PostgreSQL integration tests and @DisplayName on backend tests; run focused API tests and
spotless:check from apps/api. Do not ship until the D-001 exception is explicitly recorded; do not
edit DECISIONS.md without authorization.
```

## F10.1.5 - Add frontend recovery API contract

```text
Implement F10.1.5 only: add typed retry and failed-session delete API operations and cache
behavior. Read root CLAUDE.md, apps/web/CLAUDE.md, skills/SKILLS_INDEX.md, frontend-api-resource,
frontend-testing, and docs/plans/f10-1-session-failure-recovery/05-frontend-api.md plus
00-overview.md. Verify both backend contracts and their exact response/error shapes are
implemented; stop rather than guess if they are not. Preserve distinct detail/status query keys.
Retry success updates detail/status to PROCESSING and invalidates the list. Delete success removes
detail/status cache and invalidates list/count; SESSION_DELETE_BLOCKED and other errors preserve
cached data and surface typed machine-readable codes. Keep sequenceNumber nullable and never expose
attemptId. Add focused API/hook tests for retry/delete transport, cache behavior, and error
preservation. Do not add UI or locale changes. Run focused Vitest tests and npm run type-check from
apps/web.
```

## F10.1.6 - Add list/detail recovery UI

```text
Implement F10.1.6 only: add Retry and Delete actions for FAILED sessions in both the sessions list
and session detail. Read root CLAUDE.md, apps/web/CLAUDE.md, skills/SKILLS_INDEX.md,
frontend-api-resource, frontend-testing, ux-focused-overlay, ux-inline-feedback,
ux-skeleton-crafting, docs/UX_CONSTITUTION.md, and
docs/plans/f10-1-session-failure-recovery/06-frontend-ui.md plus 00-overview.md. Verify F10.1.5
typed mutations exist and match the backend. Apply the documented role gate (GM default; resolve
any outstanding owner choice before release). Show both actions for FAILED; Retry is disabled
when non-retryable or capped. Delete requires accessible destructive confirmation. From detail,
successful deletion returns to session history; from the list, remain there and refresh/remove the
row. A SESSION_DELETE_BLOCKED response preserves the record/cache and shows safe inline feedback.
Poll PENDING and PROCESSING at the existing interval and stop at terminal/error/404 states. Never
render raw exception text; localize English and Spanish; handle null sequence numbers. Add focused
component, accessibility, and keyboard tests; if changing shared FocusedOverlay, test all listed
consumers. Run focused Vitest tests and npm run type-check from apps/web.
```

## F10.1.7 - Harden recovery contract and regressions

```text
Implement F10.1.7 only: complete the cross-layer safety and regression coverage described in
docs/plans/f10-1-session-failure-recovery/07-regression-hardening.md and 00-overview.md. Read root
and both app CLAUDE.md files, skills/SKILLS_INDEX.md, backend-testing, frontend-testing,
database-migration, docs/ARCHITECTURE.md, and docs/app_feature_inventory/session_ingestion.md.
Verify all preceding phases and their actual contracts before proceeding. Test concurrent retry,
active-session conflicts, timeout/retry and old/new attempt races, deletion/reference races,
protected proposal/world-state/embedding/query-citation behavior, exports/appearances, safe error
mapping, polling/cache behavior, and accessibility. If a safety race fails, stop and identify the
owning phase; do not weaken the test. Update read-only architecture/inventory documentation only
when explicitly authorized, and do not edit ROADMAP_V2.md or .ai files. Keep V3 inactive and update
roadmap statuses only after merged implementation and explicit authorization. Run the phase's
focused PostgreSQL integration and frontend tests plus required API/web checks.
```
