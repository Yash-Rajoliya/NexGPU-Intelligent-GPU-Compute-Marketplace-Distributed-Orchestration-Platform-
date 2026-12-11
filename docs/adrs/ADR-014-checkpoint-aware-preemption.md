
# ADR-014: Checkpoint-Aware Preemption

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Scheduler and Runtime Architecture

## Context

Spot capacity and urgent placement requirements may require the scheduler to reclaim GPU resources. Immediate termination can destroy expensive progress for workloads that support checkpointing.

## Decision

Use checkpoint-aware preemption for workloads that declare compatible checkpoint and recovery capabilities. The scheduler should coordinate interruption, checkpoint creation, termination or release, and recovery metadata according to an explicit policy.

If checkpointing is unsupported or fails, apply the workload's documented interruption policy rather than assuming recovery is possible.

## Rationale

Checkpoint-aware preemption can reduce lost work and improve the usefulness of reclaimable capacity, provided checkpoint overhead and recovery guarantees are understood.

## Alternatives Considered

- **Immediate termination:** simple but can lose substantial computation.
- **Never preempt:** protects continuity but limits spot and priority-based capacity management.
- **Checkpoint every workload:** infeasible where runtime support, cost, or compatibility is inadequate.

## Consequences

Positive:
- More controlled capacity reclamation.
- Potential reduction in lost computation.
- Better alignment between interruption policy and workload capabilities.

Trade-offs:
- Preemption can take longer.
- Checkpoint traffic competes for network, storage, and CPU resources.
- Failed checkpoints require explicit fallback behavior.
- Scheduler and runtime state must remain consistent.

## Operational Requirements

- Record checkpoint eligibility and recovery constraints.
- Define notice periods and deadlines where supported.
- Reserve sufficient resources for safe checkpointing when required.
- Fence the old execution attempt before rescheduling.
- Make checkpoint metadata and state transitions idempotent.
- Reconcile billing for execution, checkpointing, and interruption according to policy.
- Measure preemption success, checkpoint duration, and lost-work impact.

## Revisit When

Revisit based on workload support, interruption rates, checkpoint overhead, and user recovery expectations.
