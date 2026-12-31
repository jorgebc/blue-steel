# Production environment variables

This inventory covers application variables used with `prod` and its deployment-specific profile. Do not commit secret values.

## Common

These variables are used by both NAS PROD and Render DEV. “Required” means the application has no default for the variable under `prod`.

| Name | Purpose | Secret | Required | Default |
|---|---|---:|---:|---|
| `DATABASE_URL` | PostgreSQL JDBC connection URL | Yes | Yes | None |
| `DB_USERNAME` | PostgreSQL user | No | Yes | None |
| `DB_PASSWORD` | PostgreSQL password | Yes | Yes | None |
| `GEMINI_API_KEY` | Gemini chat and embedding API authentication | Yes | Yes | None |
| `GEMINI_CHAT_MODEL` | Gemini chat model | No | No | `gemini-3.5-flash-lite` |
| `GEMINI_EMBEDDING_MODEL` | Gemini embedding model | No | No | `gemini-embedding-001` |
| `EMBEDDING_DIMENSION` | Liquibase pgvector column dimension | No | No | `1536` |
| `BREVO_API_KEY` | Brevo transactional email API authentication | Yes | Yes | None |
| `JWT_SECRET` | HS256 signing secret; minimum 32 bytes | Yes | Yes | None |
| `ADMIN_EMAIL` | Initial administrator and verified Brevo sender address | No | Yes | None |
| `ADMIN_PASSWORD` | Initial administrator password | Yes | Yes | None |
| `CORS_ALLOWED_ORIGIN` | Allowed frontend origin | No | Yes | None |
| `BLUE_STEEL_INGESTION_MAX_TOKENS` | Ingestion input token budget | No | No | `8000` |
| `BLUE_STEEL_LLM_EXTRACTION_MAX_TOKENS` | Extraction response output-token cap | No | No | `8192` |
| `BLUE_STEEL_LLM_CONNECT_TIMEOUT_SECONDS` | Gemini provider connection timeout | No | No | `10` |
| `BLUE_STEEL_LLM_EXTRACTION_READ_TIMEOUT_SECONDS` | Extraction provider read timeout | No | No | `60` |
| `BLUE_STEEL_LLM_EXTRACTION_TIMEOUT_SECONDS` | Extraction total provider deadline | No | No | `130` |
| `BLUE_STEEL_LLM_INGESTION_READ_TIMEOUT_SECONDS` | Resolution, conflict, and ingestion embedding read timeout | No | No | `30` |
| `BLUE_STEEL_LLM_INGESTION_TIMEOUT_SECONDS` | Resolution, conflict, and ingestion embedding total provider deadline | No | No | `65` |
| `BLUE_STEEL_INGESTION_PROCESSING_TIMEOUT_MINUTES` | Stuck-ingestion recovery timeout | No | No | `10` |
| `BLUE_STEEL_INGESTION_PROCESSING_TIMEOUT_CHECK_INTERVAL_MS` | Stuck-ingestion recovery check interval | No | No | `300000` |
| `PROPOSAL_TTL_DAYS` | Proposal time-to-live | No | No | `30` |
| `BLUE_STEEL_LLM_RESOLUTION_MAX_TOKENS` | Entity-resolution token budget | No | No | `2000` |
| `BLUE_STEEL_LLM_CONFLICT_MAX_TOKENS` | Conflict-detection token budget | No | No | `3000` |
| `BLUE_STEEL_LLM_RESOLUTION_OUTPUT_MAX_TOKENS` | Entity-resolution response output-token cap | No | No | `2000` |
| `BLUE_STEEL_LLM_CONFLICT_OUTPUT_MAX_TOKENS` | Conflict-detection response output-token cap | No | No | `3000` |
| `BLUE_STEEL_LLM_QUERY_ANSWERING_MAX_TOKENS` | Query-answering token budget | No | No | `6000` |
| `BLUE_STEEL_CONFLICT_CONTEXT_TOP_N` | Conflict-detection context size | No | No | `5` |
| `BLUE_STEEL_RESOLUTION_SIMILARITY_FLOOR` | Entity-resolution similarity threshold | No | No | `0.75` |
| `BLUE_STEEL_RESOLUTION_TOP_N` | Entity-resolution candidate count | No | No | `3` |
| `QUERY_RETRIEVAL_TOP_N` | Query retrieval result count | No | No | `8` |
| `QUERY_TIMEOUT_SECONDS` | Synchronous query deadline | No | No | `20` |
| `QUERY_EXECUTOR_POOL_SIZE` | Query executor thread count | No | No | `2` |
| `QUERY_EXECUTOR_QUEUE_CAPACITY` | Query executor queue limit | No | No | `20` |
| `QUERY_RATE_LIMIT_MAX_REQUESTS` | Query requests allowed per rate-limit window | No | No | `10` |
| `QUERY_RATE_LIMIT_WINDOW_SECONDS` | Query rate-limit window | No | No | `60` |
| `QUERY_RATE_LIMIT_MAX_TRACKED_KEYS` | Maximum tracked query rate-limit keys | No | No | `1000` |
| `QUERY_COST_CAP_DAILY_USD` | Shared daily estimated AI cost cap for query, ingestion, and embeddings; in-memory UTC tally | No | No | `1.00` |
| `QUERY_HISTORY_MAX_PER_CAMPAIGN` | Maximum retained query history rows per campaign | No | No | `500` |
| `CAMPAIGN_EXPORT_MAX_ENTITIES` | Maximum entities allowed in a campaign export | No | No | `2000` |
| `CAMPAIGN_EXPORT_FETCH_SIZE` | JDBC fetch size for campaign exports | No | No | `200` |
| `AUTH_CLIENT_IP_TRUSTED_PROXY_HOPS` | Right-count of trusted proxy hops used for `X-Forwarded-For`; `0` ignores the header | No | No | `0` |
| `AUTH_RATE_LIMIT_ACCOUNT_MAX_REQUESTS` | Failed login attempts allowed per normalized email account window | No | No | `10` |
| `AUTH_RATE_LIMIT_ACCOUNT_WINDOW_SECONDS` | Per-account failed-login sliding window | No | No | `900` |
| `AUTH_RATE_LIMIT_ACCOUNT_MAX_TRACKED_KEYS` | Maximum bounded normalized-email limiter keys; must exceed the global login capacity for one account window | No | No | `10000` |
| `AUTH_RATE_LIMIT_IP_ENABLED` | Enable the secondary IP limiter; enable only after measuring the real trusted proxy hop count | No | No | `false` |
| `AUTH_RATE_LIMIT_IP_MAX_REQUESTS` | IP login/refresh attempts allowed per IP window | No | No | `10` |
| `AUTH_RATE_LIMIT_IP_WINDOW_SECONDS` | Secondary IP limiter window | No | No | `60` |
| `AUTH_RATE_LIMIT_IP_MAX_TRACKED_KEYS` | Maximum bounded IP limiter keys | No | No | `1000` |
| `AUTH_RATE_LIMIT_GLOBAL_LOGIN_MAX_REQUESTS` | Instance-wide login attempts allowed per minute | No | No | `120` |
| `AUTH_RATE_LIMIT_GLOBAL_LOGIN_WINDOW_SECONDS` | Instance-wide login limiter window | No | No | `60` |
| `AUTH_RATE_LIMIT_GLOBAL_REFRESH_MAX_REQUESTS` | Instance-wide refresh attempts allowed per minute | No | No | `600` |
| `AUTH_RATE_LIMIT_GLOBAL_REFRESH_WINDOW_SECONDS` | Instance-wide refresh limiter window | No | No | `60` |
| `AUTH_COOKIE_ORIGIN_CHECK_ENABLED` | Require exact allowlisted `Origin` for refresh/logout when an Origin header is present | No | No | `true` |
| `WEB_REQUEST_BODY_MAX_BYTES` | Maximum JSON/request body size; chunked and unknown-length bodies are counted while read | No | No | `1048576` |
| `HEALTH_DB_CACHE_SECONDS` | Cached database health result lifetime; refresh is single-flight | No | No | `5` |
| `HEALTH_DB_CHECK_TIMEOUT_SECONDS` | Database health `SELECT 1` statement timeout | No | No | `2` |

