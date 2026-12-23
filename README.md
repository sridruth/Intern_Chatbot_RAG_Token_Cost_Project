# Policy Chatbot: RAG, Memory, and Cost Controls

Java 17 / Spring Boot 3 demo chatbot grounded in the fictional files in
`knowledge-base/`. It starts without an API key in local extractive mode. To
use a real OpenAI-compatible chat model, set `OPENAI_API_KEY` and configure
`AI_MODEL`, `AI_BASE_URL`, and token prices in `src/main/resources/application.yml`
or through the environment.

## Run

Install Java 17 and Maven 3.9+, then from this project directory:

```powershell
mvn test
mvn spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080) for the UI. Do not commit
provider keys. The local mode is suitable for a no-key demonstration; it quotes
retrieved policy statements rather than calling an LLM.

## Design and controls

- Each policy statement becomes a chunk. A normalized 512-element
  feature-hashing embedding is stored in an in-memory vector index; cosine
  similarity and lexical overlap rank candidates. This avoids extra services
  for the assignment, but is a lightweight embedding approximation rather than
  a trained semantic embedding model. Swap the retriever/index for pgvector or
  a hosted embedding provider for production.
- Retrieved chunks are deduplicated and limited by `max-context-chunks` and the
  total input-token ceiling. Unsupported queries return a fixed no-answer and
  never reach the LLM.
- Conversation memory keeps recent exchanges only (last five exchanges in
  optimized mode) within `max-history-tokens`; it is in-memory and cleared by
  DELETE or restart. The explicit `baseline` experiment mode allows a longer
  history window, but remains bounded by `max-input-tokens`.
- An OpenAI-compatible chat-completions request is sent only when
  `OPENAI_API_KEY` exists. Prices and daily user token/cost budgets are
  configurable. Budget projection reserves the configured maximum output before
  making the model call. Rate limiting is a separate per-user/IP 60-second
  window.
- Usage is in-memory and per local calendar day. Tokenization is a documented
  approximate counter; provider usage is not persisted across restarts. Add
  authentication and persistent storage before exposing this demo publicly.

See [ARCHITECTURE.txt](ARCHITECTURE.txt), [application-example.yml](application-example.yml),
and [API_EXAMPLE.md](API_EXAMPLE.md) for the diagram, settings, and API calls.

## Optimization experiment

Run identical prompts with `mode: "baseline"` and `mode: "optimized"` and
compare the `/api/usage` per-request averages (run the two modes with separate
`X-User-Id` values to isolate totals). The usage endpoint reports input,
retrieved-context, history, output, total tokens, and estimated cost.

| Metric | Baseline | Optimized |
|---|---|---|
| Input tokens/request | Measure from usage API | Measure from usage API |
| Output tokens/request | Measure from usage API | Measure from usage API |
| Total tokens/request | Measure from usage API | Measure from usage API |
| Estimated cost/request | Measure from usage API | Measure from usage API |

Expected trade-off: the optimized path sends fewer retrieved chunks and only
recent history, reducing input tokens/cost. If a relevant policy statement is
ranked lower than the configured context limit, answer completeness can fall;
verify all questions in `knowledge-base/RAG_Validation_Questions.txt` when
changing retrieval settings. In local mode the configured provider cost is
normally zero, so configure non-zero price values to exercise cost accounting.

## API

- `POST /api/chat` — `{ "conversationId": "...", "message": "...", "mode": "optimized" }`
- `GET /api/conversations/{id}` — full stored conversation
- `DELETE /api/conversations/{id}` — clear stored conversation
- `GET /api/usage` — caller daily totals

Use the optional `X-User-Id` header to select a user quota. It is not
authentication; the demo should only be used on a trusted local machine.

## Tests

`mvn test` exercises known and unsupported queries, retrieval source selection,
input and daily budget limits, conversation history, and rate limiting.
