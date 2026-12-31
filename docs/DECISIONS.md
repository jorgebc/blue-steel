# DECISIONS — Blue Steel

Decision log for Blue Steel, an AI-assisted narrative memory system for tabletop RPG campaigns.

**Format:** Each entry records what was decided, why, and what alternatives were considered.  
**Convention:** Entries are append-only. Superseded decisions are marked, not deleted.

---

## Decision Index

| ID | Title | Status | Phase |
|---|---|---|---|
| D-001 | World state is cumulative | ✅ Active | Definition |
| D-002 | User confirmation required before world state commit | ✅ Active | Definition |
| D-003 | Query responses are grounded with session citations | ✅ Active | Definition |
| D-004 | Input Mode review model: structured diff | ✅ Active | Definition |
| D-005 | Narrative summary header in diff review | ✅ Active | Definition |
| D-006 | Delta-only display for existing entities in diff | ✅ Active | Definition |
| D-007 | New entities show full extracted profile in diff | ✅ Active | Definition |
| D-008 | Three interaction modes: Input, Query, Exploration | ✅ Active | Definition |
| D-009 | Exploration Mode views: timeline, entities, spaces, relations | ✅ Active | Definition |
| D-010 | Exploration Mode is read-only for world state | ✅ Active | Definition |
| D-011 | Annotations are a first-class non-canonical feature | ✅ Active | Definition |
| D-012 | "Propose a change" affordance present in v1, pipeline in v2 | ✅ Active | Definition |
| D-013 | v1 ships auth + roles (updated by D-025) | ⚠️ Superseded | Definition |
| D-014 | Session upload and diff review are GM-only by default | ⚠️ Superseded | Definition |
| D-015 | Editor role: player promoted to session upload rights by GM | ✅ Active | Definition |
| D-016 | Proposal/approval system designed in data model v1, ships v2 | ✅ Active | Definition |
| D-017 | Proposal approval rule: ≥1 player co-sign → GM decides | ✅ Active | Definition |
| D-018 | GM veto is unilateral | ✅ Active | Definition |
| D-019 | Abandoned proposals expire (TTL defined in v2) | ✅ Active | Definition |
| D-020 | Platform minimum group size: 3 | ✅ Active | Definition |
| D-021 | All domain entities carry owner_id from day one | ✅ Active | Definition |
| D-022 | Monorepo structure: apps/web + apps/api | ✅ Active | Definition |
| D-023 | License: MIT | ✅ Active | Definition |
| D-024 | Multiple campaigns, admin-only creation | ✅ Active | Definition |
| D-025 | Admin is a singleton platform-level super-user | ✅ Active | Definition |
| D-026 | Onboarding flow: admin creates campaign and assigns GM | ✅ Active | Definition |
| D-027 | Backend stack: Java 25 + Spring Boot 4.0.3 | ✅ Active | Definition |
| D-028 | Build tool: Maven | ✅ Active | Definition |
| D-029 | Database migration tool: Liquibase | ✅ Active | Definition |
| D-030 | Frontend stack: React + Vite + TypeScript | ✅ Active | Definition |
| D-031 | Database: PostgreSQL + pgvector (single instance) | ✅ Active | Definition |
| D-032 | LLM provider: Anthropic via Spring AI, provider-agnostic boundary | ⚠️ Superseded (D-093) | Definition |
| D-033 | OQ-2 resolved — Conflict handling: non-blocking surface (Option C) | ✅ Active | Definition |
| D-034 | LLM cost governance: bounded pipeline + provider-level spend cap | ✅ Active | Definition |
| D-035 | OQ-3 resolved — World state versioning: per-entity version history | ✅ Active | Definition |
| D-036 | Mutation testing: PITest via Maven plugin | ✅ Active | Definition |
| D-037 | Architecture boundary tests: ArchUnit | ✅ Active | Definition |
| D-038 | Package structure: domain / application / adapters / config | ✅ Active | Definition |
| D-039 | Configuration classes co-located with their adapter | ✅ Active | Definition |
| D-040 | OQ-C resolved — Embedding model: OpenAI text-embedding-3-small | ⚠️ Superseded (D-093) | Definition |
| D-041 | OQ-A resolved — Entity resolution: two-stage pgvector + LLM | ✅ Active | Definition |
| D-042 | OQ-E resolved — Uncertain entity card: resolution required before commit | ✅ Active | Definition |
| D-043 | Authentication: stateless JWT (auth only); campaign role via DB (authz) | ✅ Active | Definition |
| D-044 | Environment model: local + prod only | ⚠️ Superseded in part by D-115 | Definition |
| D-045 | Frontend hosting: Vercel free tier | ✅ Active | Definition |
| D-046 | Backend hosting: Oracle Cloud Always Free ARM VM | ⚠️ Superseded by D-091 | Definition |
| D-047 | Database hosting: Neon free tier (PostgreSQL + pgvector) | ⚠️ Superseded for PROD by D-115 | Definition |
| D-048 | CI/CD: GitHub Actions with path-filtered workflows | ✅ Active | Definition |
| D-049 | Local dev LLM strategy: mock ports by default, real APIs via profile flag | ✅ Active | Definition |
| D-050 | Secret management: .env file on Oracle VM, never committed | ⚠️ Superseded by D-092 | Definition |
| D-051 | User onboarding: invitation-only, email with temporary password | ✅ Active | Definition |
| D-052 | Query execution model: synchronous, single LLM call, 504 on timeout | ✅ Active | Definition |
| D-053 | Commit payload: "add" action (manually introduce missed entities) deferred to v2 | ✅ Active | Definition |
| D-054 | Draft session policy: single active draft per campaign; GM-discardable (soft delete) | ✅ Active | Definition |
| D-055 | OQ-D resolved — Pagination: offset for entity lists, keyset for Timeline | ✅ Active | Definition |
| D-056 | No E2E tests; backend top level is integration with external services mocked | ✅ Active | Definition |
| D-057 | Pre-Phase 1 gate: Spring Boot 4.x compatibility must be verified before development | ✅ Active | Definition |
| D-058 | OQ-6 resolved — Q&A log deferred to v2; queries are stateless in v1 | ✅ Active | Definition |
| D-059 | OQ-B resolved — JWT: HS256, 15-min access token, rotating refresh tokens (30-day TTL) | ✅ Active | Definition |
| D-060 | Auth implementation: self-implemented on Spring Security; email delivery outsourced via EmailPort | ✅ Active | Definition |
| D-061 | Campaign creation atomically assigns the initial GM | ✅ Active | Definition |
| D-062 | pgvector retrieval uses native queries; Spring AI VectorStore not used | ✅ Active | Definition |
| D-063 | Embedding generation is async post-commit; commit endpoint returns immediately | ✅ Active | Definition |
| D-064 | Two invitation endpoints: platform-level (admin) and campaign-scoped (GM) | ✅ Active | Definition |
| D-065 | Commit message format: Conventional Commits | ✅ Active | Definition |
| D-066 | Branch naming: type/short-description (kebab-case) | ✅ Active | Definition |
| D-067 | Frontend form library: React Hook Form | ✅ Active | Definition |
| D-068 | Frontend package manager: npm | ✅ Active | Definition |
| D-069 | Session `sequence_number` assigned at commit, nullable until then | ✅ Active | Definition |
| D-070 | Self-service password reset not implemented in v1 | ✅ Active | Definition |
| D-071 | Java code style: Spotless + google-java-format | ✅ Active | Definition |
| D-072 | Structured logging: logstash-logback-encoder; MDC fields for LLM calls | ✅ Active | Definition |
| D-073 | Admin bootstrap: `ApplicationReadyEvent` startup listener seeded from env vars | ✅ Active | Phase 1 |
| D-074 | Stuck-processing recovery: startup transition + scheduled TTL check | ✅ Active | Phase 2 |
| D-075 | `EmailPort` activation: `email-real` Spring profile, independent of `llm-real` | ✅ Active | Phase 1 |
| D-076 | DiffPayload and CommitPayload are formalized JSON contracts in ARCHITECTURE.md §7.6 | ✅ Active | Phase 2 |
| D-077 | Invitation model: no invitations table; temporary password + `force_password_change` flag | ✅ Active | Phase 1 |
| D-078 | Domain constructors enforce non-blank invariants; adapter Bean Validation is first line, not sole gatekeeper | ✅ Active | Definition |
| D-079 | CommitPayload: `matchedEntityId` validated at adapter (non-null) and application (campaign ownership) | ✅ Active | Definition |
| D-080 | CommitPayload completeness: explicit decision required for every diff card | ✅ Active | Definition |
| D-081 | CommitPayload validation owned by `CommitService` (application layer); `DiffPayload`/`CommitPayload` remain application-layer types | ✅ Active | Definition |
| D-082 | Modals forbidden — all contextual interactions use Focused Overlays | ✅ Active | Definition |
| D-083 | Toast notifications forbidden — system feedback uses InlineBanner components | ✅ Active | Definition |
| D-084 | 8pt grid system with 4pt micro-spacing — all layout spacing multiples of 4px | ✅ Active | Definition |
| D-085 | Progressive density — low density for Input/Settings/Onboarding; high density for Exploration/Timeline | ✅ Active | Definition |
| D-086 | Mandatory skeleton loading — spinners banned in primary content areas; skeletons derived from DTOs | ✅ Active | Definition |
| D-087 | UX_CONSTITUTION.md is the frontend design authority — read before any UI task | ✅ Active | Definition |
| D-088 | Local LLM option via Ollama (`llm-ollama` profile) + configurable embedding dimension | ✅ Active | Definition |
| D-089 | World-state commit write uses native SQL, not JPA | ✅ Active | Phase 2 |
| D-090 | Versioning: Semantic Versioning via annotated Git tags on `main` (repo-wide, pre-1.0) | ✅ Active | Definition |
| D-091 | Backend hosting: Render free tier (web service, amd64) | ⚠️ Superseded for PROD by D-114 | Definition |
| D-092 | Secret management: Render dashboard env vars + GitHub Actions secrets | ⚠️ Superseded for PROD by D-114 | Definition |
| D-093 | LLM provider migrated to Google AI Studio (Gemini) — chat + embeddings, one key | ✅ Active | Definition |
| D-094 | Exploration Mode (Phase 4) built before Query Mode (Phase 3) | ✅ Active | Phase 4 |
| D-095 | Relations and events carry structured entity links | ✅ Active | Phase 4 |
| D-096 | Query Mode app-level rate limit + daily cost cap | ✅ Active | Phase 3 |
| D-097 | Event type is extracted during ingestion and persisted as `events.event_type` | ✅ Active | Phase 4 |
| D-098 | Roadmap tracking split into `docs/roadmap/` — per-version files + index | ✅ Active | Definition |
| D-099 | Two language axes: per-user UI locale vs per-campaign content language | ✅ Active | Phase 8 |
| D-100 | User profile & settings model: display name, initials/accent avatar, columns on `users` | ✅ Active | Phase 8 |
| D-101 | Hybrid preference persistence (DB source of truth + localStorage mirror) | ✅ Active | Phase 8 |
| D-102 | Global settings live in a top-right account menu; removed from campaign sidebar | ✅ Active | Phase 8 |
| D-103 | Per-campaign content language, fixed at creation, injected into LLM prompts | ✅ Active | Phase 9 |
| D-104 | `proposed_delta` JSONB shape mirrors entity-version `changed_fields` | ✅ Active | Phase 5 |
| D-105 | Proposal TTL: 30-day default, open/cosigned expiry, env-overridable | ✅ Active | Phase 5 |
| D-106 | Concurrent-proposal rule: block at submission, 409 CONCURRENT_PROPOSAL_EXISTS | ✅ Active | Phase 5 |
| D-107 | Proposal↔session linkage is provenance only; approved versions stamped with latest committed session | ✅ Active | Phase 5 |
| D-108 | v2 proposal target scope: actor and space only; events and relations deferred | ✅ Active | Phase 5 |
| D-109 | GM decision recorded as a proposal_votes row; co-sign recorded as cosign row | ✅ Active | Phase 5 |
| D-110 | GM edit-on-approve: optional editedDelta replaces author's proposed_delta | ✅ Active | Phase 5 |
| D-111 | v2 build sequence: phases 5→6→7→8→9; post-1.0 SemVer minor mapping | ✅ Active | Phase 5 |
| D-112 | Campaign export: structured JSON archive, raw-file download, GM-or-admin | ✅ Active | Phase 7 |
| D-113 | `PATCH /me` is a partial merge; empty string clears the display name | ✅ Active | Phase 8 |
| D-114 | PROD hosting: QNAP NAS with sibling PostgreSQL container | ✅ Active | Operations |
| D-115 | Render + Neon are DEV-only | ✅ Active | Operations |
| D-116 | Production and Render DEV Spring profile layout | ✅ Active | Operations |
| D-117 | Provisional NAS HikariCP sizing | ✅ Active | Operations |

---

## Entries

---

### D-001 — World state is cumulative

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
The World State is never replaced by a new session. Each session exclusively extends or modifies the existing state. Historical state is preserved.

**Reason:**  
Narrative continuity requires that the past remain intact. Users must be able to query what was true at any point in the campaign, not just the current state. Replacing state would destroy traceability.

**Alternatives considered:**  
- Snapshot-per-session (full copy each time) — rejected as storage-inefficient and query-complex
- Mutable overwrite — rejected as it destroys history

**F10.1.4 narrow exception:**  
`FAILED` session submissions are an explicitly bounded exception to the general append-only session record. A GM may permanently delete a campaign-scoped `FAILED` session after current-attempt fencing and a transactionally serialized fail-closed audit proves that no proposal, world-state, embedding, query-citation, or other protected reference exists. The deletion removes only the session and its retained `narrative_blocks` input; it must not null provenance, remove protected references, or rely on cascades to delete world-state or embedding data. `DRAFT` remains `DISCARDED` and committed/discarded session records remain append-only.

---

### D-002 — User confirmation required before world state commit

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
No extracted knowledge is committed to world state without explicit user confirmation. The system never auto-commits.

**Reason:**  
AI extraction is fallible. Incorrect data silently entering the world state would degrade the system's reliability and erode user trust. The review step is the trust boundary.

**Alternatives considered:**  
- Auto-commit with undo — rejected because undo after-the-fact is worse UX than review before-the-fact, especially when entities have downstream relations

---

### D-003 — Query responses are grounded with session citations

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
Every query response cites the session(s) that support the answer. The system does not synthesize or infer beyond what was submitted.

**Reason:**  
Prevents hallucination from poisoning the world state. Users need to trust that answers reflect what actually happened in their campaign, not what the AI considers plausible.

**Alternatives considered:**  
- Uncited synthesis — rejected; indistinguishable from invention
- RAG with fuzzy synthesis — may be used internally, but the output layer always grounds to source

---

### D-004 — Input Mode review model: structured diff

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
The review screen presents extraction results as a structured diff organized by category (Actors, Spaces, Events, Relations). Each item is an editable card. Users can accept, edit inline, or delete items. A single Commit action finalizes all changes.

**v1 scope note:** The ability to manually introduce entities the AI missed ("add" action) is deferred to v2 — see D-053. In v1, the three supported actions per item are `accept`, `edit`, and `delete`.

**Reason:**  
Gives users full scope of what is about to change before committing. Familiar mental model (PR review / diff merge). Keeps the interaction structured without being a data entry form.

**Alternatives considered:**  
- **Annotated narrative (Model B):** extraction highlighted inline in the original text. Rejected as primary model — hard to surface missed items, relations are difficult to represent inline, easy to miss the full scope of changes.
- **Step-by-step confirmation (Model C):** one card at a time. Rejected — becomes exhausting for sessions with many extractions; loses gestalt; power users would abandon it. May be revisited as an optional onboarding mode.

---

### D-005 — Narrative summary header in diff review

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
The diff review screen opens with a 1–3 sentence AI-generated narrative summary of the session before the structured diff. Example: *"Session 7 introduced a new faction, the Conclave, and shifted Mira's allegiance away from the party."*

**Reason:**  
Gives users the gestalt of the session before they engage with individual items. Makes fundamental misinterpretations immediately visible at a glance, allowing users to calibrate their review depth accordingly.

**Alternatives considered:**  
- No summary, jump straight to diff — rejected; users lack context to evaluate individual items efficiently

---

### D-006 — Delta-only display for existing entities in diff

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
Entities already present in the world state show only what changed in the current session: new fields, modified fields, new relations. Entities recognized but unchanged do not appear in the diff at all.

**Reason:**  
Showing the full profile of every recognized entity on every session review buries the signal in noise. The diff communicates one thing per existing entity: what is new or different.

**Alternatives considered:**  
- Full profile with changes highlighted — rejected; too much visual noise per entity, especially in long campaigns with many established actors

---

### D-007 — New entities show full extracted profile in diff

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
Entities appearing for the first time in the world state show their complete extracted profile in the diff for user confirmation.

**Reason:**  
Complement to D-006. New entities have no existing baseline — the user needs to review and confirm the full initial record before it enters world state.

---

### D-008 — Three interaction modes: Input, Query, Exploration

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
The system exposes exactly three interaction modes: Input (feed new sessions), Query (natural language questions), and Exploration (browse world state visually).

**Reason:**  
Each mode serves a distinct mental context: contributing to the world, interrogating it, and navigating it. Keeping them separate prevents the UI from becoming a hybrid that does each thing poorly.

---

### D-009 — Exploration Mode views: timeline, entities, spaces, relations

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
Exploration Mode consists of four interconnected views: Timeline, Entities, Spaces, and Relations.

**Reason:**  
These four views map directly to the four primary domain objects users care about navigating. Together they cover the full surface of the world state without redundancy.

---

### D-010 — Exploration Mode is read-only for world state

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
No direct edits to entities, spaces, or relations are permitted from Exploration Mode. All world state mutation flows exclusively through Input Mode (session commit pipeline).

**Reason:**  
Keeping mutation in one place eliminates a second surface to maintain, a second permission model to enforce, and ambiguity about what is canonical vs. editorially added. Clean separation of read and write paths.

**Alternatives considered:**  
- Direct inline editing in Exploration — rejected; blurs the line between canonical world state and user annotations, complicates permission model

---

### D-011 — Annotations are a first-class non-canonical feature

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
Any campaign member can attach a free-text annotation to any actor, space, relation, or event. Annotations work as a comment section — non-canonical and clearly marked as player commentary, not world state. Visible to all campaign members.

**Reason:**  
Players need a way to voice observations, hypotheses, and reminders without those notes being mistaken for established world facts. A comment section provides this without touching the world state model and without requiring any GM moderation role.

**Alternatives considered:**  
- GM-only annotations — rejected; players are witnesses to the story and their observations have value
- No annotations — rejected; without them Exploration Mode is purely passive and offers no collaborative layer
- Pin/dismiss moderation by GM — rejected; unnecessary friction. A simple comment section serves the use case without additional moderation mechanics.

---

### D-012 — "Propose a change" affordance present in v1, pipeline in v2

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
Every entity, space, and relation in Exploration Mode shows a "Propose a change" affordance in v1. The affordance is visible but the approval pipeline behind it is not active until v2.

**Reason:**  
Plants the UX pattern early without requiring the infrastructure. Avoids a jarring feature addition in v2 by making the entry point familiar from day one.

---

### D-013 — v1 ships auth and role model

**Date:** 2026-04-05  
**Status:** ⚠️ Superseded by D-025 — role model expanded to include platform-level `admin`

**Decision (original):**  
v1 includes user authentication and a campaign-level role model with three roles: `gm`, `editor`, `player`.

**Reason:**  
The proposal/approval system (v2) requires identity. Building auth in v2 would mean retrofitting ownership onto every domain entity. The cost of building it in v1 is manageable; the cost of adding it later is not.

**Alternatives considered:**  
- Defer auth to v2 entirely — rejected; would require painful data migration and bake in assumptions that break with multi-user access

---

### D-014 — Session upload and diff review are GM-only by default

**Date:** 2026-04-05  
**Status:** ⚠️ Superseded by D-015 — editor role granted diff review rights

**Decision (original):**  
Only the GM role can upload session summaries and perform diff review and commit by default.

**Reason:**  
The GM is the canonical authority on the world. Uncontrolled session uploads from players could introduce conflicting or erroneous state.

---

### D-015 — Editor role: player with delegated session upload rights

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
The `editor` role is a player promoted by the GM. Editors can upload session summaries and perform diff review. Promotion is per-campaign and at the GM's discretion.

**Reason:**  
Some groups have players who write session recaps. Forcing everything through the GM creates friction for those groups. The editor role accommodates this without opening write access to all players.

---

### D-016 — Proposal/approval system: data model in v1, feature in v2

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
The data model accommodates proposals (target entity, proposed delta, author, status, votes) from day one. The UI and approval logic ship in v2.

**Reason:**  
Middle path between ignoring collaboration and over-engineering v1. Protects future v2 implementation from requiring schema migrations. Follows Martin Fowler's principle: don't let current simplicity bake in future constraints.

---

### D-017 — Proposal approval rule: ≥1 player co-sign, then GM decides

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
A player proposal requires at least one other player to co-sign before it surfaces to the GM. The GM then approves or vetoes unilaterally.

**Reason:**  
Prevents the GM from being flooded with unvetted proposals. Player co-signing acts as a lightweight quality filter. GM retains final authority over canonical world state.

---

### D-018 — GM veto is unilateral

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
The GM can reject any proposal regardless of player support, with no override mechanism.

**Reason:**  
The GM is the canonical authority on the narrative. The world state reflects their story. Player proposals are contributions, not votes.

---

### D-019 — Abandoned proposals expire

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
Proposals that receive no action within a defined TTL are automatically expired. TTL value to be defined in v2 design.

**Reason:**  
Prevents proposal backlog from accumulating indefinitely and polluting the review queue. Keeps the system clean without requiring manual GM housekeeping.

---

### D-020 — Platform minimum group size: 3

