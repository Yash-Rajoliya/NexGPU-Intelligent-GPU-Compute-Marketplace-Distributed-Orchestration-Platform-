
# Scheduler Throughput

## 1. Purpose

Measure and plan the scheduler's ability to evaluate, place, retry, and reconcile workloads under realistic capacity and policy constraints.

## 2. Workload Dimensions

Benchmark across:

- Workload arrival rate and queued population.
- Number of nodes, GPUs, providers, and regions.
- GPU models, memory requirements, and topology constraints.
- Gang size and atomic placement requirements.
- Tenant quotas and fair-share policies.
- Priority, deadline, spot, and reservation rules.
- Capacity-update rate and failure-event volume.

## 3. Metrics

- Scheduling decisions per second.
- Successful placements per second.
- Queue wait and placement latency.
- Candidate-generation and scoring time.
- Rejected placements by reason.
- Eligible-capacity utilization and fragmentation.
- Database and cache load.
- Event-consumer lag.
- Duplicate/conflicting assignment rate.
- Scheduler recovery time after restart or dependency failure.

## 4. Measurement Semantics

Distinguish a scheduling decision from a successful placement. A decision may reject all candidates, defer a workload, or request another evaluation. Count durable successful assignments separately from speculative candidate evaluations.

Report latency percentiles and successful throughput for each workload class.

## 5. Scaling Constraints

Throughput may be limited by shared-state contention, serialized placement decisions, candidate search cost, topology checks, quota accounting, database transactions, Kafka partitioning, or provider telemetry freshness.

Increasing replica count may not increase throughput if workers contend on the same locks or state. Confirm the concurrency and fencing model before horizontal scaling.

## 6. Correctness Under Load

Verify that:

- One workload cannot acquire conflicting active assignments.
- Resource allocations do not exceed eligible capacity.
- Gang-scheduling constraints are enforced atomically when required.
- Quota and fair-share rules remain valid.
- Retries are bounded and idempotent.
- Stale capacity is not used for unsafe placement.

## 7. Benchmark Scenarios

Test a small cluster, a large inventory, high contention, burst arrivals, many unschedulable workloads, provider failures, stale capacity, and recovery after backlog accumulation.

## 8. Optimization

Use measurements to tune candidate filtering, indexes, caching, batching, event partitioning, and concurrency. Preserve correctness and policy semantics while optimizing.

## 9. Reporting

Publish successful placements/sec, queue age, p95/p99 latency, resource utilization, rejection reasons, and correctness results for each test profile.
