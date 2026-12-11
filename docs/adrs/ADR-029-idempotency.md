# ADR-029: Idempotency for State-Changing Operations

- **Status:** Proposed
- **Decision owners:** API Platform and Service Owners
- **Date:** 2026-10-13

## Context

Clients and internal services may retry requests after timeouts, connection loss, or uncertain responses. Without idempotency, a retry can create duplicate workloads, bids, reservations, checkpoint operations, or billing entries.

Network timeouts do not prove that the original operation failed. The server may have committed the operation before the response was lost.

## Decision

Implement **idempotency keys for retryable state-changing operations** where duplicate execution would create incorrect or costly effects.

For a given authenticated scope and operation, the service stores an idempotency record containing:
- Key and scope.
- Canonical request fingerprint.
- Operation status.
- Result or stable reference to the created resource.
- Creation and expiry times.
- Correlation metadata.

The key must be unique within a defined scope. Reusing a key with a different request fingerprint must return a conflict rather than silently reusing the previous result.

## Processing model

1. Authenticate and authorize the caller.
2. Validate the key and compute a canonical request fingerprint.
3. Atomically claim the key within its scope.
4. If a completed matching request exists, return the stored result.
5. If the same request is in progress, return a documented in-progress response or safely await its result.
6. If the key exists with a different fingerprint, reject the request.
7. Commit the business operation and idempotency result consistently.
8. Retain records for a documented interval appropriate to the operation's retry horizon.

## Alternatives considered

1. **No idempotency:** Rejected for high-impact retryable operations.
2. **Client-side duplicate prevention only:** Insufficient because clients can crash or retry.
3. **Server-side idempotency with scoped keys:** Chosen for reliable retries.

## Storage and concurrency

Enforce a unique constraint over the idempotency scope and key. The claim and business state change must use a transaction or a recoverable protocol. For asynchronous operations, persist a stable operation identifier and expose its state.

Idempotency does not mean every side effect can be exactly-once across arbitrary external systems. Downstream actions require their own deduplication or reconciliation strategy.

## Consequences

### Positive
- Safe retries become easier for clients.
- Duplicate resource creation is reduced.
- Ambiguous network outcomes can be resolved using stable operation references.

### Negative
- Idempotency records consume storage.
- Concurrent duplicate requests need deterministic behavior.
- Retention and canonicalization rules must be documented.

## Validation criteria

- Concurrent requests with the same key create at most one logical operation.
- Reusing a key with a different payload is rejected.
- Retry behavior is tested across process restarts and transient failures.
- Expired keys and in-progress operations have defined cleanup and recovery behavior.