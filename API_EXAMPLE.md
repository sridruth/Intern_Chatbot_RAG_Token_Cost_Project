# API examples

Requests default to optimized mode. Set `mode` to `"baseline"` to collect a
less-trimmed comparison. Supply `X-User-Id` to isolate per-user limits; without
it, the server uses the caller IP.

```powershell
$headers = @{ "X-User-Id" = "demo-user"; "Content-Type" = "application/json" }
$body = @{ message = "How many annual leave days do I get?" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/chat -Headers $headers -Body $body
```

```json
{
  "conversationId": "generated-uuid",
  "answer": "Eligible employees receive 24 working days of annual leave per calendar year.",
  "sources": ["Leave_Policy.txt"],
  "usage": {
    "inputTokens": 135,
    "contextTokens": 15,
    "historyTokens": 0,
    "outputTokens": 15,
    "totalTokens": 150,
    "estimatedCost": 0.0
  }
}
```

Continue the conversation by submitting its `conversationId`. Retrieve the
complete in-memory history with `GET /api/conversations/{id}` and clear it with
`DELETE /api/conversations/{id}`. `GET /api/usage` reports the current user's
daily request, input/context/history/output/total-token, and cost totals.

On request, input, or budget violations, the API returns a JSON `error`. Rate
limit and daily budget responses use HTTP 429; malformed input uses HTTP 400.
The estimated usage in no-key mode is token-count estimation; provider pricing
defaults to zero and must be configured from the provider's current rate card.
