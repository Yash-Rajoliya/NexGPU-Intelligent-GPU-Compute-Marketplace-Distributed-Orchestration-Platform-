
# ADR-018: Fair-Share Scheduling Across Tenants

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Scheduler and Product Architecture

## Context

DGCM serves multiple tenants competing for limited GPU capacity. Pure priority or first-come scheduling can allow one tenant's workload volume to dominate shared resources.

## Decision

Provide a configurable fair-share policy that considers tenant quotas, allocated or consumed resource time, workload priority, reservations, and approved service classes.

Define the accounting window and resource units explicitly. Fair share ranks otherwise eligible work; it does not override hard security, compatibility, or capacity constraints.

## Rationale

Fair-share scheduling helps prevent resource monopolization and makes allocation behavior more predictable across tenants.

## Alternatives Considered

- **First-come, first-served:** simple but sensitive to submission timing and workload size.
- **Priority-only:** can starve lower-priority tenants.
- **Fixed quota-only allocation:** predictable but may leave unused capacity when one tenant has little demand.
- **Weighted fair scheduling:** flexible but requires consistent accounting and clear policy semantics.

## Consequences

Positive:
- More explicit allocation fairness.
- Support for differentiated service classes.
- Better visibility into resource consumption.

Trade-offs:
- Accounting adds state and computation.
- Fairness definitions can be complex across GPU types.
- Strict fairness can reduce utilization if unused shares cannot be borrowed.
- Reservations and emergency priorities require documented precedence.

## Operational Requirements

- Define tenant identity and quota ownership.
- Track allocation and consumption consistently.
- Document priority, reservation, and borrowing semantics.
- Prevent duplicate accounting across retries and migrations.
- Monitor starvation, wait time, and share deviations.
- Test concurrent scheduling and accounting recovery.

## Revisit When

Revisit based on tenant demand, product commitments, fairness outcomes, and measured scheduler behavior.
