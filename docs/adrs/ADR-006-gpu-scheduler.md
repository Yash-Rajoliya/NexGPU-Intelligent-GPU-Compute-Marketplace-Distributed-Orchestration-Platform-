
# ADR-006: Central Scheduling Policy with Pluggable Execution Adapters

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Scheduler and Platform Architecture

## Context

DGCM must select eligible GPU capacity across providers, nodes, GPU models, regions, and workload constraints. Execution may occur through Kubernetes, Ray, or other supported runtimes.

## Decision

Maintain a DGCM-owned scheduling policy and durable placement lifecycle. Use runtime-specific adapters to carry out approved placements and report execution state.

The scheduler evaluates capacity eligibility, resource shape, quotas, topology, reservations, priority, and policy constraints before committing an assignment.

## Rationale

Marketplace-level scheduling needs visibility into multi-provider supply and commercial policy. Delegating all decisions to a cluster-local runtime would not provide the complete marketplace view.

## Alternatives Considered

- **Runtime-only scheduling:** simpler for one cluster but insufficient for cross-provider marketplace decisions.
- **Independent scheduler per service:** can create inconsistent placement policies and conflicting allocations.
- **Central scheduler without runtime adapters:** couples policy to specific execution technology.

## Consequences

Positive:
- Consistent marketplace-level policy.
- Ability to support multiple execution runtimes.
- Explicit separation of placement decisions and execution mechanics.

Trade-offs:
- Requires durable assignment state, fencing, and idempotency.
- Capacity freshness is critical.
- The scheduler can become a contention point.
- Runtime-specific constraints must be accurately represented.

## Operational Requirements

- Validate capacity and compatibility before assignment.
- Commit assignments using concurrency controls.
- Use idempotent commands and fenced workload attempts.
- Make gang allocation atomic when required.
- Record decision reasons and rejected candidates.
- Monitor queue age, successful placements, and conflicting assignments.
- Test scheduler restart and recovery.

## Revisit When

Revisit if a different scheduling topology better meets scale, latency, or correctness requirements.
