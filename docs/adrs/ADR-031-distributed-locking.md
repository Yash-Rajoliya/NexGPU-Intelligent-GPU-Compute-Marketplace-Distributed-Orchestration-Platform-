# ADR-031: Distributed Locking

- **Status:** Proposed
- **Decision owners:** Platform Architecture and SRE
- **Date:** 2026-10-13

## Context

Multiple scheduler replicas, capacity workers, marketplace processes, and recovery controllers may concurrently attempt operations on the same logical resource. Examples include changing workload ownership, reconciling reservations, performing a regional recovery action, or processing a singleton maintenance task.

Uncoordinated execution can produce duplicate work, conflicting state transitions, resource oversubscription, or inconsistent recovery actions. However, distributed locks introduce lease expiry, stale-owner, network-partition, and availability risks.

## Decision

Use **database constraints, atomic state transitions, and optimistic concurrency as the default coordination mechanisms**. Use distributed leases only when an operation genuinely requires temporary exclusive coordination across processes.

A lock must not be the sole correctness mechanism for critical resource allocation. Operations affecting capacity, workload ownership, or billing must also validate authoritative state and use transactional safeguards.

Each lease should include:
- A globally unique lock key within a defined namespace.
- A unique owner or acquisition token.
- An expiry time based on a trusted time source.
- A monotonically increasing fencing token where stale-owner writes are possible.
- Explicit renewal and release behavior.
- Observability for acquisition delay, contention, expiry, and failure.

## Lock lifecycle

1. Request the lease with a bounded wait and timeout.
2. Validate that the operation remains eligible to run.
3. Perform work while the lease is valid.
4. Renew only when necessary and supported by the lease protocol.
5. Stop or safely abort if lease ownership is lost.
6. Release the lease when work completes.
7. Allow expiry-based recovery when the owner crashes.

## Fencing and stale owners

A lease can expire while the previous owner is paused or partitioned from the coordination service. That owner may later resume and attempt a stale write.

For critical writes, use fencing tokens or equivalent version checks at the authoritative resource. A downstream system that does not validate ownership cannot be assumed protected merely because the caller holds a lease.

## Alternatives considered

1. **In-process mutexes:** Insufficient when multiple replicas operate concurrently.
2. **Database transactions and optimistic concurrency only:** Preferred for many state transitions but not sufficient for every long-running singleton operation.
3. **Distributed leases:** Chosen selectively for cross-process coordination.
4. **Unbounded distributed locks:** Rejected because they can block recovery indefinitely.

## Consequences

### Positive
- Reduces duplicate coordination work.
- Makes lease ownership and recovery behavior explicit.
- Fencing can protect critical resources against stale owners.

### Negative
- Requires a reliable lease service or datastore.
- Lease expiry and clock behavior need careful handling.
- Coordination can become a bottleneck if locks are too broad.

## Validation criteria

- Concurrent workers cannot commit conflicting versions of the same resource.
- A stale lock holder cannot overwrite state after its fencing token is superseded.
- Crashed owners do not block progress indefinitely.
- Lock acquisition and contention are observable.
- Critical workflows remain safe if a lease is lost mid-operation.