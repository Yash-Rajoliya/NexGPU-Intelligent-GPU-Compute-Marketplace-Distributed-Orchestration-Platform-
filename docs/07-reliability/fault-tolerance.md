# Fault Tolerance

## 1. Purpose

Describe how DGCM continues safe operation when components fail.

## 2. Fault-tolerance objectives

Fault tolerance should reduce the likelihood that a single process, instance, node, or dependency failure causes system-wide unavailability or corrupts durable state.

It must preserve correctness as well as availability. Returning a successful response while allocating the same exclusive GPU to two workloads is not fault tolerance.

## 3. Core patterns

### Redundancy

Run critical stateless services with multiple instances across appropriate failure domains. Ensure load balancing and health checks remove unhealthy instances.

### Durable persistence

Store authoritative workload, reservation, marketplace, and billing state in durable systems. Do not treat local process memory as the sole source of truth for critical state.

### Timeouts and bounded retries

Set deadlines for all remote calls. Retry transient failures only when the operation is safe to retry, using exponential backoff with jitter and a maximum attempt or time budget.

### Idempotency

Use idempotency keys, unique constraints, state-transition guards, and event deduplication for operations that may be repeated.

### Circuit breakers and bulkheads

Stop repeatedly calling a failing dependency and isolate resource pools so one overloaded subsystem does not exhaust all service capacity.

### Reconciliation

Reconcile persisted placement intent against actual cluster state after ambiguous failures or restarts.

## 4. State consistency

Define a single authoritative owner for each critical state transition. Use transactional persistence, outbox/inbox patterns, or other documented coordination mechanisms where a database update and event publication must remain consistent.

Distributed transactions should not be assumed to occur merely because several services publish events.

## 5. Failure isolation

Separate critical control-plane work from non-critical reporting and prediction workloads. Apply independent worker pools, quotas, queue limits, and resource budgets where needed.

## 6. Provider failures

Provider and GPU failures should affect only workloads and capacity associated with the relevant failure domain where possible. Mark uncertain capacity unavailable until it has been reconciled.

## 7. Safe fallback

Fallback behavior must be explicit. If forecasts are unavailable, use a safe deterministic scheduling or pricing policy only if approved. If authorization, allocation, or billing correctness cannot be established, reject or defer the operation rather than guessing.

## 8. Testing

Test process termination, dependency timeouts, message duplication, delayed delivery, database failover, and interrupted placement. Verify durable state after restart and ensure stale events cannot mutate newer workload generations.

## 9. Validation criteria

- Single-instance failure does not corrupt durable state.
- Retries do not duplicate financial or resource-allocation effects.
- Failure in an optional dependency does not disable unrelated capabilities.
- Uncertain GPU state is not treated as available.
- Recovery procedures are repeatable and observable.