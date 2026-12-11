
# ADR-016: Constraint-Aware Bin-Packing for GPU Placement

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Scheduler Architecture

## Context

GPU workloads request heterogeneous resources and may impose constraints on GPU type, memory, topology, node locality, region, and gang size. Poor placement can strand capacity and increase queue latency.

## Decision

Use a constraint-aware placement strategy with configurable scoring or bin-packing heuristics. Candidate filtering must first enforce mandatory eligibility and correctness constraints; optimization scores only rank valid candidates.

The scheduler may consider resource fit, topology, fragmentation, expected workload duration, and policy-defined locality preferences.

## Rationale

A configurable strategy can improve useful allocation while preserving the ability to adapt to different workload mixes and provider fleets.

## Alternatives Considered

- **First-fit only:** simple but may create avoidable fragmentation.
- **Best-fit only:** can improve local fit but may reduce future flexibility.
- **Pure utilization maximization:** can ignore fairness, failure domains, or workload latency.
- **Manual placement:** does not scale to dynamic marketplace capacity.

## Consequences

Positive:
- Explicit treatment of resource shape and placement constraints.
- Opportunity to reduce fragmentation.
- Policy can evolve with measured workload behavior.

Trade-offs:
- Candidate scoring adds computation.
- Heuristics can behave poorly under unfamiliar workload distributions.
- Packing and spreading goals can conflict.
- More complex scoring is harder to explain and validate.

## Operational Requirements

- Enforce eligibility before scoring.
- Record placement decisions and rejection reasons.
- Preserve quotas, reservations, topology, and isolation rules.
- Benchmark against representative workload traces.
- Track fragmentation, queue latency, fairness, and placement success.
- Make algorithm changes versioned and reversible.

## Revisit When

Revisit after benchmark evidence demonstrates that another placement strategy materially improves end-to-end outcomes.
