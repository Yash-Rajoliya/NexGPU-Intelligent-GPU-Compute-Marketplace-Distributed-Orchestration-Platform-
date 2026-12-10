# Idempotency

## 1. Purpose

Ensure repeated delivery of the same logical operation does not create
duplicate business effects.

## 2. Where Idempotency Is Required

- Workload submission.
- Reservation acquisition and release.
- Provider-agent commands.
- Checkpoint creation and restore requests.
- Usage metering and ledger posting.
- Invoice generation.
- Event consumption.
- Administrative mutations and retryable API calls.

## 3. Idempotency Key

A key must have a defined scope. For example:

`tenant_id + operation_type + idempotency_key`

Persist:
- Key and scope.
- Request fingerprint or canonical request hash.
- Operation status.
- Result or resource reference.
- Creation and expiry timestamps.

The exact schema depends on the owning service.

## 4. Request Behavior

For a repeated request with the same key:
- Same key and same logical payload: return the original result or current
  operation status.
- Same key with a conflicting payload: reject with a conflict response.
- In-progress operation: return a stable in-progress result or provide a
  documented polling mechanism.
- Expired key: follow the documented key-reuse policy.

## 5. Atomicity

The idempotency record and the corresponding business change should be
committed atomically when they live in the same database.

If the operation crosses service boundaries, persist a durable operation
record and use an idempotent state machine. Do not rely on a process-local
map as the only record of completed operations.

## 6. Event Consumers

Store a processed event ID or equivalent deduplication marker with the
consumer's business update in one transaction where possible.

If the consumer performs an external side effect, use an operation key
recognized by the downstream system or persist enough state to reconcile
ambiguous outcomes.

## 7. Retention

Deduplication records must live at least as long as the maximum supported
retry and replay window for the operation. Financial posting and other
high-impact operations may require longer-lived source references.

Do not expire a key while a valid delayed retry can still create duplicate
effects.

## 8. Observability

Measure duplicate requests, duplicate events, key conflicts, and idempotency
lookup failures. Avoid logging raw keys if they contain sensitive information.

## 9. Required Tests

- Concurrent requests using the same key.
- Same key with different payloads.
- Retry after response loss.
- Restart after the business change but before the response.
- Duplicate event after consumer restart.
- Key expiry and reuse.