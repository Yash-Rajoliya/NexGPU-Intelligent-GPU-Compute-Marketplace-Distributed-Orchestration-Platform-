# Workload Placement

## 1. Purpose

Define how the scheduler selects eligible GPU resources for a workload and commits an allocation without oversubscribing capacity or violating tenant requirements.

## 2. Placement inputs

Placement evaluates:

- Validated workload manifest and resource requests
- GPU model, memory, count, and topology
- CPU, host memory, storage, and network availability
- Driver, runtime, and orchestration compatibility
- Provider trust and security requirements
- Region, data locality, and residency constraints
- Current resource health and capacity generation
- Pricing, budget, reservation, and spot terms
- Deadline, estimated duration, and interruption tolerance

## 3. Placement pipeline

1. Validate workload state and authorization.
2. Resolve hard constraints and soft preferences.
3. Obtain fresh candidate capacity.
4. Filter incompatible, unhealthy, untrusted, or unavailable resources.
5. Calculate feasible placements, including topology constraints.
6. Score candidates using a versioned policy.
7. Revalidate selected capacity.
8. Atomically reserve the required resources.
9. Dispatch the workload and verify runtime admission.
10. Record the allocation and publish lifecycle events.

## 4. Feasibility versus ranking

Hard constraints include GPU memory, required device count, region restrictions, mandatory trust controls, runtime compatibility, and budget ceilings.

Soft preferences may include lower cost, better expected performance, locality, lower interruption risk, or provider reliability. Ranking must never make an infeasible candidate eligible.

## 5. Candidate scoring

A configurable score can combine normalized cost, performance, locality, reliability, and expected completion time. Record the weights, policy version, and relevant feature snapshot for reproducibility.

Avoid double-counting correlated signals such as provider reliability and a derived failure-risk score.

## 6. Allocation safety

Candidate selection alone does not reserve resources. The scheduler must prevent concurrent requests from allocating the same capacity by using transactional reservation, compare-and-swap against a capacity generation, or an equivalent durable coordination mechanism.

Use allocation IDs and idempotency keys to make retries safe. A partial allocation must be released or reconciled if dispatch fails.

## 7. Placement failure

Distinguish no eligible capacity, stale inventory, temporary reservation conflict, runtime admission failure, and permanent workload incompatibility.

Retry only transient failures, with bounded backoff and a deadline. Recompute candidates after material capacity changes rather than repeatedly selecting the same failed resource.

## 8. Placement outcomes

Record selected resources, rejected-candidate reasons, policy version, inventory generation, reservation result, dispatch status, and timestamps. Avoid exposing other tenants' private workloads in rejection diagnostics.

## 9. Observability

Measure scheduling latency, queue wait, candidate count, placement success rate, reservation conflicts, time to dispatch, and allocation fragmentation. Alert on repeated disagreement between scheduler reservations and observed runtime allocations.