**Date:** 2026-04-05  
**Amended:** 2026-04-13  
**Status:** Active

**Decision:**  
The platform is designed for groups of at least 3 (1 GM + 2 players). Duo campaigns (1 GM + 1 player) are out of scope.

**Enforcement:** This is a **design-scope statement, not a runtime invariant in v1.** No API endpoint or DB constraint enforces a minimum member count in v1. The constraint becomes a runtime concern in v2, when the proposal co-signing rule (D-017) ships — co-signing requires at least two players to form a quorum, so the v2 proposal workflow design must include a membership count check before a proposal can be submitted. In v1, all shipped features (session ingestion, query, exploration) function correctly regardless of campaign member count.

**Reason:**  
The proposal co-signing rule (D-017) requires at least two players to function meaningfully. A duo campaign collapses the approval quorum to a single person, which undermines the social contract the system is built on. The constraint is deferred to v1 runtime enforcement because the feature it protects (proposal co-signing) does not ship until v2.

---

### D-021 — All domain entities carry owner_id from day one

**Date:** 2026-04-05  
**Amended:** 2026-04-13  
**Status:** Active

**Decision:**  
Every domain entity (Session, Actor, Space, Event, Relation, Proposal) carries an `owner_id` field in the data model from initial implementation. `owner_id` is set at creation and does not transfer.

**Semantic definition:** `owner_id` refers to the `user_id` of the campaign member who *committed* the entity — the GM or editor who performed the commit action that introduced it to world state. It is not the submitter of the session summary. In the common case (Editor submits and commits their own summary) these are the same person. When a GM reviews and commits a draft submitted by an Editor, `owner_id` on the resulting entities is the GM's `user_id`. The commit transaction sets `owner_id` from the authenticated caller of `POST .../commit` — it is never threaded forward from the submission step. Sessions track the submitter separately via `sessions.owner_id`; together these two fields provide a complete audit trail: who submitted, and who committed.

**Campaign is the explicit exception.** The `campaigns` table does not carry an `owner_id` column. Campaign ownership (the GM relationship) is already a first-class structural relationship in `campaign_members`, enforced by a partial unique index (`WHERE role = 'gm'`). The `campaigns` table carries `created_by` for the admin audit trail. Adding a redundant `owner_id` column pointing to the GM would create two sources of truth for the same fact and introduce a synchronisation obligation with no query or authorization benefit — use cases that need the GM join through `campaign_members`. Do not add `owner_id` to `campaigns`.

**Reason:**  
Avoids a costly future migration when multi-user and multi-campaign features are introduced. Follows the principle of designing for tomorrow's constraints today without over-engineering the current feature set. The Campaign carve-out avoids redundancy that would violate normalization without any offsetting benefit.

**Amendment rationale (2026-04-13):**  
The original decision listed Campaign in the scope of the `owner_id` rule without accounting for the fact that GM ownership is already modelled structurally in `campaign_members`. The amendment removes Campaign from the scope and documents the structural reason explicitly to prevent a future developer from adding the column as an apparent fix.

---

### D-022 — Monorepo structure: apps/web + apps/api

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
Blue Steel is maintained as a single monorepo with the following top-level structure:

```
blue-steel/
├── docs/
├── apps/
│   ├── web/     ← frontend
│   └── api/     ← backend
└── README.md
```

**Reason:**  
Solo development with tightly coupled frontend and backend. A monorepo eliminates cross-repo coordination overhead, keeps docs co-located with the code they describe, and presents a cleaner portfolio artifact — one repo tells the full story. The `apps/` boundary keeps frontend and backend clearly separated without the overhead of separate repositories. There is no shared code layer between `apps/web` and `apps/api` — the contract between them is the HTTP API.

**Alternatives considered:**  
- Two repos (frontend + backend) — rejected; no independent deployment or team boundary justifies the split at this stage
- Three repos (docs + frontend + backend) — rejected; standalone docs repos drift and go stale; docs belong next to the code they describe

---

### D-023 — License: MIT

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
Blue Steel is released under the MIT License.

**Reason:**  
Public portfolio project. MIT maximises visibility and removes friction for employers, collaborators, and anyone who wants to study or fork the code. No commercial sensitivity or ideological open-source goals that would warrant a more restrictive license.

**Alternatives considered:**  
- Apache 2.0 — rejected; patent clauses add complexity with no benefit at this stage
- GPL v3 — rejected; copyleft requirement creates friction, wrong signal for a portfolio project
- No license — rejected; legally prevents any use or forking; looks unintentional

---

### D-024 — Multiple campaigns, admin-only creation

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
The platform supports multiple campaigns. Only admin can create campaigns. GMs manage campaigns once created and assigned to them.

**Reason:**  
Multiple campaigns is a legitimate use case. Admin-only creation is a deliberate gate to control platform usage and database growth. A GM managing a campaign is distinct from having the privilege to create one.

**Alternatives considered:**  
- Any GM can create campaigns — rejected; removes the usage gate, makes DB growth uncontrolled
- Single campaign only — rejected; unnecessary restriction

---

### D-025 — Admin is a singleton platform-level super-user

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
The `admin` role is a singleton — one per platform instance. It is not an assignable role. Admin has full platform access: campaign creation, user management, GM assignment, and platform monitoring.

**Reason:**  
Blue Steel is a controlled-usage platform, not a self-serve SaaS. A singleton admin keeps the usage gate simple and explicit. Multiple admins would require admin management UI that adds complexity with no current benefit.

**Alternatives considered:**  
- Assignable admin role — rejected; unnecessary complexity for a controlled-usage platform
- No admin role, GM creates campaigns — rejected; removes deliberate usage gate

---

### D-026 — Onboarding flow: admin creates campaign and assigns GM

**Date:** 2026-04-05  
**Status:** Active

**Decision:**  
The platform onboarding flow is:

```
Admin creates campaign
  → Admin assigns a user as GM
    → GM invites players and promotes editors
```

Admin hands off fully after GM assignment. All campaign membership and role management below that level is the GM's responsibility.

**Reason:**  
Keeps admin responsibility minimal and well-defined. Admin is a gate, not a manager. Once a campaign is running, it should be self-sufficient under GM authority.

**Alternatives considered:**  
- Admin manages all memberships — rejected; creates a bottleneck and makes admin a permanent dependency for campaign operation

---

### D-027 — Backend stack: Java 25 + Spring Boot 4.0.3

**Date:** 2026-04-06  
**Status:** Active

**Decision:**  
The backend is built with Java 25 (LTS) and Spring Boot 4.0.3 (GA, February 2026).

**Reason:**  
Developer has 10+ years of professional Java and Spring ecosystem experience. Fluency with the stack eliminates unnecessary learning overhead on a solo project. Java 25 provides stable virtual threads, mature records, and complete pattern matching. Spring Boot 4.x aligns with Spring Framework 7 and Spring AI. Spring Boot's production-grade ecosystem (security, data, transaction management) maps directly to project requirements. Hexagonal architecture maps naturally onto Spring idioms.

**Alternatives considered:**  
- TypeScript / Node.js — rejected; developer fluency with Java is the decisive factor
- Python — rejected; stronger AI ecosystem but introduces split-language monorepo with separate toolchains and no offsetting benefit given Spring AI availability

**Risk note:**  
Spring Boot 4.x is a recent major release. Before Phase 1 development begins, verify compatibility for the following dependencies: Spring AI (`ChatClient`, `EmbeddingModel`), Testcontainers Spring Boot integration, Liquibase Spring Boot starter, and Spring Security 7. Any dependency lagging on Boot 4.x support should be flagged before the roadmap's Phase 1 start gate.

---

### D-028 — Build tool: Maven

**Date:** 2026-04-06  
**Status:** Active

**Decision:**  
Maven (pom.xml) is the build tool for `apps/api`.

**Reason:**  
Developer knows Maven and does not know Gradle. For a solo project, fluency with the build tool is not optional — dependency resolution and plugin configuration issues will arise and must be debugged without friction. Gradle offers no technical advantage for a project of this size that justifies the learning cost.

**Alternatives considered:**  
- Gradle (Kotlin DSL) — rejected; no justification for learning cost on a solo project where developer knows Maven. Incremental build performance advantages apply to large multi-module monorepos, not this project.

---

### D-029 — Database migration tool: Liquibase

**Date:** 2026-04-06  
**Status:** Active

**Decision:**  
Liquibase is the database migration tool.

**Reason:**  
Developer knows Liquibase. Built-in rollback support is a genuine advantage during active v1 schema development. Spring Boot integration is first-class and equivalent to the alternative.

**Alternatives considered:**  
- Flyway — rejected; developer knows Liquibase, Flyway's simpler mental model ("just SQL files") offers no benefit to someone already fluent with Liquibase. Flyway rollback requires manually written down scripts; Liquibase rollback is built in.

---

### D-030 — Frontend stack: React + Vite + TypeScript

**Date:** 2026-04-06  
**Amended:** 2026-05-31  
**Status:** Active

**Decision:**  
The frontend is built with React 18, Vite, TypeScript, shadcn/ui, TanStack Query (v5), Zustand (v5), React Router (v6), and React Flow (v12).

**Reason:**  
Blue Steel is an auth-gated SPA with no SEO or SSR requirements. A pure SPA is the right architectural fit. The hard frontend problems (diff review UI, graph visualization, timeline view) are component-level — they are not solved by a more opinionated framework. React Flow is named explicitly because the Relations view (D-009) is a graph visualization problem that requires a dedicated library. Zustand handles client state with minimal boilerplate. TanStack Query handles server state without Redux complexity.

**Alternatives considered:**  
- Next.js — rejected; SSR and RSC add framework-level complexity that solves no stated requirement. Hard problems live at the component level, not the framework level.
- Vue 3 + Vite — rejected; smaller ecosystem, less portfolio visibility, no technical advantage for this use case.

**Amendment rationale (2026-05-31):**  
The stack decision (pure React SPA + Vite + TanStack Query + Zustand + React Flow) is unchanged. Only the major versions advanced during scaffolding: the project actually ships **React 19.x** and **react-router-dom 7.x** (verify against `apps/web/package.json`, the authoritative source). The original "React 18 / Router v6" wording is retained above for the historical record; `ARCHITECTURE.md §4.1` and the `CLAUDE.md` files have been updated to the shipped versions.

### D-031 — Database: PostgreSQL + pgvector

**Date:** 2026-04-06  
**Status:** Active

**Decision:**  
A single PostgreSQL instance with the pgvector extension handles both the relational world state and the vector/semantic layer for Query Mode.

**Reason:**  
Polyglot persistence (dedicated vector database + relational database) introduces synchronisation complexity, a second operational concern, and a second backup strategy — none of which is justified at this scale. pgvector is production-grade and Spring AI integrates with it natively. One database, one connection pool, one failure domain.

**Alternatives considered:**  
- PostgreSQL + dedicated vector DB (Pinecone, Qdrant, Weaviate) — rejected; synchronisation complexity between two stores is real and ongoing. Dedicated vector DB would be justified at scale or with advanced retrieval requirements not present in v1. Follows Fowler's principle: don't introduce architectural complexity without a concrete, present justification.

---

### D-032 — LLM provider: Anthropic (Claude), provider-agnostic by design

**Date:** 2026-04-06  
**Status:** ⚠️ Superseded by D-093 — provider migrated to Google Gemini (the provider-agnostic port boundary this decision established is what made the migration a config-only change)

**Decision:**  
Anthropic (Claude) is the default LLM provider. Integration is provider-agnostic via Spring AI's abstraction layer. The LLM is an external actor behind a driven port. Additional providers (OpenAI, Google Gemini) are not implemented in v1. (A local-dev Ollama wiring — the `llm-ollama` profile — is added by D-088 as a configuration concern only, exactly as this decision's port design intends.)

**Reason:**  
Developer holds an active Anthropic subscription. Claude is well-suited to long-context narrative understanding and structured extraction tasks. Spring AI provides model-agnostic abstractions (`ChatClient`, `EmbeddingModel`) — swapping providers means replacing the adapter, not touching domain or application code. This is Cockburn's hexagonal pattern applied directly: the LLM is an external actor behind a port. Note: Spring AI's `VectorStore` is not used — pgvector retrieval uses native queries (D-062).

**Alternatives considered:**  
- OpenAI as default — rejected in favour of existing Anthropic subscription.
- Multi-provider free-tier rotation (Anthropic + OpenAI + Google) — rejected. Free tier rate limits are aggressive and unsuitable for production use. Rotation logic (detect exhaustion, switch provider, retry, handle partial failures) is non-trivial infrastructure that delivers zero user value. Different providers produce inconsistent structured outputs requiring per-provider prompt tuning. The real cost of running Blue Steel for a small group on Claude is negligible; the development cost of the rotation strategy is not. Follows Fowler's Speculative Generality principle — don't build for problems you don't have.
- Additional providers in v1 — rejected; deferred to v2 on concrete justification only.

---

### D-033 — OQ-2 resolved: Conflict handling — non-blocking surface (Option C)

**Date:** 2026-04-06  
**Status:** Active

**Decision:**  
When a new session extraction contradicts existing world state, the system detects the conflict and surfaces it as a warning card inside the diff review screen. The commit is not blocked. The user decides whether to accept, edit, or delete the conflicting item.

Three conflict types are distinguished:
- **Hard contradiction** — directly negates an established fact (triggers a warning)
- **Soft evolution** — updates a fact narratively (treated as a normal delta, no warning)
- **Ambiguity** — possible entity resolution issue (handled by the entity resolution step, not conflict detection)

**Reason:**  
Tabletop RPGs contain retcons, resurrections, and deliberate continuity breaks. Blocking commit (Option B) is paternalistic — the GM may intentionally contradict previous state. Passive detection (Option A) abandons the system's core value proposition. Non-blocking warnings (Option C) inform without obstructing and respect user authority, consistent with D-002.

**Alternatives considered:**  
- Option A (no conflict detection) — rejected; users reviewing 20 diff cards will not reliably cross-reference against accumulated world state. Silent contradictions degrade query quality over time.
- Option B (blocking resolution) — rejected; creates friction on legitimate retcons, high false positive risk on soft evolutions, undermines GM authority.

---

### D-034 — LLM cost governance: bounded pipeline + provider-level spend cap

**Date:** 2026-04-06  
**Amended:** 2026-05-31  
**Status:** Active

**Amendment note (2026-05-31):** The four-level cost-governance model below is unchanged. Only the provider-level spend cap moved with the provider migration: it now lives in the **Google AI Studio / Gemini console**, not the Anthropic console (D-093). The original "Anthropic console" wording in the Decision text is retained for the historical record; `ARCHITECTURE.md §6.5` already states the Gemini console as the live location.

**Decision:**  
LLM cost is controlled at four levels: (1) a hard monthly spend cap in the Anthropic console, set before the first production call; (2) token estimation before every LLM call, rejecting calls that exceed a configurable envelope; (3) pgvector similarity search scoping LLM context to relevant chunks only, preventing context growth with campaign size; (4) usage logging of every LLM call with tokens in, tokens out, estimated cost, session, user, and pipeline stage.

Each session ingestion makes at most three bounded LLM calls: (1) knowledge extraction, (2) entity resolution Stage 2 (conditional — only when extracted mentions score above the similarity floor; see D-041), and (3) conflict detection. Conflict detection context is bounded by the pgvector retrieval step. Sessions where all extracted mentions score below the resolution floor require only two LLM calls.

**Reason:**  
Cost per session is predictable and small (estimated 3–5k tokens combined for a typical summary). The provider-level spend cap is the safety net that catches anything the application-level controls miss. Usage logging makes cost observable per campaign, per session, and per pipeline stage from day one — cost surprises are detectable before they compound.

**Alternatives considered:**  
- No cost controls — rejected; LLM API costs can compound unexpectedly without visibility or limits.
- Heuristic-only conflict detection (no LLM) — considered; rejected because semantic comparison against world state facts cannot be done reliably without LLM reasoning. The pgvector bounding makes the LLM call affordable.

---

### D-035 — OQ-3 resolved: World state versioning — per-entity version history

**Date:** 2026-04-06  
**Status:** Active

**Decision:**  
World state is versioned at the entity level. Each domain entity (Actor, Space, Event, Relation) carries an append-only version history table. Every change references the session that produced it. Current state is the latest version per entity. Point-in-time state is the latest version at or before a given session.

Each version row stores both `changed_fields` (delta only, satisfying D-006) and `full_snapshot` (complete state at that version, enabling efficient point-in-time reads).

**Reason:**  
The versioning model mirrors the diff model exactly — a session commit is a set of entity version increments. History is structurally preserved at the entity level, satisfying D-001 and D-003. Current state is a straightforward read. The approach is storage-efficient (only changed entities accumulate history) and schema-simple (no event sourcing infrastructure required).

**Alternatives considered:**  
- Snapshot-per-session (full world state copy on every commit) — rejected; storage grows quadratically, snapshots are largely redundant, gives nothing that entity versioning doesn't.
- Event sourcing (append-only delta log, state derived by replay) — rejected; intellectually sound but architecturally heavy for this domain. The use case does not require audit logs at event granularity or CQRS. Fowler cautions against event sourcing unless the use case genuinely requires it.

---

### D-036 — Mutation testing: PITest via Maven plugin

**Date:** 2026-04-06  
**Status:** Active

**Decision:**  
Mutation testing is performed with PITest (PIT) via the Maven plugin. A minimum mutation score threshold is configured from day one and fails the build if not met. The threshold is set at an achievable baseline and raised deliberately — never aspirationally.

Mutation testing is scoped by build phase: domain core on every build, application layer pre-merge, full codebase nightly or on-demand.

**Reason:**  
Line coverage measures which lines were executed, not whether tests verify anything meaningful. PITest modifies bytecode and runs the test suite against each mutant — a surviving mutant is a real gap. Domain core is the highest-value target: business logic and invariants must be verified, not merely executed. Scoping by build phase keeps CI feedback fast.

**Alternatives considered:**  
- Line/branch coverage only — rejected; insufficient signal. A test that calls a method without asserting its output passes coverage without catching mutations.
- Full codebase on every build — rejected; PITest is slow at scale. Adapter and config code is lower-value for mutation testing.

---

### D-037 — Architecture boundary tests: ArchUnit

**Date:** 2026-04-06  
**Status:** Active

**Decision:**  
Hexagonal architecture layer boundaries are enforced as executable tests using ArchUnit. Rules are defined once in a dedicated `ArchitectureTest` class and run on every build. The following rules are enforced: domain has no Spring or JPA imports; driving adapters only call application ports; driven adapters are never imported by domain or application; all ports are interfaces; no Spring annotations appear on domain classes.

**Reason:**  
The most common way hexagonal architecture degrades is through small, invisible violations — a JPA annotation leaking into a domain class, a controller calling a repository directly. Code review does not catch these reliably at scale. ArchUnit makes violations impossible to merge. It is fast (bytecode analysis, no Spring context), co-located with the test suite, and runs on every build.

**Alternatives considered:**  
- Convention-only enforcement (code review) — rejected; conventions drift under deadline pressure. The boundary is too important to depend on human vigilance alone.

---

### D-038 — Package structure: domain / application / adapters / config

**Date:** 2026-04-06  
**Status:** Active

**Decision:**  
The backend uses four top-level packages: `domain`, `application`, `adapters`, and `config`. Adapters are subdivided into `adapters.in` (driving) and `adapters.out` (driven), mirroring the port naming in `application.port.in` and `application.port.out`. The previous `infrastructure` and `api` split is replaced by this structure.

**Reason:**  
`adapters.in` and `adapters.out` are hexagonal architecture terms — they name what things are, not what framework they use. REST controllers and JPA repositories are both adapters; separating them into `api` and `infrastructure` leaks Spring Boot convention into the package structure. The `in`/`out` naming is consistent end to end: ports and adapters share the same directional vocabulary. Domain stays top-level (not nested inside application) to signal its primacy and to keep ArchUnit rules clean and unambiguous.

**Alternatives considered:**  
- `infrastructure` + `api` split (Spring Boot convention) — rejected; framework naming leaking into package structure, inconsistent with hexagonal vocabulary.
- `domain` nested inside `application` — rejected; domain is the most important and most isolated layer. Top-level placement signals this. Nesting complicates ArchUnit rule expression.

---

### D-039 — Configuration classes co-located with their adapter

**Date:** 2026-04-06  
**Status:** Active

**Decision:**  
Spring `@Configuration` classes live in the package of the adapter they configure. A top-level `config/` package exists exclusively for cross-cutting configuration with no adapter home. All configuration classes are suffixed `Config`.

| Config class | Package |
|---|---|
| `WebConfig` | `adapters.in.web` |
| `PersistenceConfig` | `adapters.out.persistence` |
| `AiConfig` | `adapters.out.ai` |
| `SecurityConfig` | `adapters.in.security` |
| `ApplicationConfig` | `config` |

**Reason:**  
Configuration that belongs to an adapter should travel with that adapter. A shared `config/` package implies cohesion between unrelated concerns and obscures which config belongs to which part of the system. Co-location makes it clear: removing the JPA adapter takes `PersistenceConfig` with it. The `Config` suffix makes all configuration classes findable by name search regardless of their package location.

**Alternatives considered:**  
- Flat `config/` package for all configuration — rejected; mixes unrelated concerns, implies false cohesion, works against the hexagonal structure by obscuring adapter ownership.

---

### D-040 — OQ-C resolved: Embedding model — OpenAI text-embedding-3-small

**Date:** 2026-04-06  
**Status:** ⚠️ Superseded by D-093 — embedding model migrated to Google `gemini-embedding-001`@3072 (was OpenAI `text-embedding-3-small`@1536; per-profile dimension mechanism from D-088 retained)

**Decision:**  
The embedding model is OpenAI `text-embedding-3-small` at 1536 dimensions. Embedding calls are routed through the `EmbeddingPort` abstraction via Spring AI — the application layer is unaware of the provider.

