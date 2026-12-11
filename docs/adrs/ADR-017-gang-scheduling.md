
# ADR-017: Atomic Gang Scheduling for Distributed Workloads

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Scheduler and AI Runtime Architecture

## Context

Some distributed training or coordinated workloads require several GPU workers to start together. Partial allocation can waste capacity or leave the workload unable to make progress.

## Decision

Support gang scheduling for workload types that explicitly require coordinated multi-resource allocation. The scheduler must validate the full resource request and commit the allocation atomically or through a documented reservation protocol that prevents conflicting allocations.

## Rationale

Atomic gang allocation reduces partial-placement deadlocks and makes resource commitments easier to reason about.

## Alternatives Considered

- **Independent worker scheduling:** simpler but may strand resources when only part of the gang can be placed.
- **Best-effort partial allocation:** useful for elastic workloads but inappropriate for workloads requiring all members.
- **Application-only coordination:** cannot guarantee marketplace-level resource availability.

## Consequences

Positive:
- Clear semantics for all-or-nothing resource requests.
- Reduced risk of permanently stranded partial allocations.
- Better integration with distributed runtime requirements.

Trade-offs:
- Larger requests may wait longer for suitable capacity.
- Atomic reservations add scheduler coordination complexity.
- Gang scheduling can increase fragmentation.
- Failures during launch require cleanup and reconciliation.

## Operational Requirements

- Declare gang size and resource constraints.
- Verify all members are eligible before committing.
- Use transactional or lease-based reservations with fencing.
- Release partial reservations safely if the operation fails.
- Make retries idempotent.
- Monitor gang queue age, placement failures, and capacity held during admission.
- Test scheduler restart and partial runtime failure.

## Revisit When

Revisit if the scheduler's concurrency model or supported distributed workload patterns change.