**PROD must keep `EMBEDDING_DIMENSION` at `1536`.** This must match Gemini's configured 1536-dimensional output and the existing pgvector column.

Brevo requires `BREVO_API_KEY`. The `ADMIN_EMAIL` sender address must be verified in the Brevo dashboard.

### AI cost and timeout calibration

Use synthetic session content and compare structured `tokens_in`, `tokens_out`, and `cost_usd` logs by stage with the Gemini usage console. Record the observed delta before changing the estimator. Keep the provider-side spend cap enabled because local estimates are approximate, failed requests may not expose output usage, the in-memory tally resets on restart, and concurrent admitted calls can overshoot the app cap. Do not send real campaign data until the pending task-types decision is made.

## NAS PROD only

| Name | Purpose | Secret | Required | Default |
|---|---|---:|---:|---|
| `SPRING_PROFILES_ACTIVE` | Select the NAS production profile | No | Yes | None; set to `prod` |

Set `DATABASE_URL` to the PostgreSQL service on the private Docker network; `application-prod.properties` documents the expected `postgres` service URL shape. PROD binds the API to port 8080.

## Render DEV only

| Name | Purpose | Secret | Required | Default |
|---|---|---:|---:|---|
| `SPRING_PROFILES_ACTIVE` | Select prod adapter wiring plus Render overrides | No | Yes | None; set to `prod,render-dev` |
| `PORT` | Render-assigned HTTP port | No | No | `8080` |

The profile order is significant: `render-dev` must follow `prod` so its Render/Neon port and Hikari settings override the NAS values. Render DEV uses Neon for `DATABASE_URL`.
