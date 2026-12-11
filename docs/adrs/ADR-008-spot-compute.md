
# ADR-008: Spot Compute for Interruptible GPU Capacity

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Marketplace and Scheduling Architecture

## Context

Some workloads can tolerate interruptions in exchange for access to capacity with more variable availability or pricing. Providers may need to reclaim capacity, and DGCM must make those interruptions explicit.

## Decision

Offer spot compute only for workloads and providers that satisfy documented interruption and recovery requirements. Spot allocation may be preempted according to a published policy. Checkpointing is supported only where the workload and runtime are compatible.

## Rationale

Spot capacity can improve supply flexibility and reduce costs for fault-tolerant or restartable workloads.

## Alternatives Considered

- **Only on-demand compute:** simpler interruption semantics but less flexibility for spare capacity.
- **Only reserved compute:** provides more predictable access but limits use of transient supply.
- **Unrestricted preemption:** maximizes reclaimability but risks unacceptable workload loss and poor user experience.

## Consequences

Positive:
- Enables use of otherwise idle or reclaimable capacity.
- Provides a distinct option for interruption-tolerant workloads.

Trade-offs:
- Workloads can be interrupted unexpectedly within policy.
- Checkpointing and restart increase operational complexity.
- Pricing and capacity availability may vary.
- Incorrect eligibility can cause avoidable workload loss.

## Operational Requirements

- Declare interruption behavior and workload eligibility.
- Publish applicable pricing and reclaim policies.
- Track interruption notices and workload attempts.
- Use bounded, compatible checkpoint/restart workflows.
- Fence old attempts and prevent duplicate side effects.
- Reconcile metering for interrupted execution.
- Measure interruption rate and recovery outcomes.

## Revisit When

Revisit based on interruption rates, provider economics, user demand, and measured recovery cost.
