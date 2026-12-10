# Concurrency Control

## 1. Purpose

Protect shared business invariants when multiple requests, workers, or
scheduler instances attempt concurrent changes.

## 2. Main Techniques

### Optimistic concurrency

Use a version field and conditional update when conflicts are relatively
infrequent.

Example:

    UPDATE workloads
    SET state = :new_state,
        version = version + 1
    WHERE id = :id
      AND version = :expected_version;

If no row is updated, reload and resolve the conflict.

### Pessimistic locking

Use database row locks or equivalent serialization for short, critical
transactions when concurrent updates must be coordinated.

Keep transactions bounded and avoid remote network calls while holding
database locks.

### Unique constraints

Use database-enforced uniqueness for idempotency keys, attempt numbers,
and other invariants that must survive multiple application instances.

### Atomic resource reservation

Reserve capacity through a single authoritative mechanism. A read of
available capacity followed by an independent write is vulnerable to
oversubscription.

## 3. Scheduler Requirements

- Separate candidate discovery from authoritative reservation.
- Revalidate resource availability at commit time.
- Use stable reservation operation IDs.
- Prevent two scheduler workers from committing the same exclusive GPU.
- Define expiry and recovery for abandoned holds.
- Use a fencing generation when scheduler ownership can change.
- Reconcile runtime state after ambiguous dispatch outcomes.

## 4. Transaction Design

Keep database transactions focused on local state changes. Do not hold
database locks while calling a provider agent, Kubernetes API, object storage,
or another service.

For multi-step operations, persist an intermediate state and continue through
a retryable workflow.

## 5. Deadlocks

Establish a consistent lock acquisition order. Retry recognized transient
transaction failures only when the entire transaction is safe to rerun.

Bound retries and apply jitter where multiple workers might otherwise
synchronize.

## 6. Conflict Policy

A conflict should produce one of:
- A retry using fresh authoritative state.
- A domain-specific rejection.
- A compensation.
- An operator-visible terminal error.

Do not silently overwrite a newer state with an older observation.

## 7. Validation

Test simultaneous workload submissions, competing bids, GPU reservations,
checkpoint state transitions, and ledger posting. Use concurrent tests and
database constraints, not only single-threaded unit tests.