**Reason:**  
Anthropic does not provide an embedding API; Claude models are generative only. A separate embedding provider is not a compromise — it is a structural requirement. OpenAI `text-embedding-3-small` is the industry standard for semantic retrieval: excellent quality for narrative text, negligible cost (fractions of a cent per campaign), first-class Spring AI support, and no local service dependency. The 1536-dimension schema entry in `entity_embeddings` is confirmed correct for this model.

**Alternatives considered:**  
- OpenAI `text-embedding-3-large` (3072 dimensions) — rejected; marginally better quality, 6x more expensive, 2x larger vectors with slower similarity search. Quality delta does not justify cost and storage overhead for this domain.
- Ollama local models (`nomic-embed-text`, `mxbai-embed-large`) — rejected; requires a running local service as an operational dependency, complicating deployment and making the project harder to run for others. Appropriate for experimentation, not for a portfolio project. **(Revisited by D-088:** this concern applies to *production*; Ollama embeddings are now an opt-in **local-dev** option via the `llm-ollama` profile with a per-profile vector dimension — `bge-m3`@1024 — while OpenAI@1536 remains the production default.**)**

---

### D-041 — OQ-A resolved: Entity resolution — two-stage pgvector + LLM

**Date:** 2026-04-06  
**Status:** Active

**Decision:**  
Entity resolution uses a two-stage pipeline. Stage 1: pgvector similarity search per extracted mention — mentions scoring below a minimum similarity floor are classified as NEW immediately with no LLM call. Stage 2: mentions scoring above the floor are passed to the LLM alongside their top candidates for final classification. The LLM returns one of three outcomes per mention: MATCH (attach to existing entity), NEW (create new entity record), or UNCERTAIN (surface as a dedicated diff card for mandatory user resolution).

**Reason:**  
Entity resolution spans three problem layers: name variants (string-level), semantic identity (`"the old wizard"` = Aldric), and genuine ambiguity. Embedding similarity handles the first layer efficiently and eliminates the clear-NEW cases before the LLM is involved. The LLM handles the second layer where semantic reasoning is required. Genuine ambiguity (third layer) is surfaced as UNCERTAIN rather than forced to a confident wrong answer — the user is the trust boundary (D-002). The two-stage approach bounds LLM cost: a session where most entities are clearly new makes at most a handful of LLM resolution calls, not one per extracted mention.

**Alternatives considered:**  
- Embedding similarity only (no LLM) — rejected; fails on semantic identity. `"the old wizard"` does not embed close enough to `"Aldric"` without contextual reasoning.
- LLM-only resolution — rejected; one LLM call per extracted mention is unbounded and expensive at scale.
- Forced binary match/new (no UNCERTAIN) — rejected; forces a confident wrong answer on genuinely ambiguous cases. Wrong decisions on entity identity are hard to correct once history is committed against them.

---

### D-042 — OQ-E resolved: Uncertain entity card — resolution required before commit

**Date:** 2026-04-06  
**Status:** Active

**Decision:**  
All UNCERTAIN entity resolution cards must be resolved to MATCH or NEW before the session commit is permitted. There is no defer option. The Commit button is disabled until zero UNCERTAIN cards remain. A progress indicator surfaces the count of unresolved items. The backend validates the commit payload and rejects with `422` if any UNCERTAIN entities are present.

When a user is genuinely uncertain, the correct choice is **different entity** (NEW). An incorrect split can be corrected through the proposal system in v2 (D-016).

**Reason:**  
An unresolved entity left out of a session commit creates an orphaned, unanchored record. Reconciling it later against session history that was committed without it introduces data model complexity that outweighs the UX cost of forcing a decision. A wrong but committed decision is recoverable — the proposal system exists for exactly this correction. An orphaned entity is structurally problematic. The backend 422 validation provides defence in depth against UI bypass.

**Alternatives considered:**  
- Allow defer (exclude uncertain entity from commit, resolve later) — rejected; creates orphaned records with no clean reconciliation path against already-committed session history. The complexity cost is higher than forcing a resolvable wrong decision.
- Blocking commit on all uncertain items without guidance — rejected; users need to understand why commit is blocked. Progress indicator and explicit guidance ("choose different entity if unsure") are required.

---

### D-043 — Authentication mechanism: stateless JWT; authorization via DB

**Date:** 2026-04-07
**Amended:** 2026-04-12, 2026-06-11
**Status:** Active

**Amendment note (2026-06-11):** `is_admin` does **not** bypass campaign membership for Query Mode. `QueryService` requires `resolveRole(campaignId, callerId)` to return a campaign role; an admin who is not a member of the campaign receives `403 FORBIDDEN` like any other non-member. This was always the implemented behaviour — the amendment records it explicitly, since the original text was silent on whether the `is_admin` claim grants campaign-scoped read access (it does not; `is_admin` governs platform administration only, e.g. user management).

**Decision:**
Authentication uses stateless JWTs. Tokens are issued on login, included in the `Authorization: Bearer` header on every request, and validated by Spring Security on the server without a session store. The access token carries only `user_id` and `is_admin`.

**Authentication is stateless.** Spring Security validates JWT signature and expiry with no DB call. This is the only thing "stateless" applies to.

**Authorization is not stateless.** Campaign-level role (`gm`, `editor`, `player`) is resolved at the use-case boundary via a DB read against `campaign_members` on every request that requires it. This means role changes (e.g., removing a player from a campaign) take effect on the next request — there is no stale-role window. A token blocklist is not implemented in v1; the 15-minute access token TTL limits exposure if a token is intercepted.

Token expiry and refresh token strategy: see D-059.

**Reason:**
Encoding campaign roles in the JWT (to avoid the DB read) would mean role changes don't take effect until the token expires — up to 15 minutes during which a removed player retains access. For a system where the GM controls sensitive narrative content, that window is unacceptable. The DB read at the use-case boundary is the correct authorization model. It also keeps the JWT minimal (`user_id` + `is_admin` only), which avoids token bloat as a user joins more campaigns.

The "stateless" claim in the original decision was imprecise — it conflated authentication (truly stateless) with authorization (necessarily stateful against live membership data). This amendment corrects that conflation explicitly.

**Alternatives considered:**
- JWT encodes all campaign roles — rejected; role changes don't take effect until token expiry. A removed player retains read access to sensitive campaign content for up to 15 minutes. Unacceptable.
- Server-side sessions — rejected; requires session store (Redis or DB), adds an operational dependency, complicates horizontal scaling if ever needed.
- OAuth/OIDC (external provider) — rejected; adds external dependency for a controlled-usage platform. May be revisited if the admin wants to delegate identity management.
- Opaque tokens with DB lookup on every request — rejected; the JWT + targeted DB authorization read gives the same result with less infrastructure.

---

### D-044 — Environment model: local + prod only

**Date:** 2026-04-09
**Amended:** 2026-05-31
**Status:** Superseded in part by D-115
**Supersession note (2026-12-22):** The local + PROD-only deployment model and Render/Neon PROD parenthetical are historical. Render + Neon now serve DEV and the QNAP NAS serves PROD; the no-staging decision remains.

**Amendment note (2026-05-31):** The two-environment model (local + prod, no staging) is unchanged. The prod backend host is now **Render** (not Oracle Cloud) per D-091 — read the `prod` parenthetical below as Render + Vercel + Neon.

**Decision:**
Two environments only: `local` (Docker Compose on developer machine) and `prod` (Oracle Cloud + Vercel + Neon). No staging environment.

**Reason:**
The project scope and team size do not justify consuming free-tier quota on a third environment. Local development is the pre-production validation layer. The testing strategy (unit, integration with Testcontainers, ArchUnit, PITest) provides sufficient confidence before pushing to main.

**Alternatives considered:**
- Local + Staging + Prod — rejected; doubles free-tier resource consumption for a solo/small-team project with no offsetting benefit.
- Local + Prod + branch previews — considered; Vercel provides PR preview URLs for the frontend natively at no cost. These are available but do not constitute a persistent staging environment.

---

### D-045 — Frontend hosting: Vercel free tier

**Date:** 2026-04-09
**Status:** Active

**Decision:**
The React / Vite / TypeScript frontend is deployed to Vercel on the free Hobby tier. Deployment is triggered automatically by Vercel's GitHub integration on push to `main`. PR pushes generate ephemeral preview URLs automatically.

**Reason:**
Vercel is the natural fit for Vite/React static builds. Zero configuration required. Global CDN, automatic HTTPS, branch preview URLs, and automatic production deploys are all included in the free tier. No CI deploy step is needed for the frontend — Vercel's GitHub integration handles it natively.

**Alternatives considered:**
- Netlify — rejected in favour of Vercel; both are equivalent for this use case. Vercel's DX for Vite is marginally better documented.
- GitHub Pages — rejected; no automatic deploy integration, no CDN, no PR preview URLs.

---

### D-046 — Backend hosting: Oracle Cloud Always Free ARM VM

**Date:** 2026-04-09
**Status:** Active

**Decision:**
The Spring Boot backend runs on an Oracle Cloud Always Free ARM VM (Ampere A1 Compute). The VM runs Docker. The backend container is managed via Docker Compose on the VM. Images are built for `linux/arm64` using `docker buildx` in GitHub Actions and pushed to GitHub Container Registry (ghcr.io). Deployment is: SSH into VM → `docker pull` → `docker compose up -d`.

**Reason:**
Oracle Cloud's Always Free tier is the only hosting option offering sufficient RAM (up to 24GB configurable on ARM) for a Spring Boot 4.x application at zero cost with no expiry. Spring Boot on ARM is fully supported. The self-managed Docker approach is simple and gives full control over the runtime environment.

A credit card is required at Oracle signup, but Always Free resources are never charged as long as no paid resources are provisioned. This risk is accepted.

**Alternatives considered:**
- Render free tier — rejected; 512MB RAM is marginal for Spring Boot, and the 15-minute inactivity sleep-down creates unacceptable cold-start latency for a weekly-use RPG app.
- Fly.io free tier — rejected; 256MB per VM is insufficient for Spring Boot without aggressive JVM tuning that would complicate the development setup.
- Railway — rejected; no longer has a genuine free tier (only monthly credit that expires).
- Paid tier (~$5/mo) — rejected in favour of Oracle free tier. The ops overhead of managing a VM is acceptable given the zero cost.

---

### D-047 — Database hosting: Neon free tier (PostgreSQL + pgvector)

**Date:** 2026-04-09
**Status:** Superseded for PROD by D-115
**Supersession note (2026-12-22):** The decision below remains historical. Neon is retained for DEV only; see D-115.

**Decision:**
The production PostgreSQL database runs on Neon's free tier. Neon supports the pgvector extension, which is required for the embedding and similarity search pipeline (D-041). The free tier provides 0.5GB storage and never pauses or auto-deletes.

Neon's database branching feature is available for migration testing: a branch of the prod database can be used to validate Liquibase changelogs before applying to main.

**Reason:**
Neon is the strongest free PostgreSQL option for this use case: pgvector supported, always-on (no inactivity pause), no data deletion, and database branching for safe migration testing. The 0.5GB storage limit is sufficient for v1 with a small number of campaigns and sessions; vector storage (1536-dimension embeddings) is the primary growth factor to monitor.

**Alternatives considered:**
- Supabase — rejected; free tier pauses the database after 7 days of inactivity. For a weekly RPG campaign this creates cold-start risk on session night.
- Render PostgreSQL (free) — rejected; auto-deletes the database after 90 days of inactivity. Not viable for production.
- Self-hosted PostgreSQL on Oracle VM — considered; eliminates the external dependency and storage limits. Rejected in favour of Neon for v1 because: (a) Neon separates compute and storage concerns, (b) branching enables safe migration testing, (c) the free tier is sufficient. May be revisited if storage limits are reached or Neon's free tier changes.

---

### D-048 — CI/CD: GitHub Actions with path-filtered workflows

**Date:** 2026-04-09
**Status:** Active

**Decision:**
CI/CD uses GitHub Actions with two independent workflow files, each filtered to its project path:
- `backend.yml` — triggers on `apps/api/**` changes: compile → unit + ArchUnit tests → integration tests (Testcontainers) → PIT mutation tests (domain core) → build JAR → build arm64 Docker image → push to ghcr.io → SSH deploy to Oracle VM. Steps 5–7 run on push to `main` only.
- `frontend.yml` — triggers on `apps/web/**` changes: type check → lint → Vitest unit tests → vite build. Deployment is handled natively by Vercel's GitHub integration.

Docker images are pushed to GitHub Container Registry (ghcr.io), which is included in the GitHub free plan.

**Reason:**
Path-filtered workflows avoid wasting CI minutes on unrelated changes. The two projects have independent toolchains and independent deployment targets — they should have independent pipelines. GitHub Actions free plan (2,000 min/month for private repos) is well within budget for this workload.

**Alternatives considered:**
- Single workflow for both projects — rejected; every push triggers both pipelines regardless of what changed. Wasteful and slower.
- Turborepo / Nx monorepo tooling — rejected; overkill for two independent projects with no shared code layer. Fowler's Speculative Generality — don't build for problems you don't have.

---

### D-049 — Local dev LLM strategy: mock ports by default, real APIs via profile flag

**Date:** 2026-04-09
**Status:** Active

**Decision:**
In local development, all LLM-backed ports (`NarrativeExtractionPort`, `EntityResolutionPort`, `ConflictDetectionPort`, `QueryAnsweringPort`, `EmbeddingPort`) are implemented by in-memory mock adapters that return canned responses. The `local` Spring profile activates mocks by default.

A separate `llm-real` Spring profile swaps in the real Anthropic and OpenAI adapters. Activated via `--spring.profiles.active=local,llm-real` when real pipeline testing is needed. Mock and real implementations coexist in `adapters.out.ai`. D-088 adds a third selection, the `llm-ollama` profile (real local models via Ollama, offline); mock adapters are gated `@Profile("!llm-real & !llm-ollama")` so exactly one provider set is ever active.

**Reason:**
Day-to-day development work (UI, domain logic, API endpoints, test writing) does not require real LLM calls. Mock adapters provide deterministic, fast, zero-cost feedback. The hexagonal port design makes this swap transparent — no domain code changes needed. Real APIs are available when the extraction or query pipelines need to be tested end-to-end, but this is the exception rather than the default.

**Alternatives considered:**
- Always use real APIs in dev — rejected; introduces API cost for every local run and makes the feedback loop dependent on network and provider availability.
- Always mock in dev — rejected; there must be a path to test the real pipeline locally before it reaches production. The profile flag provides this escape hatch.

---

### D-050 — Secret management: .env file on Oracle VM, never committed

**Date:** 2026-04-09
**Status:** Active

**Decision:**
Production secrets (`DATABASE_URL`, `ANTHROPIC_API_KEY`, `OPENAI_API_KEY`, `JWT_SECRET`) are stored in a `.env` file on the Oracle VM. The file is read by Docker Compose via the `env_file` directive. The `.env` file is never committed to the repository; it is listed in `.gitignore`. Rotating a secret requires SSH access to the VM and a container restart.

Vercel environment variables (API base URL, public config) are managed through the Vercel dashboard.

**Reason:**
A `.env` file on the VM is the simplest secret management approach for a self-hosted single-VM deployment. No external secret manager dependency is required at this scale. The security model is equivalent to the VM's SSH access control — the same person who can SSH into the server can read the secrets, which is acceptable for a personal/small-team project.

**Alternatives considered:**
- GitHub Actions secrets injected at deploy time — considered; more auditable (secrets never persist as files on disk), but adds complexity to the deploy script and requires the deploy workflow to reconstruct the full environment on each run. Overkill for a single-VM personal project.
- External secrets manager (HashiCorp Vault, AWS SSM) — rejected; introduces an external operational dependency and complexity that is not justified at this scale.

---

---

### D-051 — User onboarding: invitation-only model

**Date:** 2026-04-10
**Status:** Active

**Decision:**
There is no self-registration endpoint. User accounts are created exclusively via invitation. Both Admin and GM can send invitations. An invitation email is sent to the provided address containing a system-generated temporary password. The recipient logs in with that password and is required to change it on first login.

Two distinct invitation endpoints exist, one per caller context (D-064): `POST /api/v1/invitations` (admin only) creates a user account only. `POST /api/v1/campaigns/{id}/invitations` (GM only) creates a user account AND adds the user to the campaign as `player` in a single transaction.

**Reason:**
Blue Steel is a controlled-usage platform, not a public SaaS. Open registration would bypass the admin usage gate (D-024, D-025). The invitation model keeps the admin as the hard gate while giving GMs a practical path to bring players in without involving admin in every membership change.

**Alternatives considered:**
- Admin creates users manually (no email) — rejected; requires an out-of-band password delivery step for every new user, which is worse UX with no security benefit.
- Open registration with admin approval — rejected; adds an approval queue UI that over-engineers the use case. An invitation IS the approval.

---

### D-052 — Query execution model: synchronous

**Date:** 2026-04-10
**Status:** Active

**Decision:**
Query requests (`POST /api/v1/campaigns/{id}/queries`) are handled synchronously. The server holds the HTTP connection open while it runs the full pipeline (embed → pgvector retrieval → context assembly → LLM call) and returns the complete response. Target P95 latency is <5s. A configurable server-side timeout causes the server to return `504 QUERY_TIMEOUT` if the pipeline exceeds it. Streaming (SSE) is not implemented in v1.

**Reason:**
Synchronous handling is the simplest model that satisfies the stated NFR (<5s). The query pipeline makes exactly one LLM call on a bounded context — latency is predictable and unlikely to exceed the threshold for typical campaigns. Streaming adds frontend complexity (incremental rendering, partial state handling) that is not justified until the synchronous model demonstrably fails the latency target. A server-side timeout prevents connection starvation on pathological queries.

**Alternatives considered:**
- Async with polling (same model as ingestion) — rejected; adds unnecessary polling infrastructure and client-side polling logic for a fast, single-call operation.
- SSE streaming — considered and deferred to v2. Streaming delivers better perceived UX for borderline-latency responses but adds state management complexity on both ends. Start synchronous; move to streaming if needed.

---

### D-053 — Commit payload: "add" action deferred to v2

**Date:** 2026-04-10
**Status:** Active

**Decision:**
The commit payload in v1 supports three actions per extracted item: `accept`, `edit`, `delete`. The ability for users to manually introduce entities the AI missed ("add" action) is deferred to v2.

**Reason:**
The "add" action requires a distinct frontend flow (a creation form embedded in the diff review screen), a new payload shape (client-generated temporary ID, full entity body), and backend handling to distinguish user-created entities from AI-extracted ones in the same commit. The core value proposition of v1 is AI extraction + user review and correction of extracted items. Manual addition is an enhancement, not a blocker. Shipping v1 without it keeps the commit contract simple and the review UX focused.

**Alternatives considered:**
- Include "add" in v1 — considered; deprioritized after scoping review. Users who need to add missed entities in v1 can submit a corrected session summary or use the proposal system in v2.

