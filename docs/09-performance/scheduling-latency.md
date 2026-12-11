
# Scheduling Latency

## 1. Purpose

Measure time from workload submission to placement and, separately, to actual execution start.

## 2. Timing Definitions

Track the following timestamps where supported:

- Workload submitted.
- Admission accepted or rejected.
- Scheduling evaluation started.
- Candidate search completed.
- Placement committed.
- Runtime launch requested.
- Execution confirmed started.

From these, calculate admission latency, scheduler evaluation time, queue wait, placement latency, launch latency, and end-to-end time to execution.

## 3. Metrics

- p50/p95/p99 submission-to-placement latency.
- p50/p95/p99 submission-to-start latency.
- Scheduling decisions and successful placements per second.
- Queue age and queue depth.
- No-eligible-capacity rate.
- Candidate evaluation duration.
- Placement retries and conflicts.
- Time waiting for gang members or topology constraints.
- Stale-capacity rejection rate.

## 4. Factors Affecting Latency

- Available GPU types and memory.
- Capacity freshness and provider-agent health.
- Workload priority, quota, and fair-share policy.
- Topology and locality constraints.
- Gang-scheduling requirements.
- Reservations, spot policies, and preemption.
- Database contention, cache misses, and event lag.
- Provider and runtime startup time.

## 5. Benchmark Scenarios

Measure under steady load, burst submissions, fragmented capacity, constrained GPU types, large gang requests, provider loss, scheduler restart, and backlog recovery.

## 6. Correctness Constraints

A faster scheduling decision is not successful if it selects unhealthy capacity, violates quotas, creates conflicting assignments, or ignores required topology constraints. Measure placement correctness alongside latency.

## 7. Optimization

Use measurements to improve candidate indexing, filtering, queue selection, capacity caching, batching, and state access. Preserve durable assignment and fencing semantics.

## 8. Reporting

Report each timing phase by workload class and region. Explain whether delays arise from admission, queueing, resource scarcity, scheduler computation, or runtime startup.
