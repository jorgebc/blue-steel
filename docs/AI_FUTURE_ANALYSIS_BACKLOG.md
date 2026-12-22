# AI Findings Deferred for Future Analysis

These are not approved implementation tasks. They were excluded from the focused Gemini high-priority plan because they require separate evidence, prioritization or scope approval.

## Extraction and data quality

- Add source excerpts/offsets and deterministic evidence validation for extracted facts.
- Add stricter post-model extraction validation for references, duplicates and missing fields.
- Build a 30–50 session benchmark for entities, events, relations and extraction quality.

## Entity resolution

- Persist canonical aliases and approved entity mentions.
- Evaluate per-mention LLM calls and candidate-ranking behavior.
- Store resolution candidates/scores/evidence to explain outcomes.
- Add Black Knight/Sir Aldric and near-name collision test fixtures.

## Temporal memory and conflicts

- Represent narrative time separately from discovery/recording time.
- Classify retcons, revelations, progression and genuine contradictions.
- Extend provenance beyond existing version/session references.

## Query and retrieval

- Classify query intent and route exact facts to SQL/full-text search.
- Evaluate hybrid retrieval, query citations and snippet validation.
- Measure whether current pgvector top-N improves retrieval over simpler SQL.
- Keep World State canonical if RAG changes are ever considered.

## Models and providers explicitly out of current scope

- Ollama/local model selection (`qwen2.5:7b`, Qwen3, Gemma) and hardware feasibility.
- Local embedding evaluation (`bge-m3`) and any embedding migration.
- Groq or Cloudflare Workers AI terms, privacy, quotas and model access.
- A model comparison suite involving multiple providers.

## Other technical opportunities

- Version prompt/schema identifiers in AI-call telemetry.
- Revisit estimated cost logging semantics for free-tier calls.
- Consider reranking only if retrieval evaluation shows a material gap.

Reopen any item only as a distinct, scoped analysis or implementation request. Do not treat this backlog as authorization to change the application.
