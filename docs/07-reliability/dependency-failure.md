# Dependency Failure

## 1. Purpose

Define how DGCM handles unavailable, slow, overloaded, or inconsistent dependencies.

## 2. Dependency inventory

Each service must maintain an inventory of its dependencies, including databases, Kafka, Redis, object storage, identity providers, provider agents, GPU runtimes, and external APIs.

For each dependency, record criticality, timeout, retry policy, fallback behavior, health signals, owner, recovery procedure, and failure impact.

## 3. Failure classification

Classify dependency failures as:

- **Unavailable:** connection refused, service down, or endpoint unreachable.
- **Slow:** response exceeds the request deadline.
- **Overloaded:** resource limits or capacity constraints prevent timely processing.
- **Inconsistent:** response conflicts with expected or authoritative state.
- **Partially available:** some partitions, regions, tenants, or operations continue to work.
- **Unknown outcome:** the request may have succeeded, but the response was lost.

Unknown outcomes require reconciliation or idempotent retries, not blind repetition.

## 4. Request protection

- Set connection, read, and overall request deadlines.
- Use bounded retries with exponential backoff and jitter.
- Apply circuit breakers to repeatedly failing dependencies.
- Limit concurrent calls and pending requests.
- Propagate remaining deadline budgets across service calls.
- Avoid nested retry policies that multiply attempts.
- Use bulkheads to isolate critical and optional work.

## 5. State-changing operations

For workload submission, GPU reservation, settlement, checkpoint creation, and other state-changing operations, establish an idempotency strategy before enabling automatic retries.

When the result is ambiguous, query durable state using the operation identifier. Do not assume a timeout means the operation rolled back.

## 6. Degradation

Use documented fallbacks only when they preserve security and correctness. If a required dependency is unavailable, reject or defer affected operations with a clear retryable error.

## 7. Recovery

Restore dependency connectivity gradually, check backlog and latency, reconcile state, and monitor error rates. Avoid releasing queued traffic all at once.

## 8. Validation criteria

Test connection failures, long delays, partial responses, dependency overload, and unknown outcomes. Verify bounded retries, appropriate error responses, and correct recovery of state-changing operations.