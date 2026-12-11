# ADR-032: Capacity Reservation

- **Status:** Proposed
- **Decision owners:** Scheduler and Capacity Service Owners
- **Date:** 2026-10-13

## Context

The marketplace advertises GPU capacity that may be requested concurrently by multiple workloads. A capacity snapshot alone cannot guarantee availability: two schedulers may observe the same free GPU and both attempt to allocate it.

The platform also supports workload placement across GPU types, regions, clusters, and provider offers. Reservation correctness must therefore include resource identity, compatibility, ownership, and reservation expiry.

## Decision

Implement **authoritative, atomic capacity reservations** through the capacity and scheduling domain. A workload must not be considered allocated solely because a scheduler selected a candidate based on a cached inventory snapshot.

The reservation record should capture:
- Reservation ID and idempotency key.
- Workload and tenant references.
- Provider, region, cluster, node, and GPU resource references as applicable.
- Requested resource shape and compatibility constraints.
- Reserved capacity quantity.
- State, creation time, expiry time, and lease or version information.
- Associated placement decision and correlation identifiers.

The authoritative capacity owner must reject reservations that exceed available capacity or violate current resource constraints.

## Reservation lifecycle

Use explicit states such as:

`REQUESTED → HELD → COMMITTED → RELEASED`

A rejected or expired reservation must transition to a terminal or recoverable state according to the domain contract.

1. Validate workload eligibility, quotas, and resource requirements.
2. Select a candidate using current capacity and policy data.
3. Atomically reserve the required capacity.
4. Confirm the reservation before dispatching the workload.
5. Commit the allocation when the execution system accepts the placement.
6. Release the reservation when dispatch fails, the workload terminates, or an approved cancellation occurs.
7. Reconcile reservations after provider, node, or scheduler failures.

## Concurrency and consistency

Use transactional constraints, atomic updates, or compare-and-set semantics at the authoritative capacity store. Cached capacity and marketplace listings are advisory and may be stale.

Gang scheduling or multi-resource placement requires an explicit all-or-nothing reservation protocol. Sequential independent reservations must not be described as atomic gang allocation.

Reservation expiry must not automatically free resources that are known to be executing. The reconciliation process must verify execution state or use an ownership protocol that prevents premature reallocation.

## Alternatives considered

1. **Best-effort placement from cached inventory:** Rejected as the sole allocation mechanism because it permits oversubscription.
2. **Centralized atomic reservations:** Chosen as the correctness baseline, with capacity partitioning where scale requires it.
3. **Provider-local reservations only:** Useful for provider-side enforcement but insufficient as the marketplace's sole global record.

## Consequences

### Positive
- Reduces double allocation and oversubscription.
- Makes allocation and release auditable.
- Supports recovery from failed dispatches.

### Negative
- Adds contention and state transitions to the scheduling path.
- Reservations can leak without reconciliation.
- Cross-region and gang reservations require more coordination.

## Validation criteria

- Concurrent requests for the same capacity cannot over-reserve it.
- Expired holds are reconciled safely.
- Dispatch failure releases or repairs the reservation.
- Running workloads are not displaced by stale reservation expiry.
- Reservation state is traceable from request through release.