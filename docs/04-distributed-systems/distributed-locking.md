# Distributed Locking

## 1. Purpose

Explain how exclusive ownership is coordinated across multiple processes
when database constraints or atomic state transitions alone are insufficient.

## 2. Preferred Mechanisms

Prefer the simplest mechanism that protects the invariant:
1. Database uniqueness or conditional updates.
2. Short database transactions and row locks.
3. Durable leases with ownership generations.
4. A dedicated coordination service when justified by the architecture.

A Redis lock is not automatically a correctness guarantee for a critical
resource allocation workflow.

## 3. Lease Model

A lease should define:
- Resource or lock key.
- Owner identity.
- Lease expiry.
- Renewal interval.
- Acquisition and release semantics.
- Monotonic fencing token or generation, where needed.

Use a trusted time source or store-specific expiry semantics. Account for
network pauses, process suspension, and delayed renewal.

## 4. Fencing

A process may continue working after its lease expires. A new owner may have
acquired the lease while the old owner is still running.

A fencing token is a monotonically increasing generation checked by the
protected resource. Operations from older generations must be rejected.

A lease without fencing may be insufficient for correctness-critical writes.

## 5. Scheduler Use

A scheduler lease can coordinate ownership of a scheduling shard or leader
role. It must not replace atomic resource reservation. Every committed
reservation must still enforce uniqueness and capacity invariants.

## 6. Lock Scope

Keep lock duration short. Do not hold a distributed lock across long-running
GPU execution, checkpoint transfer, or an unbounded remote call.

For long workflows, persist state and use leases only to coordinate a bounded
step or worker claim.

## 7. Failure Handling

Define behavior for:
- Lock service unavailable.
- Lease renewal failure.
- Owner process crash.
- Network partition.
- Duplicate acquisition attempts.
- Delayed release.
- Expired owner attempting a stale write.

When ownership is uncertain, fail safely rather than granting conflicting
authority.

## 8. Observability

Measure acquisition latency, contention, lease expiry, renewal failure,
stale-owner rejection, and abandoned ownership.

## 9. Testing

Use process pauses, network delays, owner crashes, and concurrent acquisition
tests. Verify that an expired owner cannot commit after a new owner takes over.