**Status update (2026-06-16):** Delivered in v2 Phase 6 (F6.1 backend, F6.2 frontend). The deferred "add" capability shipped not as a card action but as a dedicated top-level `addedEntities` list on the commit payload (added entities have no stored-diff card, so reusing `cardDecisions` would collide with validator checks #1–3). Scope is intentionally limited to **actor** and **space**: events and relations require structured links (endpoints, involved actors, event type) the generic form cannot supply, so the backend rejects them with `422 INVALID_ADDED_ENTITY`. Because manual-add bypasses entity resolution, an added name colliding with a same-type diff card or committed entity is rejected with `422 ADDED_ENTITY_NAME_COLLISION`.

---

### D-054 — Draft session policy: single active draft per campaign, GM-discardable

**Date:** 2026-04-10
**Amended:** 2026-04-12
**Status:** Active

**Decision:**
At most one session per campaign may be in `processing` or `draft` state at any time. A new session submission is rejected with `409 ACTIVE_SESSION_EXISTS` (response includes `existingSessionId`) if another session is currently in one of those states. The GM may explicitly discard a draft session (`DELETE /api/v1/campaigns/{id}/sessions/{sid}`, GM role required, only valid when status is `draft`). Discarding sets `status = 'discarded'` and clears `diff_payload`. The session row and `narrative_blocks` record are both preserved — no physical deletion occurs. `discarded` is a terminal status; a discarded session cannot be reactivated.

**Reason:**
Allowing concurrent drafts would require conflict resolution between two uncommitted world state modifications touching the same entities. The session pipeline is designed around a linear, sequential ingestion model (D-001 — world state is cumulative). Preventing concurrent drafts enforces this linearity at the API boundary. GMs need a clean path to abandon a draft that was submitted in error without having to commit incorrect data.

**Amendment rationale (2026-04-12):**
Physical deletion of the session row was originally specified alongside preservation of the `narrative_blocks` record. This creates an FK violation: `narrative_blocks.session_id` is non-nullable and references `sessions.id`. Soft deletion (status = `discarded`) resolves the constraint without sacrificing the discard capability, and is consistent with the append-only principle of D-001 — even a discarded submission is part of the campaign's record.

**Amendment rationale (2026-04-13) — enforcement mechanism:**
The original decision specified the policy (reject with 409) but not the enforcement mechanism. Application-layer checks alone are subject to a TOCTOU race: two simultaneous submissions can both read "no active draft" before either inserts, and both succeed. The constraint is enforced at the DB level via a partial unique index:

```sql
CREATE UNIQUE INDEX sessions_one_active_per_campaign
ON sessions (campaign_id)
WHERE status IN ('processing', 'draft');
```

This makes it physically impossible for two rows with the same `campaign_id` to simultaneously hold a status in the active set. A concurrent duplicate insert fails with a unique constraint violation, which the application layer catches and converts to `409 ACTIVE_SESSION_EXISTS`. The index is defined in the Liquibase migration for the `sessions` table.

**Amendment rationale (2026-05-24) — error-code name:**
The 409 error code is `ACTIVE_SESSION_EXISTS`, not the originally-drafted `DRAFT_IN_PROGRESS`. The block fires when another session is in `processing` *or* `draft`, so "active session" describes the trigger accurately where "draft in progress" misleads. This aligns the decision with the canonical name already used by the F2.3 roadmap spec, the F2.9 frontend spec, and the `.ai/pipeline` product-owner reference. The response includes `existingSessionId` so the client can link to the blocking session.

**Alternatives considered:**
- Allow multiple concurrent drafts — rejected; would require ordering guarantees, concurrent entity resolution conflicts, and a merge step that adds significant complexity for no clear benefit.
- No discard, force commit — rejected; forces GMs to commit a session they want to abandon, permanently polluting the world state.
- Physical row deletion with nullable FK (ON DELETE SET NULL) — rejected; orphaned narrative_blocks with a null session_id lose traceability and create a second class of records with no clean query path.
- Application-layer check only (no DB index) — rejected; TOCTOU race allows two simultaneous submissions to bypass the check. DB enforcement is the correct layer for invariants that must hold absolutely.

---

### D-055 — OQ-D resolved: Pagination strategy

**Date:** 2026-04-10
**Status:** Active

**Decision:**
Two pagination strategies are used, selected by the nature of the data:

- **Offset-based pagination** (`?page=N&size=N`) for entity list endpoints (actors, spaces, events, relations, sessions). These collections are filterable, randomly accessible, and not ordered by insertion sequence in user-facing queries.
- **Keyset/cursor pagination** (`?after=<sequence_number>`) for the Timeline endpoint. The Timeline is ordered by `sequence_number` (append-only), and keyset pagination avoids page-skip anomalies as new sessions are committed between page loads.

**Reason:**
Offset pagination is simple, frontend-friendly, and correct for filterable entity lists where users jump to pages by filter criteria, not by sequential scroll. Keyset pagination is the right model for the Timeline — a strictly ordered, append-only feed where offset instability would cause events to appear or disappear between page loads as sessions are committed.

**Alternatives considered:**
- Cursor-based for everything — rejected; cursor pagination is harder to implement for filterable, randomly-accessible entity lists and offers no benefit there.
- Offset for everything — rejected; the Timeline's append-only ordered nature makes keyset pagination clearly superior. Offset skips and duplicates are especially jarring on a chronological feed.

---

### D-056 — No E2E tests; backend test pyramid top level is integration tests

**Date:** 2026-04-10
**Status:** Active

**Decision:**
There is no end-to-end test layer. The backend's highest-confidence test tier is integration tests: Spring Boot Test + Testcontainers (real PostgreSQL), full Spring context, with all LLM-backed ports mocked at the port boundary. The frontend's highest-confidence tier is component-level tests with React Testing Library.

**Reason:**
E2E tests require a full-stack environment, a test data strategy, and a reliable automation layer (Playwright or equivalent). The infrastructure and maintenance cost is not justified for a solo/small-team project where the integration test layer already exercises the full request path (HTTP → use case → domain → JPA → real DB). LLM mocking at the port boundary is consistent with the local dev strategy (D-049) and cost governance (D-034).

**Alternatives considered:**
- Playwright E2E against a test environment — rejected; requires a persistent full-stack test environment (third environment, which D-044 already rejected). Maintenance burden of E2E suites on a solo project is high relative to the confidence gain over the existing integration test layer.

---

### D-057 — Pre-Phase 1 gate: Spring Boot 4.x compatibility verification

**Date:** 2026-04-10
**Status:** Active

**Decision:**
Before writing any production code, the following dependencies must be verified as compatible with Spring Boot 4.0.3:

1. **Spring AI** — `ChatClient`, `EmbeddingModel` (pgvector retrieval uses native queries per D-062, not `VectorStore`)
2. **Testcontainers** Spring Boot integration
3. **Liquibase** Spring Boot starter
4. **Spring Security 7**

Verification means: a working proof-of-concept dependency resolution (not just version check) confirming no classpath conflicts and functional API availability. The result must be logged as a DECISIONS.md update before Phase 1 begins. Any dependency that lags must either have a confirmed roadmap date or trigger a stack reconsideration.

**Reason:**
Spring Boot 4.x is a recent major release. Spring AI in particular is an actively developing project whose API surface has changed significantly across releases. A silent incompatibility discovered mid-Phase 1 would cause costly rework. Thirty minutes of upfront verification eliminates that risk entirely. This is Martin Fowler's "known unknowns" principle: surface risks before they become blockers.

**Alternatives considered:**
- Verify as-you-go during Phase 1 — rejected; discovering a Spring AI incompatibility after building the extraction pipeline requires either downgrading Boot (breaking other dependencies) or rewriting the adapter layer. Front-loaded verification costs almost nothing.

---

---

### D-058 — OQ-6 resolved: Q&A log deferred to v2

**Date:** 2026-04-10
**Status:** Active

**Decision:**
Queries are stateless in v1 — no query history is persisted. A campaign Q&A log (history of questions asked and answers received) is a v2 feature. When shipped in v2, it will live as a history panel inside Query Mode, not as a standalone Exploration view.

**Reason:**
The core value of Query Mode in v1 is the ability to ask questions and get grounded answers. Persisting that history adds a `queries` table, a list endpoint, and a UI history component — none of which is necessary to validate the core loop. Deferring keeps v1 scope tight. The UI placement decision (history panel inside Query Mode, not a 5th Exploration view) is recorded now so the v2 design starts with a resolved anchor.

**Alternatives considered:**
- Ship Q&A log in v1 — rejected; adds schema and UI scope without changing the core value proposition. The marginal UX benefit does not justify the added complexity in v1.
- 5th Exploration view — considered for v2 design; rejected in favour of a history panel inside Query Mode. Query history is contextually tied to the act of querying, not to browsing world state.

---

### D-059 — OQ-B resolved: JWT — HS256, 15-minute access token, rotating refresh tokens

**Date:** 2026-04-10
**Status:** Active

**Decision:**
- **Algorithm:** HS256 (HMAC-SHA256, symmetric). The signing secret is stored in `.env` alongside the other production secrets (D-050).
- **Access token TTL:** 15 minutes. Short-lived; limits blast radius if a token is intercepted.
- **Refresh token TTL:** 30 days. Aligns with the weekly play cadence — users should not be forced to re-login between sessions.
- **Rotation strategy:** Rotating refresh tokens with family-based reuse detection. Each refresh call issues a new token and invalidates the previous one. If an already-used token from a family is presented, the entire family is revoked (indicates token theft). Refresh tokens are stored server-side as a hash in a `refresh_tokens` table.

**Refresh token schema:**
```
refresh_tokens
  id UUID PK
  user_id UUID FK → users.id
  token_hash TEXT NOT NULL     ← SHA-256 of the raw token; raw token never stored
  family_id UUID NOT NULL      ← groups a login session's rotation chain
  expires_at TIMESTAMP NOT NULL
  used_at TIMESTAMP            ← nullable; set when this token is exchanged for a new one
  created_at TIMESTAMP
```

Reuse detection: if a token with `used_at IS NOT NULL` is presented, all tokens sharing the same `family_id` are immediately revoked and the user must re-authenticate.

Logout (`POST /api/v1/auth/logout`) marks the current refresh token's family as fully revoked.

**Reason:**
HS256 is the natural fit for a single-server deployment — no key infrastructure, no key rotation ceremony, secret lives in `.env` with everything else. 15-minute access tokens are the industry standard for short-lived credentials; they limit exposure without user-visible impact because the refresh flow is transparent. 30-day refresh TTL matches the use case: a group playing weekly should stay logged in between sessions without friction. Rotating refresh tokens with reuse detection provide meaningful theft detection at low implementation cost — a compromised token is detectable and self-healing on next legitimate use.

**Alternatives considered:**
- RS256 — rejected; asymmetric signing is justified when multiple independent services verify tokens. A single Spring Boot monolith has no such requirement.
- 1-hour or 24-hour access tokens — considered; rejected in favour of 15 minutes because the refresh rotation is transparent and the shorter TTL costs nothing in UX.
- Static (non-rotating) refresh tokens — rejected; a stolen refresh token would be valid for 30 days with no detection mechanism. Rotation adds minimal complexity and catches theft.
- No refresh tokens — rejected; a 15-minute TTL without refresh would force re-login mid-session, which is unacceptable UX during an active RPG session night.

---

### D-060 — Auth implementation: self-implemented on Spring Security; email outsourced

**Date:** 2026-04-10
**Status:** Active

**Decision:**
Authentication and user management are self-implemented on top of Spring Security and a JWT library (`nimbus-jose-jwt`, already a Spring Security transitive dependency). No external auth service (Clerk, Auth0) is used.

Email delivery (invitation emails, future password reset) is outsourced to Brevo (free tier, no custom domain required) behind a dedicated `EmailPort` in the application layer. The provider is an adapter detail — the domain never references it.

**Reason:**
The "don't roll your own auth" principle applies to cryptographic primitives, not to wiring established components together. Spring Security handles the filter chain and JWT validation. The token signing uses `nimbus-jose-jwt` (same library Spring uses internally). Our code contributes the refresh token rotation logic (~100–150 lines) and the invitation flow — neither involves custom cryptography.

External auth services (Clerk, Auth0) were evaluated and rejected for this project:
- This is a controlled-usage platform with a handful of users, not a self-serve SaaS. The primary value these services deliver (scaling user management to thousands of signups) is irrelevant here.
- Self-implementing auth behind a port is a more meaningful portfolio demonstration than delegating to a third-party SDK.
- The `EmailPort` abstraction isolates the one genuinely painful self-hosting concern (reliable email delivery) without adding vendor lock-in at the auth layer.

Email delivery is the one concern deliberately outsourced — reliable email delivery from cloud hosts is blocked at the network level (SMTP ports 25/465/587 are typically blocked). A transactional email HTTP API behind a port is the correct boundary.

**Alternatives considered:**
- Clerk — rejected; designed for self-serve SaaS, adds hard vendor dependency, obscures auth implementation in a portfolio context.
- Auth0 — rejected; same reasons. Free tier limits (7,500 MAU) are irrelevant at this scale but the integration complexity is not.
- Spring Authorization Server — rejected; OAuth2/OIDC infrastructure is designed for multi-service token delegation scenarios. A single Spring Boot monolith serving one SPA has no such requirement.
- Self-hosted SMTP / direct Gmail SMTP — rejected; cloud hosting providers (including Render) block outbound SMTP ports at the network level. `EmailPort` keeps the provider swappable without forcing a specific choice.

---

### D-061 — Campaign creation atomically assigns the initial GM

**Date:** 2026-04-12
**Status:** Active

**Decision:**
`POST /api/v1/campaigns` requires a `gmUserId` field in the request body. Campaign creation and GM assignment are a single atomic operation: the campaign row and the `campaign_members` row (`role = 'gm'`) are inserted in the same transaction. `gmUserId` is required — the request is rejected with `422` if omitted or if the referenced user does not exist. A campaign can never exist in a GM-less state.

**Reason:**
`POST /api/v1/campaigns/{id}/members` requires `gm` role to execute. If campaign creation and GM assignment were separate steps, there would be no way for admin to assign the first GM — the campaign would exist in a GM-less state with no actor able to invoke the membership endpoint. Atomic assignment at creation time eliminates this chicken-and-egg problem and enforces the invariant that every campaign always has a GM.

This is the direct implementation of D-026 (onboarding flow: admin creates campaign and assigns GM) as a single API call, which is also the more natural UX — admin thinks of campaign creation and GM assignment as one act.

**Alternatives considered:**
- Separate admin-only `PATCH /api/v1/campaigns/{id}/gm` endpoint — rejected; allows a transient GM-less state between campaign creation and GM assignment, which the system has no defined behavior for. Adds an endpoint that exists solely to work around a sequencing problem rather than solving it structurally.

---

### D-064 — Two invitation endpoints: platform-level (admin) and campaign-scoped (GM)

**Date:** 2026-04-12
**Status:** Active

**Decision:**
Invitation functionality is split across two endpoints with distinct scopes and behavior:

- `POST /api/v1/invitations` — admin only. Creates a platform user account with a temporary password. No campaign assignment.
- `POST /api/v1/campaigns/{id}/invitations` — GM only. Creates a platform user account AND adds the user to the campaign as `player` in a single transaction.

**Reason:**
The original single `POST /api/v1/invitations` endpoint had context-dependent behavior: admin callers created a user only; GM callers created a user and added them to a campaign. This violates Bloch's principle of minimal surface and clear contracts — a caller cannot predict the side effect from the endpoint alone. Splitting by scope makes the behavior self-evident from the URL: `/invitations` is platform-level, `/campaigns/{id}/invitations` is campaign-scoped. Each endpoint does exactly one thing with no hidden branching.

**Alternatives considered:**
- Single endpoint with bifurcated behavior inferred from caller role — rejected; violates Bloch's "no surprises" principle. Implicit behavior differences in a shared endpoint are a maintenance and documentation burden.
- Single endpoint with an explicit `campaign_id` parameter — rejected; makes campaign assignment optional in the same endpoint, which still creates the same branching problem with a more visible seam.

---

### D-062 — pgvector retrieval uses native queries; Spring AI `VectorStore` not used

**Date:** 2026-04-12
**Status:** Active

**Decision:**
Spring AI is used exclusively for `ChatClient` (text generation) and `EmbeddingModel` (vector generation). Spring AI's `VectorStore` abstraction is not used. All pgvector similarity searches are implemented as native PostgreSQL queries via Spring Data JPA (`@Query` with native SQL) or `JdbcTemplate`.

**Reason:**
Spring AI's `VectorStore` interface provides a generic flat similarity search (`similaritySearch(query, topK)`). The retrieval queries in Blue Steel are domain-specific and cannot be expressed through this interface:

- Entity resolution (§6.3): similarity search scoped by `campaign_id` and `entity_type`, returning entity version IDs for LLM resolution.
- Query mode context retrieval (§6.4): similarity search joining through `entity_versions → sessions`, scoped by campaign, with version-aware point-in-time semantics.

These are relational queries that happen to involve a vector similarity operator (`<=>`). Writing them as native SQL gives full control over query shape, index usage, and join conditions. Using `VectorStore` would require bypassing the abstraction for every non-trivial query, creating an inconsistent mix of abstraction and raw SQL with no benefit from the abstraction layer.

The `EmbeddingPort` abstraction (application layer) still isolates embedding generation from the domain. Swapping the embedding provider (OpenAI → other) means replacing the `EmbeddingModel` adapter only — retrieval queries are unaffected because they operate on stored vectors, not on the provider.

**Alternatives considered:**
- Spring AI `VectorStore` for all retrieval — rejected; interface is too generic to express campaign-scoped, version-aware, entity-type-filtered similarity queries. Would require raw SQL fallback for every non-trivial case, defeating the purpose of the abstraction.
- Spring AI `VectorStore` for simple cases + raw SQL for complex — rejected; two inconsistent retrieval paths with no clear boundary rule. Harder to test, harder to reason about.

---

### D-063 — Embedding generation is asynchronous post-commit

**Date:** 2026-04-12
**Status:** Active

**Decision:**
The commit endpoint (`POST .../commit`) writes world state synchronously and returns `200` immediately. Embedding generation for committed entity versions is triggered asynchronously after the commit transaction completes, using Spring `@Async` or an `ApplicationEvent`. Embeddings are inserted into `entity_embeddings` as they complete. Entity versions without a corresponding `entity_embeddings` row are excluded from Query Mode context retrieval until their embeddings are present.

**Reason:**
Synchronous embedding generation during commit has two problems. First, latency: a session with many new entities requires one OpenAI API call per entity version, each taking ~100ms — the commit endpoint would block for several seconds proportional to session size. Second, failure surface: if embedding generation fails partway through, world state has already been written but `entity_embeddings` is partially populated. Rolling back a committed session to recover from an embedding API error is disproportionate. Async generation decouples the commit correctness boundary (world state write) from the eventual consistency concern (embeddings available for retrieval). The lag between commit and query availability is typically a few seconds — acceptable given that users are unlikely to query immediately after committing a session.

No external queue infrastructure is required. Spring's `@Async` mechanism (or an `ApplicationEvent` fired after transaction commit) is sufficient for the expected load.

**Alternatives considered:**
- Synchronous commit with blocking embedding generation — rejected; unacceptable latency for sessions with many entities, and partial failure creates a data consistency problem with no clean recovery path.
- Async with two-phase session status (`embeddings_ready` flag) — considered; adds UI state and a polling/notification concern with marginal benefit. The brief unavailability of newly committed entities in Query Mode does not require a visible user-facing status. Deferred as a potential v2 enhancement if the lag proves noticeable in practice.
- External queue (Redis, SQS) — rejected; introduces operational infrastructure with no benefit at this scale. Spring `@Async` is sufficient.

---

### D-065 — Commit message format: Conventional Commits

**Date:** 2026-04-12
**Status:** Active

**Decision:**
All commits follow the [Conventional Commits](https://www.conventionalcommits.org/) specification. Format: `type(scope): description`.

Allowed types: `feat`, `fix`, `refactor`, `test`, `chore`, `docs`, `ci`.

Allowed scopes: `api` (backend), `web` (frontend), `db` (Liquibase migrations), `ci` (GitHub Actions), `docs` (documentation files).

Breaking changes use a `BREAKING CHANGE:` footer. Commit body is optional and explains *why*, not *what*.

**Reason:**
Conventional Commits produces a machine-readable history that enables automated changelog generation (CHANGELOG.md will be generated from commits once Phase 1 begins). The type + scope prefix makes it immediately clear which layer a change touches without reading the diff. This is especially useful in a monorepo where `api` and `web` changes are interleaved in a single history.

**Alternatives considered:**
- Imperative sentence only (no prefix) — rejected; readable but not machine-parseable, loses the layer signal that scopes provide in a two-project monorepo.
- GitHub-style with issue reference — rejected; this project is driven by ROADMAP.md phases, not a GitHub issue queue. Issue refs add noise without adding value in this workflow.

---

### D-066 — Branch naming: type/short-description

**Date:** 2026-04-12
**Status:** Active

**Decision:**
Branch names follow the pattern `type/short-description` in kebab-case, using the same type prefixes as D-065 (`feat`, `fix`, `refactor`, `test`, `chore`, `docs`, `ci`).

Examples: `feat/session-ingestion`, `fix/jwt-refresh-rotation`, `chore/liquibase-baseline`.

**Reason:**
Mirrors the Conventional Commits type vocabulary (D-065), so the branch and its commits are self-consistent. GitHub's branch list groups by prefix, making all `feat/` branches visually adjacent. Kebab-case is the most portable branch naming convention across Git tooling.

**Alternatives considered:**
- Flat short-description only — rejected; loses the type signal, making the branch list harder to scan in the GitHub UI.
- `username/short-description` — rejected; on a solo project, user prefixes add no useful signal and clutter every branch reference.

---

---

### D-067 — Frontend form library: React Hook Form

**Date:** 2026-04-12
**Status:** Active

**Decision:**
React Hook Form (v7) is the standard form library for all forms in `apps/web`. Forms are built using shadcn/ui's `Form`, `FormField`, `FormItem`, `FormLabel`, `FormControl`, and `FormMessage` primitives, which are designed to compose directly with React Hook Form. Client-side validation errors and API-returned validation errors (`400` responses with `field` in the error envelope) are both surfaced through `useForm`'s `setError` mechanism.

**Reason:**
shadcn/ui's `Form` component is built on top of React Hook Form — it is the path of least resistance and eliminates any impedance between the component library and the form state layer. React Hook Form's uncontrolled-by-default model minimises re-renders on large forms like the diff commit payload. Its TypeScript support is first-class.

**Alternatives considered:**
- Formik — rejected; more verbose, heavier, less idiomatic with shadcn/ui, and less popular in the current React ecosystem.
- Native controlled components only — rejected; fine for single-field forms but becomes unmanageable for multi-field forms with validation and server error mapping.

---

### D-068 — Frontend package manager: npm

**Date:** 2026-04-12
**Status:** Active

**Decision:**
`npm` is the package manager for `apps/web`. `package-lock.json` is committed. No pnpm or yarn workspaces.

**Reason:**
npm ships with Node and requires zero setup. For a single-frontend project with no shared package layer (D-022), pnpm's strict dependency isolation and workspace features offer no benefit that justifies a non-default toolchain for contributors.

**Alternatives considered:**
- pnpm — rejected; faster installs and stricter hoisting are genuine advantages in large monorepos with shared packages. This project has no shared packages (D-022), so the tradeoff is all cost and no benefit.

---

### D-069 — Session `sequence_number` assigned at commit, nullable until then

**Date:** 2026-04-13  
**Status:** Active

**Decision:**  
`sessions.sequence_number` is assigned at commit time, not at submission time. The column is nullable in the DB schema. It is populated — as the next integer in the campaign's committed session sequence — atomically within the commit transaction. Sessions in `pending`, `processing`, `draft`, `failed`, or `discarded` states carry a null `sequence_number`.

The assignment rule is: `sequence_number = MAX(sequence_number) + 1` across all `committed` sessions for the same `campaign_id`, evaluated inside the commit transaction.

`sequence_number` is never exposed to clients on non-committed sessions. The status polling endpoint (§7.6, Step 2) and the draft diff endpoint do not include it in their response payloads. It appears in responses only once status = `committed`.

**Reason:**  
Assigning at submission would permanently consume a number for every failed or discarded session, producing visible gaps in the timeline sequence (sessions 1, 2, 4 — session 3 was discarded). Users would have no explanation for these gaps, and queries against `sequence_number` ranges would silently miss nothing but look wrong. Assigning at commit means the timeline is always a contiguous, gap-free sequence of committed sessions — which is the only sequence that has narrative meaning. Failed and discarded sessions are record-keeping artifacts, not narrative events, and should not occupy positions in the story sequence.

**Constraints this imposes on the implementation:**
- `sequence_number` must be defined as `INTEGER NULL` in the Liquibase migration (not `NOT NULL`).
- The `UNIQUE (campaign_id, sequence_number)` constraint applies only to non-null values — which is PostgreSQL's default behavior for unique constraints (nulls are not considered duplicates).
- The commit use case is responsible for computing and writing `sequence_number` atomically. No other code path sets it.
- No query, sort, or filter on `sequence_number` is valid for non-committed sessions.

**Alternatives considered:**  
- Assign at submission — rejected; failed and discarded sessions permanently consume sequence positions, producing unexplained gaps in the timeline sequence visible to users.
- Assign a `display_number` separately from `sequence_number` — rejected; introduces two numbering concepts with no benefit over a single number assigned at the only point it is meaningful.

---

### D-070 — Self-service password reset not implemented in v1

**Date:** 2026-04-13  
**Status:** Active

**Decision:**  
There is no self-service "forgot password" flow in v1. No `POST /api/v1/auth/password-reset` endpoint is provided. The only password change path for an authenticated user is `PATCH /api/v1/users/me/password`.

If a user loses access to their account, the recovery path is: admin re-invites the user via `POST /api/v1/invitations`, which issues a new temporary password to their email address. The user's existing account and campaign memberships are preserved — the invitation endpoint handles the case where the email already has an account by reissuing credentials only.

**Reason:**  
Blue Steel is an invitation-only platform with a small, known user base. A self-service password reset flow requires a time-limited, single-use token, a dedicated email template, a reset endpoint, and first-login redirect logic. The recovery path via admin re-invitation already satisfies the need at this scale without additional infrastructure. D-060 identified email delivery as the one externally-managed concern — this decision keeps that contract minimal in v1.

**Alternatives considered:**  
- Self-service reset via `EmailPort` — considered; the `EmailPort` abstraction makes this straightforward to add. Deferred because it adds endpoint, token lifecycle, and email template scope that is not justified by the expected frequency of password loss on a small controlled-access platform. Can be added in v2 if the user base grows or admin-mediated recovery proves operationally burdensome.

---

### D-071 — Java code style: Spotless + google-java-format

**Date:** 2026-04-13  
**Status:** Active

**Decision:**  
The backend uses the [Spotless Maven plugin](https://github.com/diffplug/spotless) with `google-java-format` to enforce a canonical Java code style. Spotless runs as part of `mvn verify` and fails the build on any formatting violation. The formatter is applied via `mvn spotless:apply` before committing. No custom style file is maintained — `google-java-format` is the canonical source of truth.

**Reason:**  
A solo portfolio project benefits from zero-configuration style enforcement: no style file to write, no rule debates, no drift. `google-java-format` is opinionated and non-negotiable, which is a feature — formatting decisions never require thought. Spotless integrates cleanly with the Maven lifecycle and can be wired into the CI `backend.yml` workflow as a pre-test check. This approach aligns with Martin (clean code, remove subjective bikeshedding) by eliminating style as a decision surface entirely.

**Alternatives considered:**  
- Checkstyle + config file — more granular control, but requires maintaining a style configuration. Adds a file to own and decisions to make. Not justified for a solo build.
- No formatter — rejected; inconsistent style in a portfolio project signals lack of discipline. Automated enforcement costs nothing once configured.

---

### D-072 — Structured logging: logstash-logback-encoder; MDC fields for LLM calls

**Date:** 2026-04-13  
**Status:** Active

**Decision:**  
The backend uses `logstash-logback-encoder` for structured JSON logging in production. Configuration lives in `logback-spring.xml` with profile-conditional appenders:

- **`local` profile:** human-readable pattern — `%d{HH:mm:ss} [%-5level] %logger{36} - %msg%n`
- **All other environments (prod):** JSON appender via `LogstashEncoder`, one JSON object per log line

MDC (Mapped Diagnostic Context) carries `session_id` and `user_id` for the duration of each request. These fields appear automatically on every log line within that request's scope. LLM call log lines at INFO additionally emit the following structured fields: `stage` (pipeline stage: `intake`, `extraction`, `resolution`, `commit`, `query`), `tokens_in` (int), `tokens_out` (int), `cost_usd` (decimal string).

**Reason:**  
`logstash-logback-encoder` is the de facto standard for structured JSON logging in the Spring Boot ecosystem. It adds one dependency and zero Logback API changes — the application code uses SLF4J as normal. MDC-based propagation of `session_id` and `user_id` means every log line within a request is automatically correlated without passing these values through every method. The cost visibility requirement (D-041 context: usage logging) is satisfied by the `cost_usd` field on every LLM call log line, enabling per-session and per-stage cost analysis from raw logs.

**Alternatives considered:**  
- Spring Boot 3.x native structured logging (`logging.structured.format=logstash`) — available in Boot 3.4+; not yet verified for Boot 4.x compatibility. `logstash-logback-encoder` is the established path and is known to work. Revisit in v2 if Boot 4.x native structured logging reaches parity.
- OpenTelemetry logging — premature for a solo portfolio project. No observability stack is in scope (no staging environment, D-044).

---

### D-073 — Admin bootstrap: `ApplicationReadyEvent` startup listener seeded from env vars

**Date:** 2026-04-14  
**Status:** Active

**Decision:**  
The singleton admin user is seeded on application startup via a Spring `@EventListener(ApplicationReadyEvent.class)` bean. It reads `ADMIN_EMAIL` and `ADMIN_PASSWORD` from environment variables, hashes the password with BCrypt, and inserts the admin user if and only if no user with `is_admin = TRUE` already exists. The listener is idempotent: subsequent restarts are no-ops. Both `ADMIN_EMAIL` and `ADMIN_PASSWORD` are required env vars; missing values fail startup with a clear error message.

**Reason:**  
The admin user must exist before any invitation can be sent or any campaign created. An `ApplicationReadyEvent` listener is the standard Spring Boot mechanism for startup side effects: it runs after the full context — including Liquibase migrations — is ready, ensuring the schema exists before the insert. Idempotency is essential: the listener must never fail on a redeployment where the admin already exists. Seeding from env vars keeps secrets out of the codebase (D-050) and makes the bootstrap reproducible without a manual step.

**Constraints this imposes on the implementation:**  
- Both `ADMIN_EMAIL` and `ADMIN_PASSWORD` must be declared in `.env.example`.
- The application layer enforces the singleton invariant before inserting: if `users WHERE is_admin = TRUE` exists, the listener logs "Admin already exists — skipping bootstrap" and returns without error.
- The DB-level partial unique index on `users WHERE is_admin = TRUE` (§5.1) is the second enforcement layer.
- The admin user has `force_password_change = FALSE` (D-077): the bootstrap password is intentionally set by the operator, not a temporary value.

**Alternatives considered:**  
- CLI command / seed script — rejected; requires a separate manual step that is easy to forget and cannot be automated in CI. A startup listener requires zero operator action.
- First-request bootstrap (lazy) — rejected; the first request to create a campaign would fail if the admin doesn't exist. Eager bootstrap on startup gives a clear error at deploy time, not at runtime.

---

### D-074 — Stuck-processing session recovery: startup transition + scheduled TTL check

**Date:** 2026-04-14  
**Status:** Active

**Decision:**  
Sessions can become permanently stuck in `processing` state if the JVM is restarted while the async pipeline is in flight. Two mechanisms address this:

1. **Startup recovery:** the same `ApplicationReadyEvent` listener (D-073) queries for all sessions with `status = 'processing'` at startup and bulk-transitions them to `failed` with `failure_reason = 'PIPELINE_INTERRUPTED'`. This handles crash-recovery.

2. **Scheduled TTL check:** a `@Scheduled` task runs every 5 minutes and transitions any session in `processing` for longer than `blue-steel.ingestion.processing-timeout-minutes` (default: 10 minutes, evaluated against `updated_at`) to `failed` with `failure_reason = 'PIPELINE_TIMEOUT'`. This handles silent hangs where the JVM is alive but the async task is blocked.

Both transitions are non-destructive: the `narrative_blocks` record is preserved. The user can re-submit the summary.

**Reason:**  
Without recovery, a server restart during ingestion leaves the campaign permanently blocked (D-054: at most one active session per campaign). A user would have no recourse — the 409 block cannot be cleared without an admin intervention that is not exposed in the API. The startup recovery eliminates the most common failure mode (deploy during ingestion). The scheduled check handles less common but equally blocking scenarios (LLM provider timeout, network partition). Both mechanisms are cheap to implement and critical for operational reliability.

**Constraints this imposes on the implementation:**  
- `blue-steel.ingestion.processing-timeout-minutes` must be declared in `application.yml` with default `10` and in `.env.example`.
- The scheduled task must be in an `adapters.in` or `application.service` class — not domain code.
- Both recovery paths must update `sessions.updated_at` and log at WARN with `session_id`.
- The `@Scheduled` task must be activated in all profiles including `local` (stuck sessions are not test-environment-specific).

**Alternatives considered:**  
- Manual admin endpoint to un-stick sessions — considered as a complement; not included in v1 because the automatic recovery covers the primary failure modes. Can be added as an ops endpoint in v2 if needed.
- Retry stuck sessions instead of failing them — rejected; partial retry is complex, and the user's review of the diff would see results from a different pipeline run than the original. Failing cleanly and requiring re-submission is simpler and safer.

---

### D-075 — `EmailPort` activation: `email-real` Spring profile, independent of `llm-real`

**Date:** 2026-04-14  
**Status:** Active

**Decision:**  
The real `EmailPort` adapter is activated by a dedicated `email-real` Spring profile, separate from `llm-real`. The mock `EmailPort` adapter (which logs email content to the console) is active on the `local` profile by default. Activating `email-real` in addition to `local` and/or `llm-real` enables real email delivery without affecting LLM behavior.

Profile combinations:
- `local` — all adapters mocked; no external calls
- `local,llm-real` — real LLM calls; email still mocked
- `local,email-real` — real email; LLM still mocked
- `local,llm-real,email-real` — all real (closest to prod behavior)

**Reason:**  
A developer testing the extraction pipeline in local dev does not want to send real emails. Conversely, a developer testing the invitation flow does not need real LLM calls. Coupling both behind a single profile forces developers to choose between incurring LLM cost when testing email, or forgoing email testing when validating the pipeline. Separate profiles give fine-grained control. This follows D-049's principle of safe defaults (local profile = all mocked) extended to the email channel.

**Constraints this imposes on the implementation:**  
- `BREVO_API_KEY` must be in `.env.example` with a comment indicating it is only required with `email-real` profile.
- `BrevoEmailAdapter` is the real provider: calls `POST https://api.brevo.com/v3/smtp/email` via `RestClient` over HTTPS. Sender address (`admin.email`) must be verified in the Brevo dashboard. Free tier (9,000 emails/month) requires no custom domain.
- The `MockEmailAdapter` must log the full `EmailMessage` (recipient, subject, body) at INFO level so developers can verify invitation flows locally.

**Alternatives considered:**  
- `@ConditionalOnProperty(name = "blue-steel.email.mock")` — more granular but introduces a new config key. Profiles are already the established pattern in this codebase (D-049). Consistency wins.
- Include email in `llm-real` profile — rejected; conflates two independent concerns. See reasoning above.

---

### D-076 — DiffPayload and CommitPayload are formalized JSON contracts in ARCHITECTURE.md §7.6

**Date:** 2026-04-14  
**Status:** Active

**Decision:**  
`DiffPayload` (returned by `GET .../diff`, stored in `sessions.diff_payload` JSONB) and `CommitPayload` (submitted to `POST .../commit`) are formalized as canonical JSON schemas in ARCHITECTURE.md §7.6. These schemas are the authoritative source for both the backend Java records and the frontend TypeScript types. Any change to either schema requires a simultaneous update to both the Java record and the TypeScript type — enforced as a review convention (D-077).

The field names use `camelCase` for JSON keys, consistent with the existing API convention (the implemented auth/user/invitation DTOs are camelCase — e.g. `accessToken`, `forcePasswordChange`; no global Jackson naming strategy is configured). The backend records are plain Java records whose field names serialize as-is; no `@JsonProperty` casing overrides are needed.

**Amendment (2026-05-24):** This decision originally specified `snake_case`, claiming consistency with the existing API convention. That premise was incorrect — every implemented DTO (F1.5/F1.6/F1.9) is camelCase and no `PropertyNamingStrategies.SNAKE_CASE` config exists. The schemas in ARCHITECTURE.md §7.6 (and the snake_case keys formerly shown in §7.8/§7.10) were corrected to camelCase to match the implemented convention. Database column names remain `snake_case` (a separate, unaffected concern).

**Reason:**  
`DiffPayload` is a triple-boundary contract: (1) the backend serializes it, (2) it is persisted as JSONB in PostgreSQL, and (3) the frontend deserializes it. Schema drift at any of these three points produces bugs that are hard to detect because the JSONB column accepts any valid JSON and JPA maps it as a String. Without a formal, canonical definition, the backend and frontend are likely to diverge silently. Formalizing the schema in ARCHITECTURE.md makes it a first-class architectural artifact, not an implicit assumption.

**Constraints this imposes on the implementation:**  
- Backend: `DiffPayload` and `CommitPayload` are Java Records in `com.bluesteel.application.model` (not in the adapter layer). They have zero framework imports. Jackson serialization is handled by the adapter.
- Frontend: `DiffPayload` and `CommitPayload` TypeScript types in `apps/web/src/types/sessions.ts` must mirror the schema field-for-field.
- JSONB round-trip: any change to the schema requires a Liquibase migration if the shape changes in a way that makes existing stored `diff_payload` values unreadable. For v1 (no committed sessions in production yet), this is not a practical concern but must be in the review checklist for v2.

**Alternatives considered:**  
- OpenAPI code generation — deferred to v2 (D-030). Not justified for v1 given the small number of shared types.
- Separate schema file (`.json` schema) — over-engineering for v1. A clearly formatted section in ARCHITECTURE.md with explicit JSON examples serves the same purpose.

---

### D-077 — Invitation model: no invitations table; temporary password + `force_password_change` flag

**Date:** 2026-04-14  
**Status:** Active

**Decision:**  
User accounts are created directly by invitation endpoints — there is no separate `invitations` table. When an invitation is sent:
1. A cryptographically random temporary password is generated (not stored; only its BCrypt hash is stored in `users.password_hash`).
2. The password is emailed to the recipient via `EmailPort`.
3. The `users.force_password_change` column is set to `TRUE`.

The recipient logs in with the temporary password, which succeeds and returns a JWT. The login response includes `"force_password_change": true`. The frontend redirects to the change-password screen. `PATCH /api/v1/users/me/password` clears `force_password_change` on success.

**For re-invitation** (D-070 recovery path): calling `POST /api/v1/invitations` with an existing email generates a new temporary password, hashes it, updates `users.password_hash`, sets `force_password_change = TRUE`, and sends a new email. The user's account, campaign memberships, and world state data are unchanged.

**Reason:**  
An `invitations` table requires token lifecycle management (expiry, reuse detection, claimed state) that duplicates the pattern already in place for refresh tokens — without the additional security benefit. The temporary password approach is simpler: the email IS the "token" delivery channel; logging in with the temp password IS the acceptance event; the forced password change IS the acknowledgment. This is the pattern described in ARCHITECTURE.md §7.7 and is consistent with how many small, controlled-access platforms handle onboarding.

**Constraints this imposes on the implementation:**  
- `users` table requires a `force_password_change BOOLEAN NOT NULL DEFAULT FALSE` column (Liquibase changeset `0002_create_users`).
- The temporary password is generated with `SecureRandom`, minimum 16 characters, alphanumeric + symbols. It is NEVER logged or stored in raw form.
- The login response (`POST /api/v1/auth/login`) must include `"force_password_change": true|false` in the `data` object so the frontend can gate the redirect.
- `PATCH /api/v1/users/me/password` requires the authenticated user's current password as confirmation before setting the new one. On success, sets `force_password_change = FALSE`.
- `force_password_change = FALSE` for the bootstrapped admin (D-073): the operator sets the admin password intentionally via env var.

**Alternatives considered:**  
- Token-based invitation accept flow (separate `invitations` table with `token_hash`, `expires_at`, `accepted_at`) — considered; provides better audit trail and token expiry. Rejected for v1 in favour of simplicity. The `users.force_password_change` flag provides the essential first-login enforcement. Token-based flow can be introduced in v2 if the audit trail becomes important.
- Send a magic link (one-time login URL) — rejected; requires token storage and expiry enforcement, which is the complexity we are avoiding.

---

---

### D-078 — Domain constructors enforce non-blank invariants; adapter Bean Validation is first line, not sole gatekeeper

**Date:** 2026-04-14  
**Status:** Active

**Decision:**  
Domain constructors for all entities that carry required `String` fields (e.g., `NarrativeBlock.rawSummaryText`, `Actor.name`, `Space.name`, `Event.description`) must reject null or blank values with an unchecked `DomainException`. The adapter's `@NotBlank` Bean Validation annotation is a convenience and the first line of defence, but the domain is the authoritative enforcer.

**Reason:**  
If adapters are bypassed — internal call paths, test harnesses, future CLI adapters, or mappers receiving data from the DB — the domain must still protect itself. A blank `rawSummaryText` passes the token budget check (zero tokens) and reaches the extraction pipeline, producing meaningless LLM results. A blank Actor `name` passed to `EntityContext` degrades LLM extraction and resolution output with no error signal. Under Cockburn's hexagonal model, the domain is independent of all external actors, including the adapter's validation layer. "Make invalid states unrepresentable" (Martin).

**Scope:**
- `NarrativeBlock`: non-blank `rawSummaryText`
- `Actor`, `Space`, `Event`, `Relation`: non-blank primary identifier (`name` or equivalent)
- `RefreshToken.consume()`: non-expired at invocation time (see D-059, auth skill)
- `Actor.applyVersion()`: `versionNumber` must be strictly greater than current max (D-001)

**Alternatives considered:**  
- Rely solely on `@NotBlank` Bean Validation at the adapter level — rejected; does not protect against internal paths, test fixtures with raw SQL data, or mapper errors after persistence reads.

---

### D-079 — CommitPayload: `matchedEntityId` validated at adapter (non-null) and application (campaign ownership)

**Date:** 2026-04-14  
**Status:** Active

**Decision:**  
When `uncertainResolutions[*].resolution = MATCH`, the `matchedEntityId` field is validated at two tiers:

1. **Adapter (Bean Validation):** Cross-field constraint — `matchedEntityId` must be non-null when `resolution = MATCH`. Returns `400` if violated.
2. **Application (`CommitService`):** `matchedEntityId` must reference an entity that exists within the same `campaign_id` as the session being committed. Returns `422 INVALID_ENTITY_REFERENCE` if not found.

**Reason:**  
Without the campaign ownership check, a client (malicious or buggy) could submit a `matchedEntityId` from a different campaign, causing a cross-campaign entity merge — a data integrity violation. This is an IDOR-adjacent pattern: the adapter cannot enforce ownership (it has no DB access), so the application service is the correct enforcement tier for the ownership check. The null check is a format constraint that belongs at the adapter level.

**Alternatives considered:**  
- Rely on DB foreign key only — rejected; a mismatched entity from another campaign passes the FK check (the entity exists), and the merge would succeed silently. The FK does not enforce `campaign_id` scope.

---

### D-080 — CommitPayload completeness: explicit decision required for every diff card

**Date:** 2026-04-14  
**Status:** Active

**Decision:**  
The `cardDecisions` array in the CommitPayload must contain an explicit entry for every `DiffCard` in the stored `diff_payload`. A missing decision for any non-UNCERTAIN card is rejected with `422 INCOMPLETE_CARD_DECISIONS`. There is no implicit accept for omitted cards.

UNCERTAIN cards are covered by `uncertainResolutions`, not `cardDecisions`. Conflict cards are covered by `acknowledgedConflicts`. The completeness check applies only to `cardDecisions` vs. non-UNCERTAIN `DiffCard` entries.

**Reason:**  
Implicit accept creates an ambiguous failure mode: a network error dropping half the payload is indistinguishable from a deliberate decision to accept all unmentioned cards. Requiring explicit decisions makes the commit payload self-describing and auditable. Every card decision is on the record. This is consistent with D-002 (no auto-commit) — the user must explicitly sign off on every extraction item, not just the contentious ones.

**Alternatives considered:**  
- Missing decision = implicit accept — rejected; ambiguous on partial payload delivery; inconsistent with D-002's principle that no extraction enters world state without explicit user confirmation.

---

### D-081 — CommitPayload validation owned by `CommitService`; `DiffPayload` / `CommitPayload` remain application-layer types

**Date:** 2026-04-14  
**Status:** Active

**Decision:**  
Validation of the commit payload against the stored `diff_payload` is owned entirely by `CommitService` in the application layer. `DiffPayload` and `CommitPayload` remain Java Records in `com.bluesteel.application.model` (per D-076). The `Session` domain aggregate does not receive or validate the commit payload — it only receives the result of a validated commit (status transition + cleared `diff_payload`).

The validation boundary is documented explicitly: `CommitService` is the authoritative gatekeeper. This is enforced with a mandatory unit test suite that proves all validation preconditions are checked before `session.commit()` is ever invoked.

**Reason:**  
Promoting `DiffPayload` and `CommitPayload` to the domain layer would require moving the canonical JSON contract types (D-076) into `com.bluesteel.domain`, coupling the domain to a schema that is inherently application/transport-level (JSONB persistence + HTTP response shape). The domain aggregate's invariants are about state transitions, version history append-only behaviour, and field-level constraints — not about validating structured application payloads. Keeping the types in `application.model` and making `CommitService` the authoritative validator satisfies the defence-in-depth requirement without polluting the domain model with transport concerns.

**Mitigation for single-point-of-validation risk:**  
A mandatory set of unit tests in `test/application/` must prove `CommitService` performs all validation checks (UNCERTAIN completeness, conflict acknowledgment, card completeness, cardId existence, matchedEntityId non-null and campaign-owned) before calling any world-state write method. Any future alternative commit path must implement the same checks or delegate to the same validation logic.

**Alternatives considered:**  
- Session aggregate validates commit payload — rejected; requires domain types for `DiffPayload` / `CommitPayload`, coupling the domain to a transport/persistence contract. The domain invariant (write-once history, valid state transitions) does not require the domain to parse structured application payloads.

---

---

### D-082 — Modals forbidden — all contextual interactions use Focused Overlays

**Date:** 2026-05-14
**Status:** Active

**Decision:**
Traditional viewport-centred modals (`Dialog`, `AlertDialog`) are prohibited across the entire frontend. Any interaction that would conventionally use a modal — UNCERTAIN card resolution, annotation creation, entity detail expansion, confirmation prompts — uses a **Focused Overlay** instead: the originating element elevates in place with a backdrop-blur behind it; focus remains anchored to the original DOM position. See `skills/ux-focused-overlay/SKILL.md` and `docs/UX_CONSTITUTION.md §4`.

**Reason:**
Viewport-centred modals interrupt spatial context: the user loses the relationship between the triggering element and the action. Focused Overlays preserve that context — the element expands in place, making the action feel like an extension of the element rather than an interruption of the flow. This reduces cognitive load and aligns with the "Less is More" design principle.

**Alternatives considered:**
- Standard modals — rejected; breaks spatial context and creates visual discontinuity.
- Drawer / sheet panels — may be considered for multi-step flows in v2, but anchored overlays are the default.

---

### D-083 — Toast notifications forbidden — system feedback uses InlineBanner

**Date:** 2026-05-14
**Status:** Active

**Decision:**
Toast notifications (floating, timed, dismissable overlays appearing at viewport corners) are prohibited. System feedback — form submission results, commit success/failure, API errors — is delivered via `InlineBanner` components that push content naturally within the layout above the section they describe. See `skills/ux-inline-feedback/SKILL.md` and `docs/UX_CONSTITUTION.md §5`.

**Reason:**
Toasts appear outside the user's current focus area and disappear before users with slower reading speeds or assistive technologies can consume them. Inline banners are spatially associated with the action that caused them, are persistent (errors never auto-clear), and participate naturally in the document flow without z-index conflicts.

**Alternatives considered:**
- Toast library (sonner, react-hot-toast) — rejected; violates contextual clarity principle and accessibility requirements.
- Status bars at page top — rejected; too distant from the triggering action.

---

### D-084 — 8pt grid system with 4pt micro-spacing

**Date:** 2026-05-14
**Status:** Active

**Decision:**
All layout spacing is based on an 8pt grid (8px base unit) with 4pt (4px) for micro-spacing. Only multiples of 4px are permitted: `p-1` (4px), `p-2` (8px), `p-3` (12px), `p-4` (16px), `p-6` (24px), `p-8` (32px). Non-grid values (`p-3.5`, `gap-2.5`) are forbidden. See `docs/UX_CONSTITUTION.md §1`.

**Reason:**
A consistent grid eliminates arbitrary spacing decisions, creates visual rhythm, and ensures components align predictably across views. The 8pt grid is the Material Design 3 standard and maps cleanly to Tailwind's default spacing scale.

---

### D-085 — Progressive density by interaction context

**Date:** 2026-05-14
**Status:** Active

**Decision:**
UI density varies by interaction context. Low density (`p-6`/`p-8` containers, `p-6` page padding) is used for Input Mode, Settings, and Onboarding screens where the user is making considered decisions. High density (`p-2` list items, `p-4` containers) is used for Exploration Mode views and Timelines where information throughput is the priority. Query Mode uses medium density. See `docs/UX_CONSTITUTION.md §1`.

**Reason:**
One-size-fits-all density forces a compromise: low density wastes space in data-heavy views; high density is fatiguing for forms and decision-making contexts. Matching density to cognitive context reduces friction.

---

### D-086 — Mandatory skeleton loading states; spinners forbidden in primary content areas

**Date:** 2026-05-14
**Status:** Active

**Decision:**
Every data-fetching component in a primary content area renders a skeleton loading state (Tailwind `animate-pulse` blocks) rather than a spinner. Skeleton dimensions are derived from the TypeScript DTO that the component renders, ensuring zero layout shift when data arrives. Spinners (`<Loader2 className="animate-spin" />`) are only permitted inside buttons to indicate a submit-in-progress state. See `skills/ux-skeleton-crafting/SKILL.md` and `docs/UX_CONSTITUTION.md §5`.

**Reason:**
Spinners cause layout shift (the spinner height rarely matches the content height) and provide no structural information about what is loading. Skeletons preserve the spatial structure of the page, reducing perceived load time and preventing disorienting layout jumps when data arrives.

---

### D-087 — UX_CONSTITUTION.md is the frontend design authority

**Date:** 2026-05-14
**Status:** Active

**Decision:**
`docs/UX_CONSTITUTION.md` is the single source of truth for all frontend visual and interaction decisions. Every AI agent and developer must read it before touching any UI component. It supersedes any implicit design assumption or shadcn/ui default when they conflict. The four UX skill files (`ux-focused-overlay`, `ux-inline-feedback`, `ux-navigation-logic`, `ux-skeleton-crafting`) implement the patterns defined in the constitution.

**Reason:**
Without a written design authority, visual decisions are made ad-hoc per component. This produces inconsistent spacing, mismatched elevation levels, and interaction patterns that vary by feature. The constitution makes the design system enforceable and explicit — especially important for an AI-agent-driven development workflow where each agent otherwise starts from its own priors.

---

### D-088 — Local LLM option via Ollama (`llm-ollama` profile) + configurable embedding dimension

**Date:** 2026-05-24
**Status:** Active

**Decision:**
A third LLM provider wiring is added for local development: the `llm-ollama` Spring profile runs the entire ingestion + Query Mode pipeline against local models served by Ollama — fully offline, no API keys, zero cost. It is layered on `local` like `llm-real` (e.g. `--spring.profiles.active=local,llm-ollama`).

Provider selection follows a three-way profile convention; the Spring AI adapters are provider-neutral (`SpringAi*`) and the active `ChatModel`/`EmbeddingModel` beans are chosen per profile in `AiConfig`:
- mock adapters → `@Profile("!llm-real & !llm-ollama")` (default in dev; off whenever a real provider is selected; off in prod)
- real Spring AI adapters → `@Profile("llm-real | llm-ollama")`
- `llm-real` → Anthropic `ChatClient` + OpenAI embeddings; `llm-ollama` → Ollama chat + Ollama embeddings

All models are env-overridable properties (no hard-coding), so adopting a new Ollama model is a config change, never a code change: `OLLAMA_BASE_URL` (`spring.ai.ollama.base-url`, default `http://localhost:11434`), `OLLAMA_CHAT_MODEL` (`spring.ai.ollama.chat.options.model`, default `qwen2.5:7b`), `OLLAMA_EMBEDDING_MODEL` (`spring.ai.ollama.embedding.options.model`, default `bge-m3`).

The embedding dimension becomes a per-profile Liquibase parameter: the `entity_embeddings.embedding` column is `vector(${embeddingDimension})`, set by `spring.liquibase.parameters.embeddingDimension` (`EMBEDDING_DIMENSION`, default 1536). Prod/`llm-real` stays OpenAI@1536; `llm-ollama` defaults to 1024 (bge-m3). Liquibase checksums the changeset *text* (the placeholder), not the resolved SQL, so the append-only history (DB-02) is intact; prod always resolves to 1536.

**Coupling rule:** the embedding model and dimension are a pair. Changing `OLLAMA_EMBEDDING_MODEL` to a model of a different dimension requires updating `EMBEDDING_DIMENSION` and recreating the local DB (`docker compose down -v`) — a pgvector column's dimension is fixed at create time. The chat model has no such constraint. Embeddings from different models occupy different vector spaces and are never cross-comparable, so a single database must use exactly one embedding model; a local Ollama DB is its own island, never mixed with a prod (OpenAI) DB.

**Reason:**
Lets the project be run, demoed, and developed end-to-end with real extraction and real semantic Query Mode at zero cost, with no external dependency or network — valuable for offline work and for anyone running the project without API keys. The hexagonal port design (D-032) makes this a configuration concern: no domain, application, or adapter code changes — only a new Spring AI starter, a profile config file, and profile-selected model beans. This revisits the embedding portion of D-040 (which rejected Ollama on operational-dependency grounds): that concern applies to *production*, not to an opt-in local profile, and OpenAI@1536 remains the production default.

**Caveat:**
Local chat models (7–8B) are weaker than Claude at the strict structured-JSON output (`ChatClient.entity(...)`) the extraction/resolution/conflict stages require, so local extraction may hit the `EXTRACTION_FAILED` path more often. Embedding generation and Query Mode retrieval are robust locally. The chat model is tunable via `OLLAMA_CHAT_MODEL` to trade speed for reliability.

**Alternatives considered:**
- Text generation via Ollama but embeddings still OpenAI/mock — rejected; the goal is real semantic Query Mode locally, which requires real local embeddings stored in pgvector.
- Force a 1536-dimension local embedding model to reuse the existing column — rejected; same-dimension vectors from different models are still not comparable, so reusing the column buys nothing and needlessly constrains model choice. A per-profile dimension is cleaner.
- Reverse D-040 outright for production — rejected; OpenAI@1536 stayed the production default at the time. Ollama is a local-dev option only. (Update: D-093 later migrated production to Google Gemini `gemini-embedding-001`@3072 — `llm-real` now wires Gemini, not Anthropic+OpenAI. The per-profile-dimension mechanism this decision introduced is unchanged.)

Cross-refs: D-032 (provider-agnostic by design), D-040 (embedding model), D-049 (mock vs real profiles), D-062 (native pgvector).

---

### D-089 — World-state commit write uses native SQL, not JPA

**Date:** 2026-05-24
**Status:** Active

**Decision:**
The world-state write performed at commit (`CommitService` → `WorldStatePort` → `WorldStateAdapter`, F2.8) is implemented with native `JdbcTemplate` SQL, **not** JPA entities/repositories. A single `WorldStateAdapter` writes across the four head/version table-pairs (`actors`/`actor_versions`, `spaces`/`space_versions`, `events`/`event_versions`, `relations`/`relation_versions`), selecting the target pair from a **whitelisted** `entity_type` enum (never string-interpolated caller input). The new `version_number` is computed `COALESCE(MAX(version_number),0)+1` per head inside the commit `@Transactional`; `changed_fields`/`full_snapshot` are bound as `?::jsonb`.

This refines DB-01 ("JPA for standard CRUD; native SQL for all pgvector queries") at one boundary: the world-state *write* is native even though it is not a pgvector query.

**Reason:**
- The write is **insert-only append** (D-001/D-003: version history is never updated or deleted; head rows are inserted once). JPA's core value — dirty checking, entity lifecycle, lazy loading, relationship graphs — is wasted on insert-only tables.
- The four entity types are **structurally identical** head/version pairs differing only by table name. JPA cannot collapse four separate tables into one entity, so it forces ~8 near-duplicate `@Entity` classes plus repositories; native models the runtime `entity_type` routing in one whitelist.
- **Read/write consistency:** the read path over these same tables is already native (`EntitySimilaritySearchAdapter`, F2.5.2, joins `*_versions`/heads in a pgvector distance query). A native write keeps one mental model for this table family. The existing `SessionRecoveryAdapter` establishes the `@Lazy JdbcTemplate` precedent.

**Scope boundary (so this is not over-applied):**
- pgvector tables (`entity_embeddings`) stay native per **D-062** (read F2.5.2; write F2.8.6).
- The world-state head/version write is native per this decision.
- **All other CRUD stays JPA per DB-01** (`User`, `Session`, `NarrativeBlock`, `RefreshToken`, campaign membership, etc.).
- The choice is documented in `WorldStateAdapter`'s class Javadoc (cites D-089).

**Alternatives considered:**
- JPA entities + repositories (the literal DB-01 / original F2.8-prose reading) — rejected; ~8 near-duplicate entities for four identical table-pairs, JPA lifecycle machinery wasted on append-only inserts, and a mixed JPA-write/native-read model on one table family. The only wins (convention-literalism, persistence-layer uniformity) do not outweigh the file-count and consistency costs.

Cross-refs: D-001/D-003 (append-only versioning), D-062 (native pgvector), D-069 (sequence_number at commit), DB-01 (apps/api/CLAUDE.md §7).

---

### D-090 — Versioning: Semantic Versioning via annotated Git tags on `main` (repo-wide, pre-1.0)

**Date:** 2026-05-29 (refined 2026-06-07)
**Status:** Active

**Decision:**
Releases follow [Semantic Versioning](https://semver.org) (`MAJOR.MINOR.PATCH`) and are marked by **annotated** Git tags named `vMAJOR.MINOR.PATCH` (e.g. `v0.1.0`).

- **Repo-wide, single version line.** The monorepo (D-022) is versioned as one product: a tag marks a milestone for the whole repository, not per-package. Both `apps/web/package.json` (+ its lockfile) and the backend `apps/api/pom.xml` `<version>` carry the **same** version string, equal to the latest `vMAJOR.MINOR.PATCH` tag, and are bumped **together** in one version-bump commit. There is intentionally **no** `web-v*` / `api-v*` split. *(2026-06-07: supersedes the earlier rule that `pom.xml` stayed at `-SNAPSHOT` and only `package.json` carried the number — that split caused the two files to drift out of sync.)*
- **No `-SNAPSHOT` suffix.** The backend version is a plain SemVer string, not `X.Y.Z-SNAPSHOT`. The repo never publishes its own artifact to a Maven repository (D-044: local + prod only; the JAR is built by `spring-boot:repackage`), so SNAPSHOT semantics add nothing and would only break the single-string lockstep with `package.json`.
- **Tags live on `main` only.** A version is tagged on the `main` commit *after* the work has merged (tag the merge/merge-base commit on `main`). Feature branches may carry the version bump, but are **never** tagged — a tag must be permanently reachable from `main`.
- **Annotated, not lightweight.** Tags are created with `git tag -a` and a message summarizing the milestone (what shipped), so the tag carries author, date, and notes.
- **Pre-1.0 semantics.** While `0.x`, the product is pre-release: the public surface is unstable and a `MINOR` bump may include breaking changes. `0.x` minors track ROADMAP phase milestones in **completion order** (build order per D-094, *not* phase number): `0.1.0` = Phase 1 (frontend foundation: auth, campaigns, app-shell, branding), `0.2.0` = Phase 2 (Session Ingestion + 2.5 hardening), `0.3.0` = Phase 4 (Exploration Mode), `0.4.0` = Phase 3 (Query Mode, built last). `1.0.0` is reserved for when the v1 feature set — Input (ingestion), Query, and Exploration modes — is functionally complete.
- **Commits** continue to follow Conventional Commits (D-065); a version bump is a `chore` commit. SemVer governs the release tag, Conventional Commits govern individual commits — they are complementary, not the same scheme.

**Reason:**
There was no prior versioning or tagging convention (the repo had zero tags). SemVer + annotated tags is the conventional, low-ceremony choice and gives immutable, reviewable milestone markers. A single repo-wide version keeps things simple given that web and api ship together as one product and there is no independent release cadence (D-044: only local + prod). Restricting tags to `main` avoids tags that point at commits which may be rebased, squashed, or abandoned before merge. Pre-1.0 honestly communicates that the core interaction modes are still being built.

**Alternatives considered:**
- **Per-package tags (`web-vX`, `api-vX`).** Rejected for now — added ceremony with no benefit while the two apps are released together; can be revisited if their release cadences ever diverge.
- **Lightweight tags.** Rejected — annotated tags carry author/date/message and are Git's recommended form for releases.
- **Tagging the feature branch at the milestone.** Rejected — a tag must be reachable from `main`; tagging pre-merge points at a commit that the merge (squash/rebase) may discard. The branch carries the version bump; `main` carries the tag.

Cross-refs: D-022 (monorepo structure), D-044 (environments: local + prod only), D-065 (Conventional Commits), D-066 (branch naming); ROADMAP.md (phase milestones).

---

### D-091 — Backend hosting: Render free tier (web service, amd64)

**Date:** 2026-05-30
**Status:** Superseded for PROD by D-114
**Supersedes:** D-046
**Supersession note (2026-12-22):** The decision below remains historical. Render is retained for DEV only; see D-115.

**Decision:**
Spring Boot API is deployed as a Docker web service on Render's free tier (amd64), pulling the image pushed to GHCR by CI. Render is triggered via a deploy hook webhook after each successful image push to `main`.

**Reason:**
Oracle Cloud Always Free ARM (D-046) is perpetually "out of capacity" and cannot be provisioned. Render's free tier is genuinely available, requires no credit card, supports Docker image deployment from GHCR, auto-provisions HTTPS, and integrates cleanly with the existing GitHub Actions pipeline — one `curl` to a deploy hook replaces the SSH deploy step. The accepted trade-off is a 15-min sleep / ~1-min cold start on first request after inactivity, which is acceptable for a weekly tabletop RPG session tool.

**Alternatives considered:**
- Oracle Cloud Always Free ARM (D-046) — original plan; rejected due to persistent capacity unavailability across all regions
- Koyeb free tier — 512 MB RAM, uncertain CPU allocation (reported as 0.1–1 vCPU); Docker support confirmed but CPU limits create Spring Boot startup risk; Render preferred for clearer operational guarantees
- Google Cloud Run always-free tier — generous request quota but requires a billing account (credit card on file); rejected to stay fully cost-free
- Fly.io — removed free allowances for new accounts in late 2024; requires card and charges ~$2–5/month for minimum viable VM
- Railway — $5/month credit only; expires and is not a permanent free tier

---

### D-092 — Secret management: Render dashboard env vars + GitHub Actions secrets

**Date:** 2026-05-30
**Status:** Superseded for PROD by D-114
**Supersedes:** D-050
**Supersession note (2026-12-22):** The decision below remains historical for PROD. Render dashboard variables remain the DEV approach; this decision does not prescribe PROD secret storage.

**Decision:**
Runtime secrets (`DATABASE_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `GEMINI_API_KEY`, `BREVO_API_KEY`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `CORS_ALLOWED_ORIGIN`) are stored in the Render dashboard (Service → Environment → Environment Variables). CI-only secrets (`RENDER_DEPLOY_HOOK_URL`, `RENDER_SERVICE_URL`) are stored as GitHub Actions repository secrets. No `.env` file on any server; no secrets committed.

**Reason:**
Replaces the Oracle VM `.env` file approach from D-050. Render containers are ephemeral — there is no VM to SSH into and no persistent filesystem to write an env file to. The Render dashboard provides encrypted secret storage with equivalent security guarantees, and secrets are injected as environment variables at container start. GitHub Actions secrets continue to hold CI-specific values (deploy hook URL, health check base URL). The "never committed" invariant from D-050 is preserved unchanged.

**Alternatives considered:**
- `.env` file on Render — Render containers are ephemeral; env files cannot be managed via SSH. Dashboard env vars are the canonical, supported approach.

---

### D-093 — LLM provider migrated to Google AI Studio (Gemini)

**Date:** 2026-05-30
**Status:** Active
**Supersedes:** D-032 (Anthropic generation), D-040 (OpenAI embeddings)

**Decision:**
A single LLM provider — Google Gemini via Google AI Studio — now serves both text generation and embeddings, integrated through Spring AI's `spring-ai-starter-model-google-genai` starter under one `GEMINI_API_KEY`. The `llm-real` profile (previously Anthropic + OpenAI) is repurposed to wire Gemini: `gemini-2.5-flash` for generation (`ChatClient`) and `gemini-embedding-001` at **3072** dimensions for embeddings (`EmbeddingModel`). Both model names are env-overridable (`GEMINI_CHAT_MODEL`, `GEMINI_EMBEDDING_MODEL`), and the pgvector column dimension follows via `EMBEDDING_DIMENSION` (default 3072). The Anthropic + OpenAI starters and the `ANTHROPIC_API_KEY` / `OPENAI_API_KEY` variables are removed. The `local` (mock) and `llm-ollama` (offline, `bge-m3`@1024) profiles are unchanged. The hexagonal design is untouched — provider-neutral `SpringAi*` adapters, profile-selected beans in `AiConfig`, native pgvector retrieval (D-062).

**Reason:**
Centralises the whole LLM stack on one free-tier provider with a single key, keeping the hobby infrastructure 100% free while retaining a large (1M-token) context window suited to long-running campaigns. Gemini exposes both generative and embedding models under one key, removing the second (OpenAI) provider that D-040 required only because Anthropic has no embedding API. By D-032's port design this is a configuration concern: only the Spring AI starter, profile properties, and model beans change — no domain, application, or adapter-logic changes. `gemini-embedding-001` uses Matryoshka representation learning; its native 3072-dimension output is chosen for maximum retrieval quality.

**Alternatives considered:**
- Keep Anthropic + OpenAI — rejected; two paid providers and two keys, against the zero-cost single-provider goal.
- Raw Google Gen AI Java SDK (`com.google.genai`) instead of Spring AI — rejected; bypasses the `ChatClient` / `EmbeddingModel` ports the codebase is built on (D-032, D-062), forcing a rewrite for no benefit.
- `gemini-1.5-flash` / `text-embedding-004` (as originally proposed) — rejected; both are retired/deprecated as of 2026 (Gemini 1.5 returns 404; `text-embedding-004` deprecated 2026-01-14). Current equivalents `gemini-2.5-flash` + `gemini-embedding-001` are used, and model names are env-overridable so future bumps (e.g. a Gemini 3 flash) are config-only.
- Embedding at 768 / 1536 dims — rejected; 3072 (native) chosen for best quality. Dimension stays per-profile (Ollama `bge-m3`@1024, D-088); changing it requires recreating the vector column.

**Cross-refs:** D-032 (provider boundary, superseded), D-040 (embedding model, superseded), D-062 (native pgvector), D-088 (Ollama local + per-profile dimension), D-034 (cost governance).

---

### D-094 — Exploration Mode (Phase 4) built before Query Mode (Phase 3)

**Date:** 2026-06-02
**Status:** Active

**Decision:**
v1 build order is resequenced: after the session-history view (F2.13), **Phase 4 (Exploration Mode) is implemented before Phase 3 (Query Mode)**. Task IDs are left unchanged — Query stays `F3.x`, Exploration stays `F4.x`; only the build sequence differs from the numeric order, recorded as a directive in ROADMAP.md. Within Exploration, the data-foundation umbrellas F4.6 (event links) and F4.3 (relation endpoints) precede the F4.7 cross-link profiles.

**Reason:**
Exploration is read-only over already-committed world state: it adds no per-request LLM cost, has lower latency risk than the synchronous Query pipeline (D-052), and renders the extracted actors/spaces/events/relations visually — surfacing extraction-quality problems before effort is spent on grounded answers. Renumbering was rejected to avoid churning the two already-committed decompositions and their cross-references; the pipeline keys off task IDs, not file order.

**Cross-refs:** D-009 (four exploration views), D-052 (synchronous query), D-055 (pagination).

---

### D-095 — Relations and events carry structured entity links

**Date:** 2026-06-02
**Status:** Active

**Decision:**
World-state relations gain real graph endpoints (`source_entity_id/type`, `target_entity_id/type` on `relations`, migration 0023) and events gain a structured location + participant set (`events.space_id` and the `event_involved_actors` join table, migration 0024). The ingestion pipeline is extended end-to-end to populate them: extraction emits `ExtractedRelation` (source/target mentions) and `ExtractedEvent` (space + involved-actor mentions); at commit those mentions are resolved best-effort by name-match within the campaign to committed/existing entity IDs and persisted (null/empty when unresolved). Both migrations are append-only and the new columns are nullable for back-compat. Implemented as F4.3 (relations) and F4.6 (events); consumed by the Relations graph (F4.3) and profile cross-links (F4.7).

**Reason:**
The Relations graph (D-030) and the PRD §6.3 "living record" profile cross-links — "connected actors", "events that occurred here", "events involving this actor" — require structured links between entities. Originally relations and events were extracted as freeform `ExtractedMention(name, description, rawText)` with all type-specific data in `full_snapshot` JSONB, which cannot reliably express graph edges or entity-to-event references. Structuring the links at the schema + extraction + commit layers is the smallest change that makes the graph edges and profile cross-links trustworthy. Name-match resolution is best-effort by design; unresolved endpoints are left null rather than guessed.

**Alternatives considered:**
- Best-effort derivation from `full_snapshot` text at read time — rejected; unreliable (mislinks/misses) and pushes parsing into every read.
- Relation-as-node graph (no endpoints) — rejected; less faithful to "relations as edges" (D-009, D-030).
- Defer to v2 — rejected; the user opted to ship a faithful graph and rich profiles in v1.

**Cross-refs:** D-009 (four views), D-030 (relations graph), D-021/D-035 (world-state entity invariants/versioning), D-089 (native-SQL world-state writes).

---

### D-096 — Query Mode app-level rate limit + daily cost cap

**Date:** 2026-06-02
**Status:** Active

**Decision:**
`POST /api/v1/campaigns/{id}/queries` is guarded by two app-level limits in addition to the provider spend cap (D-034): a per-user/per-campaign request rate limit (sliding window, config `query.rate-limit.*`) returning `429 QUERY_RATE_LIMITED`, and a daily LLM cost cap (config `query.cost-cap.daily-usd`, accounted from the LOG-01 cost logging) returning `429`/`503 QUERY_COST_CAP`. Implemented as F3.5.

**Reason:**
Every Query is a live, billable LLM call. Provider-level spend governance (D-034) caps the total bill but does not stop a single user from exhausting the budget or degrading service for others; an app-level per-principal limit and a daily cap give early, attributable backpressure and protect both cost and availability for a free-tier hobby deployment.

**Cross-refs:** D-052 (synchronous query), D-034 (provider cost governance), LOG-01 (LLM cost logging).

---

### D-097 — Event type is extracted during ingestion and persisted as `events.event_type`

**Date:** 2026-06-06
**Status:** Active

**Decision:**
The Timeline's `eventType` (F4.2) is sourced by extracting an event type during ingestion and persisting it as a new nullable `events.event_type` column (migration 0024). Extraction emits `ExtractedEvent.eventType` (a one-or-two-word label, mock + real adapters); at commit it is carried through `EntityWriteCommand` and written to the column; the Timeline read adapter projects and filters on `events.event_type` (not JSONB). The existing F4.2 frontend type badge + `eventType` filter are kept unchanged. Implemented as F4.6.6.

**Reason:**
`eventType` shipped in the F4.2 read model, DTO, controller filter, and frontend (badge + filter), but nothing in the pipeline produced it — so on real committed data the badge and filter were permanently empty (a dangling field). F4.6.6 required resolving it one way or the other. Extracting + persisting it completes the already-shipped UI rather than tearing it out, and a dedicated column is consistent with F4.6's move of event data from `full_snapshot` JSONB to relational storage (so the Timeline reads no JSONB). The type is a best-effort LLM label and is nullable when the extractor cannot determine it.

**Alternatives considered:**
- Drop the `eventType` field, badge, and filter end-to-end — rejected; removes a useful, already-built Timeline affordance.
- Keep `eventType` in `full_snapshot` JSONB — rejected; inconsistent with F4.6.5 re-pointing the Timeline off the snapshot, and leaves a JSONB read on the hot path.

**Cross-refs:** D-095 (relations/events carry structured links), D-009 (four views), D-055 (Timeline keyset pagination).

---

### D-098 — Roadmap tracking split into `docs/roadmap/` — per-version files + index

**Date:** 2026-06-12
**Status:** Active

**Decision:**
`docs/ROADMAP.md` (4,700+ lines, fully ✅ after v1 shipped) is replaced by a `docs/roadmap/` folder: `README.md` (index, canonical status legend, tracking conventions, active-roadmap pointer), `ROADMAP_V1.md` (the original file moved via `git mv` — archived historical record of Phases 0–4), and `ROADMAP_V2.md` (big-picture v2 roadmap, Phases 5–7, to be decomposed into F-tasks before implementation). Phase numbering continues across versions (0–4 = v1, 5+ = v2) so task IDs (`F<phase>.<n>`) stay globally unique across files. The `.ai/` pipeline and prompt files now point at the **active** roadmap (`docs/roadmap/ROADMAP_V2.md`); the files to update on each version rollover are listed in `docs/roadmap/README.md`.

**Reason:**
The single-file roadmap had grown past 4,700 lines with all content complete, making it slow to navigate and leaving no clean place to start v2 planning. Splitting per version keeps the v1 record immutable, gives v2 a fresh big-picture document that follows the established decompose-then-implement workflow, and centralizes tracking conventions in one index instead of a trailing legend.

**Alternatives considered:**
- Keep one ROADMAP.md and append v2 phases — rejected; the file only grows, and completed v1 content dominates every read.
- Restart phase/task numbering per version (`F1.x` in each file) — rejected; duplicate IDs break the global uniqueness that DECISIONS cross-refs, commit messages, and the pipeline's task lookup rely on.
- Per-phase files (one file per Phase 0–7) — rejected; over-fragments v1's historical record and multiplies the paths tooling must know about.

**Cross-refs:** D-090 (SemVer milestones track roadmap phases), D-094 (build-sequence directive recorded in the roadmap). Historical entries that mention `ROADMAP.md` refer to the file now located at `docs/roadmap/ROADMAP_V1.md`.

---

### D-099 — Two language axes: per-user UI locale vs per-campaign content language

**Date:** 2026-06-13
**Status:** Active

**Decision:**
Multilanguage support is modelled as two independent axes that are never conflated. **UI locale** is a per-user preference (the language of buttons, labels, menus) handled by frontend i18n and freely switchable at any time (D-101). **Campaign content language** is a per-campaign property (the language session text is written in, world state is stored in, and the LLM answers in), chosen at campaign creation and immutable thereafter (D-103). A user may run an English-content campaign with a Spanish UI, or vice versa.

**Reason:**
The two concerns have different owners, lifecycles, and blast radius. UI locale is cosmetic and reversible; changing it re-renders strings. Content language determines what gets persisted as canonical world state and embedded for retrieval — mixing languages within one campaign produces bilingual diffs, breaks name-based entity resolution, and degrades vector retrieval (question and stored snapshots in different languages). Separating the axes lets UI be flexible while content stays consistent.

**Alternatives considered:**
- A single "language" setting spanning UI + content — rejected; forces a user's menu language onto their campaigns' canonical data and blocks the common mixed case.
- Per-session or per-entity language — rejected; same mixed-language world-state problems as no constraint at all.

**Cross-refs:** D-100/D-101 (per-user settings), D-102 (settings surface), D-103 (campaign content language).

---

### D-100 — User profile & settings model: display name, initials/accent avatar, columns on `users`

**Date:** 2026-06-13
**Status:** Active

**Decision:**
Users gain four persisted fields stored as **columns on the existing `users` table** (not a separate settings table — the set is small and fixed): `display_name` (cosmetic, **non-unique**; email remains the login identifier), `avatar_accent_color`, `ui_locale`, and `theme`. The **avatar is rendered from initials + a chosen accent color** — no uploaded images and therefore no object storage. Display name is shown in the UI in place of the raw email; when unset, initials/labels fall back to the email.

**Reason:**
A persistent identity (name + avatar) and personalization are table-stakes for a multi-user app, but the project has no blob storage and "simplicity first" governs. Initials+accent gives a real avatar with zero new infrastructure. Keeping display name cosmetic and non-unique avoids a uniqueness/availability flow and does not touch the invitation-only login model (email stays the credential — does not relax D-051). Four columns on the lean `users` table is simpler than a 1:1 settings table (no join, no null-row bootstrapping).

**Alternatives considered:**
- Uploaded image avatars — rejected for v2; requires object storage + upload/validation, a separate epic.
- Unique username handle — rejected; adds availability checks for no current benefit (email is the identifier).
- Separate `user_settings` table — rejected; over-engineered for four fixed fields.

**Cross-refs:** D-099 (UI locale axis), D-101 (persistence), D-102 (account menu surfaces these), D-043 (JWT carries only `user_id`/`is_admin`), D-051 (invitation-only, no self-registration).

---

### D-101 — Hybrid preference persistence (DB source of truth + localStorage mirror)

**Date:** 2026-06-13
**Status:** Active

**Decision:**
`theme` and `ui_locale` are persisted **server-side as the source of truth** (so preferences follow the user across devices) and **mirrored to `localStorage`** (key `blue-steel-settings`, via a Zustand `persist` store) so the first paint applies the correct theme and language with no flash before `GET /me` resolves; the store is re-hydrated from `/me` on login. Supported UI locales are **`en` and `es`**; theme values are **`light | dark | system`**. The in-campaign sidebar open/closed state remains a purely device-local concern in the existing `uiStore` (`blue-steel-sidebar`) and is **not** moved to the server.

**Reason:**
Pure server storage causes a visible theme/language flash on every cold load; pure localStorage loses preferences when the user switches device or browser. The hybrid pattern (used by GitHub/Linear) gives cross-device durability without the flash. Sidebar state is device ergonomics, not identity, so it stays local.

**Alternatives considered:**
- Server only — rejected; flash of default theme/locale on each load.
- localStorage only — rejected; preferences don't follow the user.
- Move sidebar state server-side too — rejected; device-specific, no cross-device value.

**Cross-refs:** D-100 (fields persisted), D-099 (UI locale axis), D-087 (UX Constitution).

---

### D-102 — Global settings live in a top-right account menu; removed from the campaign sidebar

**Date:** 2026-06-13
**Status:** Active

**Decision:**
User-global settings are reached through a **top-right account menu** in the header (the standard pattern). The avatar (initials + accent) is the dropdown trigger and replaces the raw email currently shown; the menu holds display name + email, a **Settings** link to a global authenticated route `/settings` (sibling to the campaign list — **not** campaign-scoped), inline **theme** and **EN/ES** quick toggles, and **Log out**. The brand stays top-left. The disabled "Settings" item is **removed from the campaign sidebar**, which keeps only campaign-scoped modes (Home / Input / Query / Exploration).

**Reason:**
The sidebar is campaign-scoped; user-global settings do not belong there and the placement reads as inconsistent. The top-right avatar menu is the convention users expect for account/identity/global actions, and it naturally absorbs the new avatar and display name. A global `/settings` route reflects that these preferences are not tied to any campaign.

**Alternatives considered:**
- Keep Settings in the campaign sidebar — rejected; mixes a global concern into campaign nav.
- Account menu on the header left next to the brand — considered and rejected; left is reserved for brand/identity by convention.
- Campaign-scoped `/campaigns/:id/settings` — rejected; the settings are user-global, not per-campaign.

**Cross-refs:** D-100/D-101 (what the menu exposes), D-087 (UX Constitution — top bar is elevation level 4), D-008 (three campaign interaction modes stay in the sidebar).

---

### D-103 — Per-campaign content language, fixed at creation, injected into LLM prompts

**Date:** 2026-06-13
**Status:** Active

**Decision:**
Each campaign carries a `content_language` chosen at creation and **immutable** thereafter (`campaigns.content_language`, append-only migration, `NOT NULL DEFAULT 'en'` so existing rows default to English). The language is threaded through the ingestion and query paths and **injected into the three LLM system prompts** — narrative extraction, conflict detection, and query answering (today hardcoded English-neutral constants) — so extracted entities, stored world state, and answers are all in the campaign's language. **Embeddings are unchanged**: the configured models (`gemini-embedding-001`, `bge-m3`) are multilingual, and single-language consistency is guaranteed by the per-campaign constraint rather than by tagging versions or embeddings. The supported content-language list equals the UI locale list (`en`, `es`).

**Reason:**
A campaign's canonical record must be single-language: mixing languages produces bilingual diffs, breaks name-based entity resolution, and degrades retrieval (question vs. stored-snapshot language mismatch). Fixing language at creation is the smallest constraint that guarantees consistency, and it requires no embedding/schema-dimension change because the embedding models already handle multiple languages. Injecting the instruction into the existing prompts (rather than tagging data) keeps the change localized to the AI adapters.

**Alternatives considered:**
- Mutable/per-session language — rejected; reintroduces mixed-language world state.
- Tag each entity version / embedding with a language and filter retrieval — rejected; unnecessary given the per-campaign constraint, and adds schema + query complexity.
- Auto-detect language from each summary — rejected; non-deterministic and allows drift within a campaign.

**Cross-refs:** D-099 (two language axes), D-093 (Gemini chat + embeddings), D-088 (Ollama + embedding dimension), D-062 (native pgvector, no Spring AI VectorStore), D-003 (grounded citations — unchanged).

---

### D-104 — `proposed_delta` JSONB shape mirrors entity-version `changed_fields`

**Date:** 2026-06-14
**Status:** Active

**Decision:**
`proposals.proposed_delta` uses the same `{ "fieldName": "newValue" }` JSONB shape as the `changed_fields` column in entity version tables (`actor_versions`, `space_versions`, etc.) and the `changedFields`/`editedFields` keys in the DiffPayload/CommitPayload contracts (D-076, ARCHITECTURE §7.6). It is a flat JSON object mapping writable field names to their proposed new values. The field set is constrained to the writable fields of the target entity type (e.g., for `ACTOR`: `name`, `description`, `aliases`, `status`; for `SPACE`: `name`, `description`, `location`). All values are strings or JSON-serializable primitives — the same types that appear in `full_snapshot`. `target_entity_type`, `target_entity_id`, and `proposed_delta` are nullable in the DB (schema 0018) but enforced **non-null** in the application at creation (`ProposalCreationService`). An empty `{}` delta is rejected with `422 EMPTY_DELTA`.

This shape directly enables the approve-time `ProposalDeltaMapper`: it reads the target's current `full_snapshot`, merges the effective delta (GM-edited if supplied, else `proposed_delta`), and produces an `EntityWriteCommand` with `changed_fields = proposed_delta` and the merged `full_snapshot`. No translation layer is required.

**Reason:**
Mirroring `changed_fields` eliminates any translation at approval time — the proposal delta IS the new version's `changed_fields`. Using a custom delta shape would require a translation step that could diverge from the version history schema over time, producing subtle mismatches. Keeping the shapes identical is the "one less thing to maintain" principle (Bloch: minimal surface, no surprises). The linchpin property: `ProposalDeltaMapper.apply(delta, snapshot)` is structurally identical to how `CommitService` applies `editedFields` at session commit.

**Alternatives considered:**
- Array-of-patch form (`[{ "field": "name", "from": "...", "to": "..." }]`) — rejected; adds a `from` value not present in `changed_fields`, requiring translation at approval time and storing redundant data the DB already holds in `full_snapshot`.
- Nested delta by category — rejected; `changed_fields` is a flat map. Nesting adds schema complexity with no query benefit.

---

### D-105 — Proposal TTL: 30-day default, open/cosigned expiry, env-overridable

**Date:** 2026-06-14
**Status:** Active
**Extends:** D-019

**Decision:**
Proposal TTL is **30 days** from creation time. `expires_at` is computed at creation as `now() + ttl_days` and stored in `proposals.expires_at`. The expiry scheduler (F5.5.2) sweeps `open` and `cosigned` proposals whose `expires_at < now()` and flips them to `expired` in one bulk SQL statement. Terminal statuses (`approved`, `rejected`, `expired`) are never touched by the expiry sweep. Clock source: **database wall clock** (`NOW()` in the bulk-flip SQL), consistent with how `sessions.updated_at` is managed. Two env knobs: `PROPOSAL_TTL_DAYS` → `blue-steel.proposals.ttl-days` (default `30`) controls the TTL applied at creation; `PROPOSAL_EXPIRY_SWEEP_CRON` → `blue-steel.proposals.expiry-sweep-cron` (default `0 0 * * * *` — hourly) controls the scheduler interval, matching the `SessionTimeoutRecoveryScheduler` pattern (D-074).

**Reason:**
30 days maps to the weekly RPG session cadence: a proposal survives approximately four game sessions, enough for a co-signer to appear and the GM to review, without letting stale proposals pile up for months. Using the DB clock (rather than Java's `LocalDateTime.now()`) eliminates clock-drift concerns. Two separate knobs let operators tune sweep frequency independently of the business TTL.

**Alternatives considered:**
- 7-day TTL — too short; a proposal submitted mid-session might not have a co-signer by the next session, which is 7 days away.
- 90-day TTL — too long; stale proposals degrade the GM queue signal-to-noise ratio.
- Application clock (`LocalDateTime.now()`) — rejected; inconsistent with the existing `sessions.updated_at` SQL pattern. DB clock is the authoritative source.

---

### D-106 — Concurrent-proposal rule: block at submission, 409 CONCURRENT_PROPOSAL_EXISTS

**Date:** 2026-06-14
**Status:** Active

**Decision:**
If an `open` or `cosigned` proposal already exists for `(campaign_id, target_entity_type, target_entity_id)`, a new proposal submission is rejected with `409 CONCURRENT_PROPOSAL_EXISTS`. The block lifts automatically when the conflicting proposal reaches any terminal state (`approved`, `rejected`, `expired`). No merge logic, no queueing, no exception for the same author. `ProposalCreationService` calls `ProposalRepository.existsOpenProposalForTarget(campaignId, targetType, targetId)` inside the creation transaction (F5.6.1); if it returns `true`, it throws `ConcurrentProposalException` → `GlobalExceptionHandler` maps to `409`.

**Reason:**
Allowing two concurrent proposals on the same entity creates approval-order dependency: approving proposal #1 changes the entity's `full_snapshot`, making proposal #2's `proposed_delta` apply against a different baseline than intended. Blocking at submission is the simplest rule that avoids this: a player waits for the existing proposal to resolve. Because proposals resolve relatively quickly (TTL 30d, GM decisions typically faster), the user-visible friction is minimal.

**Alternatives considered:**
- Flag at GM decision time (allow concurrent submissions, detect on approval) — rejected; the GM sees both proposals, approves #1, then must re-validate #2 against the new snapshot. Higher implementation complexity, less visible failure mode.
- Block only if same author — rejected; two different players proposing conflicting changes to the same entity create the identical snapshot-race problem. Author identity does not change the baseline concern.

---

### D-107 — Proposal↔session linkage is provenance only; approved versions stamped with latest committed session

**Date:** 2026-06-14
**Status:** Active

**Decision:**
`proposals.session_id` (migration 0020, nullable FK → `sessions.id`) is a creator-selected **provenance/context** field — the session the author believes prompted the change. It is not the session the resulting entity version is attributed to. When the GM approves: (1) `ProposalDecisionService` calls `SessionRepository.findLatestCommittedSessionId(campaignId)` (F5.4.2); (2) the result is passed to `ProposalDeltaMapper` as `sessionId` (F5.4.3); (3) the new entity version row is written via the existing `WorldStatePort.writeEntity` path stamped with this latest committed session ID.

This preserves two invariants: `version_number` co-monotonicity with `sessions.sequence_number` (current state = MAX(version_number) = version written against the most recently committed session), and no as-of-session reconstruction anomaly (point-in-time reads by session remain consistent). The provenance `session_id` is surfaced read-only in `ProposalResponse.sessionId` for display; it does not influence entity version attribution.

**Reason:**
Stamping with the provenance session would break co-monotonicity: if session 5 is the latest and a proposal references session 3 (provenance), the new version would be attributed to session 3 even though the world has advanced to session 5. Point-in-time queries "as of session 4" would then silently include this change, which was not committed until after session 5. Using the latest committed session is the only consistent choice.

**Alternatives considered:**
- Stamp with the proposal's provenance `session_id` — rejected; breaks as-of-session reconstruction and co-monotonicity. Point-in-time queries would silently include retroactively applied changes.
- No session stamp on proposal-approved versions — rejected; would create version rows with no session attribution, breaking the world-state versioning model (D-035) and Timeline queries.

---

### D-108 — v2 proposal target scope: actor and space only; events and relations deferred

**Date:** 2026-06-14
**Status:** Active

**Decision:**
In v2, proposals may target `ACTOR` and `SPACE` entity types only. Proposals targeting `EVENT` or `RELATION` are rejected with `422 UNSUPPORTED_TARGET_TYPE`. The D-012 "relation" proposal affordance is explicitly deferred beyond v2. `ProposalTargetType` has two values: `ACTOR | SPACE`. Enforcement: `ProposalCreationService` validates `targetType ∈ {ACTOR, SPACE}` before persisting; the frontend `ProposeChangeButton` is rendered only on actor/space profile views.

**Reason:**
Actor and space proposals cover the highest-value corrections (character traits, location descriptions) and map cleanly onto the flat `changed_fields` shape (D-104). Events and relations have structured entity-link fields (participant lists, source/target endpoints from D-095) that cannot be expressed cleanly in a flat `{ "fieldName": "newValue" }` delta without either flattening structural data or extending the delta schema. Restricting to actor/space keeps `ProposalDeltaMapper` to two well-understood entity types, deferring the complexity until there is user demand.

**Alternatives considered:**
- Include events and relations in v2 — rejected; their structured entity-link fields (D-095) require a different delta shape, making `ProposalDeltaMapper` significantly more complex with no confirmed user demand.
- Defer all proposals to v3 — rejected; actors and spaces are the most commonly corrected entity types and the co-sign/approval pipeline is the primary v2 deliverable (D-016).

---

### D-109 — GM decision recorded as a proposal_votes row; co-sign recorded as cosign row

**Date:** 2026-06-14
**Status:** Active

**Decision:**
Every proposal vote action is recorded as a `proposal_votes` row using the existing `vote_kind` column:
- Player co-sign → `vote_kind = 'cosign'`, any non-author campaign member
- GM approve → `vote_kind = 'approve'`, GM only
- GM reject → `vote_kind = 'reject'`, GM only

The `proposal.status` flip and the `proposal_votes` INSERT are atomic within the same `@Transactional` in `ProposalCoSignService` / `ProposalDecisionService`. The `uidx_proposal_votes_proposal_voter` unique index (schema 0019) enforces one vote per voter per proposal; a duplicate vote attempt is caught as `DataIntegrityViolationException` → `409 DUPLICATE_VOTE`.

**Reason:**
Using `proposal_votes` for all vote kinds provides a complete, queryable audit trail: who voted, when, and what they voted — in a uniform row structure with co-signs. A separate `approved_by`/`decided_at` column on `proposals` would give the same data for GM decisions but break the uniform structure; any report needing "who interacted with this proposal" would join two sources. The `proposal_votes` schema (from D-016's v1 data model) already carries `vote_kind` for exactly this purpose.

**Alternatives considered:**
- GM decision fields on `proposals` (`approved_by`, `rejected_by`, `decided_at`) — rejected; second data source for the same audit trail, inconsistent with the co-sign row structure.
- No vote row for GM decisions (status flip only) — rejected; loses the audit trail. Who approved and when is a critical campaign governance record.

---

### D-110 — GM edit-on-approve: optional `editedDelta` replaces author's `proposed_delta`

**Date:** 2026-06-14
**Status:** Active

**Decision:**
`POST .../proposals/{pid}/decision` accepts an optional `editedDelta` field in `DecideProposalRequest` (same `{ "fieldName": "newValue" }` shape as `proposed_delta`, D-104). When `decision = approve` and `editedDelta` is present and non-empty, it **replaces** `proposed_delta` as the effective delta passed to `ProposalDeltaMapper`. When absent or null, the author's original `proposed_delta` is used unchanged. `editedDelta` must not be sent with `decision = reject` (validated at the adapter, `400` if present). The `DecideProposalCommand` carries both `decision` and `Optional<Map<String, Object>> editedDelta`. The GM review UI (F5.9.2) pre-fills the approval overlay with the author's delta so the GM edits only the fields they want to change.

**Reason:**
Without edit-on-approve, a GM who agrees with the intent but disagrees with the phrasing must either reject (harsh, loses the co-sign social signal) or approve a suboptimal delta. Edit-on-approve gives the GM editorial authority — they can refine the player's proposal without blocking the workflow. The `editedDelta` follows D-104's shape so no new validation logic is required; the same field-set constraints applied to `proposed_delta` at submission apply to `editedDelta` at approval.

**Alternatives considered:**
- No GM editing — rejected; forces approve-or-reject with no middle path, undermining the GM's canonical authority over world state phrasing (D-018).
- GM edits by creating a replacement proposal — rejected; loses the original co-sign social proof and player attribution. Edit-on-approve keeps the proposal as the unit of record.

---

### D-111 — v2 build sequence: phases 5→6→7→8→9; post-1.0 SemVer minor mapping

**Date:** 2026-06-14
**Status:** Active
**Extends:** D-090

**Decision:**
v2 phases are built in numerical order: **Phase 5 (Proposals) → Phase 6 (Input & Query Enhancements) → Phase 7 (Campaign Export) → Phase 8 (User Profile & Settings) → Phase 9 (Per-Campaign Content Language)**. No resequencing (unlike v1's Phase 4 before Phase 3 per D-094). Post-1.0 SemVer minor mapping: `1.1.0` = Phase 5, `1.2.0` = Phase 6, `1.3.0` = Phase 7, `1.4.0` = Phase 8, `1.5.0` = Phase 9. Version bumps follow D-090 conventions (both `apps/web/package.json` and `apps/api/pom.xml` bumped in one `chore:` commit; annotated tag on `main` after merge).

**Reason:**
Phase 5 (Proposals) is the v2 headline feature and unlocks the social approval loop the v1 data model anticipated (D-016). Phases 6–7 extend existing v1 features and are independent of Phase 5 completion. Phases 8–9 are infrastructure/personalization layers; Phase 8's i18n infrastructure is reused by Phase 9's frontend, making 8→9 order natural. Numerical order avoids the resequencing complexity that D-094 introduced in v1.

**Alternatives considered:**
- Phase 8/9 before Phase 7 — considered; user personalization is more broadly useful than export. Rejected in favour of numerical order; campaign export is a safety feature (pre-deletion guard) that logically precedes personalization in the product value hierarchy.
- Resequence Phase 6 after Phase 8/9 — rejected; Phase 6 closes the most visible v1 UX gaps (add entity in diff review, Q&A history) and should ship while Phase 5's workflow is fresh in users' minds.

**Amendment (2026-06-26):** Delivery diverged from the planned order — Phase 7 (Campaign Export) shipped **last**, after Phases 8 and 9. Consequently the minor bumps tracked the actual completion order rather than this mapping: `1.3.0`/`1.4.0` landed with Phase 8 work and `1.5.0` with Phase 9, so the original `1.3.0` = Phase 7 row was overtaken by events. Phase 7's completion is therefore released as **`1.6.0`**, which marks the v2 feature set (Phases 5–9) complete. Future post-1.0 bumps continue from `1.6.0`; the phase→version rows above are historical, not prescriptive.

---

### D-112 — Campaign export: structured JSON archive, raw-file download, GM-or-admin authorization

**Date:** 2026-06-18
**Status:** Active
**Relates to:** D-001, D-043, D-062
**Resolves:** Phase 7 Gate (ROADMAP_V2.md)

**Decision:**
The Phase 7 campaign export (`GET /api/v1/campaigns/{id}/export`) is fixed as follows:

- **Format** — a single **structured JSON archive** assembling the full campaign: metadata, members, the four world-state entity types (actors, spaces, events, relations) each with their **complete append-only version history**, annotations, and sessions. World-state snapshots are already JSONB, so a JSON archive reuses the native-SQL read path (D-062) with no transformation layer.
- **Download shape** — the endpoint returns the **raw archive JSON** as a file attachment (`Content-Disposition: attachment; filename="<campaign>-export.json"`), deliberately **not** wrapped in the standard `{ data, meta, errors }` response envelope. The export is a portable file meant to outlive the platform, not a data API to be consumed by the frontend. Error responses (403/404/422) still use the standard envelope via `GlobalExceptionHandler`.
- **Authorization** — **GM or admin.** GM role is resolved from `campaign_members` via DB on every request (D-043); admin is read from the JWT authority. This is wider than the admin-only `DELETE /campaigns/{id}` so a GM can take their own campaign data out before deletion.
- **Resource budget (Render free tier ~512 MB RAM)** — export is the only "load the whole campaign at once" path, and the per-entity-version full JSONB snapshot is the heap multiplier. Three layered mitigations: (1) a **fail-fast cap** — a cheap `COUNT` precheck rejects oversized campaigns with `422 EXPORT_TOO_LARGE` before any rows load, via env-overridable `campaign.export.max-entities`; (2) **bounded reads** — set-based queries (no N+1) with an explicit JDBC fetch size so the driver streams rows; (3) **streaming serialization** — the response is written straight to the output stream with `StreamingResponseBody` + `ObjectMapper.writeValue(outputStream, …)`, so no full `byte[]`/`String` of the archive is buffered and no `Content-Length` pre-buffering occurs. Chunked/multipart or ZIP-per-entity transfer is deferred until the cap proves too small.

**Scope tension resolved:** PRD §7 lists "public sharing or export" as post-v2. This decision confirms only the **narrower pre-deletion export** ships in v2; public/sharable links remain post-v2. Import is out of scope.

**Reason:**
Export is primarily a pre-deletion guard rail — a campaign's data should outlive the platform. JSON is the lowest-friction portable format given the system is already JSON/REST end to end and world state is stored as JSONB; a static HTML bundle would add templating and asset concerns for no portability gain. A raw-file download (rather than the envelope) produces a clean, re-importable artefact. GM-or-admin authorization lets the people who own a campaign's narrative export it, not just platform admins.

**Alternatives considered:**
- **ZIP of per-entity JSON files** — more scalable for very large campaigns, but adds zip-streaming and a binary multipart path for a v2 feature whose campaigns are small; rejected for simplicity. Revisit if the entity cap proves limiting.
- **Static HTML bundle** — human-browsable without tooling, but needs templating + static assets and is not re-importable; rejected as heavier and lower-value than JSON.
- **Wrap the archive in the standard `{data,meta,errors}` envelope** — consistent with every other endpoint, but pollutes the downloaded file with API wrapper noise; rejected because the export is a file, not a data API. The envelope is retained for error responses only.
- **Admin-only authorization** (matching `DELETE`) — simplest and consistent with the current admin-gated danger zone, but blocks a GM from exporting their own campaign; rejected in favour of GM-or-admin.

### D-113 — `PATCH /me` is a partial merge; empty string clears the display name

**Date:** 2026-06-21
**Status:** Active
**Relates to:** D-100, D-101
**Resolves:** F8 coherence review (account-menu quick toggles)

**Decision:**
`PATCH /api/v1/users/me` (`UpdateCurrentUserProfileService`) applies **partial-merge** semantics, matching the HTTP PATCH verb:

- A `null` command field means **"leave the current value unchanged."** A client may therefore send only the fields it is changing — the top-right account-menu theme and language quick toggles send a single-field body (`{"theme":"dark"}` / `{"uiLocale":"es"}`).
- The **display name** is the one field that can be cleared back to `null`: an **empty string `""` is the explicit "clear" sentinel**; `null`/absent preserves the current name. The `/settings` form sends the trimmed name verbatim (empty when cleared). Accent colour, UI locale, and theme have no clear path (the latter two are `NOT NULL`), so for them empty/null both collapse to "unchanged".

**Reason:**
The original implementation used full-replace (PUT) semantics: absent JSON fields deserialised to `null` on the request record and overwrote stored values. Because `ui_locale`/`theme` are `NOT NULL` (migration 0029), a single-field menu toggle nulled the other NOT-NULL field and the save failed with a constraint violation — swallowed by the fire-and-forget mutation, so menu toggles silently never persisted while the full-payload `/settings` page worked. Partial-merge makes the backend consistent with the PATCH verb and with what the frontend already sends.

**Alternatives considered:**
- **`JsonNullable<T>` wrapper** (distinguish absent from explicit-null cleanly) — the textbook JSON-Merge-Patch approach, but adds a dependency and ceremony for one clearable field; rejected for simplicity. The empty-string sentinel covers the only clear case (display name).
- **Frontend always sends the full four-field payload** — smaller change, but contradicts the PATCH verb and leaves the full-replace trap for any future caller; rejected in favour of fixing the contract at the source.

### D-114 — PROD hosting: QNAP NAS with sibling PostgreSQL container

**Date:** 2026-12-22
**Status:** Active

**Decision:**
PROD runs the backend in a 1,536 MB container on the QNAP NAS and PostgreSQL 16 with pgvector in a sibling container on a private Docker network. The frontend remains on Vercel; Gemini serves chat and embeddings, and Brevo serves transactional email. The expected JDBC URL shape is `jdbc:postgresql://postgres:5432/<db>`. TLS is intentionally omitted for database traffic confined to the private Docker network.

**Reason:**
Keeping the API and database on the NAS's private container network gives PROD a stable, self-hosted runtime and avoids making the external free-tier database a production dependency.

**Alternatives considered:**
- Render + Neon for PROD — retained only for DEV under D-115.

### D-115 — Render + Neon are DEV-only

**Date:** 2026-12-22
**Status:** Active
**Supersedes:** D-047 for PROD

**Decision:**
Render free tier hosts the DEV backend and Neon free tier hosts its PostgreSQL + pgvector database. Neither is the PROD backend or database.

**Reason:**
The free-tier services remain useful for low-cost development while the NAS is the production environment (D-114).

**Alternatives considered:**
- Using Render + Neon for both DEV and PROD — rejected because PROD is hosted on the QNAP NAS.

### D-116 — Production and Render DEV Spring profile layout

**Date:** 2026-12-22
**Status:** Active

**Decision:**
The `prod` profile group activates `llm-real` and `email-real` and represents the NAS deployment. Render DEV activates `prod,render-dev`, in that order; `render-dev` overrides the port and Hikari values while inheriting the real Gemini and Brevo integrations.

**Reason:**
Keeping NAS settings in `prod` makes production the default deployment design. A separate final profile preserves the Render/Neon overrides without weakening real-provider wiring.

**Alternatives considered:**
- Keeping Render settings in `prod` — rejected because it couples production defaults to a free-tier development host.

### D-117 — Provisional NAS HikariCP sizing

**Date:** 2026-12-22
**Status:** Active
**Relates to:** D-114

**Decision:**
NAS PROD starts with Hikari `maximum-pool-size=10`, `minimum-idle=2`, and `connection-timeout=10000` ms. No explicit idle timeout, max lifetime, or keepalive override is set. These values are provisional until measured against workload; PostgreSQL's configured `max_connections=50` is the current capacity constraint.

**Reason:**
The private network and sibling database container remove the prior Neon/Render connection-budget assumptions. A modest initial pool leaves capacity for non-application database clients.

**Alternatives considered:**
- Larger initial pool — rejected until production connection and workload measurements justify it.

---

### D-118 — Public backend exposure and auth hardening

**Date:** 2026-12-22
**Status:** Active

**Decision:**
Public production traffic is protected with application-level auth and request safeguards in addition to infrastructure routing. Client IP is resolved by a `ClientIpResolver` with `auth.client-ip.trusted-proxy-hops=0` as the default, which ignores `X-Forwarded-For`; nonzero hop counts use the Nth entry from the right and fall back to the remote address for invalid IP data. The IP limiter is disabled by default (`auth.rate-limit.ip.enabled=false`) because behind Tailscale Funnel/Render many requests may share a proxy address. The real trusted hop count must be measured after deployment before enabling it.

Login throttling has three independent controls: a 10-failed-attempts-per-15-minute per-normalized-email limiter, a 120-attempt-per-minute instance-wide login ceiling, and an optional secondary IP limiter. Email keys are normalized with `trim().toLowerCase(Locale.ROOT)`. An account attempt is reserved atomically before credential verification, so concurrent in-flight logins count against the account threshold; only failed logins remain counted after completion, while successful login resets the account's failed-attempt history. Requests rejected by the global ceiling do not create account keys. The account limiter is checked before password verification, and unknown users receive the same status/body as wrong-password users after a startup-built dummy BCrypt comparison using the shared `PasswordEncoder`. A fake-key flood is bounded by evicting only idle keys whose failure window has expired, and account key capacity must exceed the maximum number of login requests permitted globally during the account window.

Refresh protection uses a separate instance-wide sliding ceiling of 600 attempts per minute; refresh is cheap and should not let an attacker log everyone out through a low global limit. An optional IP limiter may protect refresh as well.

The public health endpoint caches database status for 5 seconds and refreshes it single-flight while concurrent callers receive the last value. The database query has a 2-second timeout.

The application rejects request bodies above 1 MiB (1,048,576 bytes). Content-Length is prechecked and chunked/unknown-length bodies are counted through a request-stream wrapper. Refresh/logout require exact allowlisted Origin headers when present; absent Origin is allowed for non-browser clients and literal `Origin: null` is denied. Production startup validates JWT_SECRET at 32 UTF-8 bytes and ADMIN_PASSWORD at 12 characters.

**Reason:**
The Funnel URL is public and direct callers bypass Vercel. Forwarding headers are therefore not reliable identity data, and reverse-proxy IP-derived limits can be shared or spoofed. Account and instance-wide ceilings provide protection without pretending IP identity is trustworthy. The instance-wide login ceiling itself can be exhausted by an attacker, temporarily preventing all users from logging in; the limit is an accepted availability trade-off that caps work on the single backend instance. Failed-login account limiting is deliberately retained even though it enables a soft known-email lock trade-off; no hard account lock or permanent disable is used.

**Alternatives considered:**
- Leftmost `X-Forwarded-For` trust — rejected; directly spoofable behind direct Funnel access.
- IP-only auth limiting — rejected; shared proxy addresses and key-flood evictions defeat it as a per-user control.
- Hard account lockout — rejected; it enables durable denial of service for known emails.
- Constant dummy hash compiled into source — rejected; the startup hash must use the same configured PasswordEncoder strength and bean.
- Request-level database checks on every health request — rejected; it can exhaust the small Hikari pool.

**Cross-refs:** D-043 (JWT auth), D-059 (refresh rotation), D-114 (NAS PROD), D-117 (Hikari sizing).

### D-119 — Shared daily AI cost cap and per-call accounting

**Date:** 2026-12-31
**Status:** Active
**Relates to:** D-034, D-052, D-063, D-096

**Decision:**
Use the existing in-memory UTC daily cost tally as a shared cap for every real Gemini generation and embedding call, including session ingestion, post-commit embedding generation, and Query Mode. Each provider invocation is accounted independently, so manual session retries contribute again. Successful responses use provider-reported token usage where available; failed requests accrue an input-token estimate because output usage is unavailable. The estimate is operational telemetry, not a billing ledger. SDK retries and OkHttp connection retries are disabled so each logical provider attempt produces at most one HTTP request; session retries remain bounded by `MAX_ATTEMPTS=4`.

The cap is checked immediately before each provider request. Because check and record are separate and the tally is in memory, concurrent calls can overshoot by already admitted work, and a process restart resets the daily tally. These are accepted single-instance limitations.

Task types remain excluded and pending a product decision. Decide before sending real campaign data to PROD; adding task types after real data is stored requires regenerating embeddings.

**Reason:**
The prior cap guarded queries only, while ingestion and entity embeddings also consume provider quota. One shared tally prevents later operations from starting once the configured daily limit has been reached and keeps the existing single-instance implementation.

**Alternatives considered:**
- Separate caps per use case — rejected because aggregate provider spend could exceed the intended daily limit.
- Durable multi-instance accounting — deferred until deployment uses multiple API instances.

### D-120 — Provider deadlines, cancellation, and truncation handling

**Date:** 2026-12-31
**Status:** Active
**Relates to:** D-034, D-052, D-074, D-096

**Decision:**
Use one custom OkHttp client with a 10-second connect timeout, connection retries disabled, and automatic redirects disabled. Extraction uses a 60-second read timeout and a 130-second total deadline. Other ingestion provider calls use 30 seconds for reads and a 65-second total deadline. Query Mode uses a single 20-second deadline across question embedding and answer generation. Deadline cancellation registers and cancels the real OkHttp `Call`, including when the query runs on the bounded query executor; the thread-local operation context is cleared in `finally`.

Extraction output is capped at 8192 tokens by default. Resolution, conflict detection, and query answering keep output caps of 2000, 3000, and 6000 tokens. Extraction, resolution, and conflict detection use temperature 0.1; query temperature remains unchanged. Provider max-token finish is non-retryable: ingestion stores `LLM_OUTPUT_TRUNCATED`, manual retry is denied, and query returns HTTP 502 `QUERY_OUTPUT_TRUNCATED` with user-friendly guidance.

Provider failures from extraction, entity resolution, conflict detection, and diff generation propagate to the session pipeline and mark the active attempt failed. Post-commit entity embedding remains best-effort per entity; one embedding failure does not roll back a committed session.

**Calibration procedure:** On synthetic data, compare structured token/cost logs by stage with the provider usage console; record differences and adjust the documented estimator before relying on the cap operationally. Keep the provider-side spend limit as the independent hard stop.

**Reason:**
Per-use-case bounds fit the approved operation budgets. Disabling implicit transport retries makes the call count observable and prevents hidden extra requests. Explicit cancellation prevents a query that already timed out at the API boundary from continuing to consume provider resources.

**Alternatives considered:**
- Let OkHttp or the SDK retry transport failures — rejected because retries would be hidden from the single attempt accounting layer.
- Treat truncated output as retryable — rejected because retrying with unchanged limits repeats the same failure and can increase spend.

---

*Entries are added as decisions are made. See PRD.md and ARCHITECTURE.md for context.*
