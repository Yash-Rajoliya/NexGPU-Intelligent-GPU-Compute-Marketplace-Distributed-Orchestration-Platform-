
# Performance Overview

## 1. Purpose

Define how DGCM performance is measured, modeled, benchmarked, and improved across the control plane, marketplace, scheduler, provider infrastructure, and workload data plane.

## 2. Performance Objectives

Performance engineering should protect:

- API responsiveness and predictable error behavior.
- Timely workload admission and scheduling.
- Correct and timely marketplace listing, bid, and auction processing.
- Fresh capacity and provider-health information.
- Reliable checkpoint creation and restoration.
- Efficient GPU utilization without violating tenant or workload constraints.
- Stable database, Kafka, cache, network, and model-serving behavior.

Performance must not be improved by weakening authorization, data integrity, isolation, or durability guarantees.

## 3. Key Metrics

| Area | Example metrics |
|---|---|
| API | Request rate, p50/p95/p99 latency, error rate |
| Marketplace | Listings/sec, bids/sec, auction completion time |
| Scheduler | Scheduling decisions/sec, queue age, placement latency |
| Capacity ingestion | Updates/sec, freshness lag, rejected updates |
| Checkpointing | Effective throughput, duration, restore time, failure rate |
| GPU | Utilization, memory utilization, eligible capacity, idle time |
| Database | Query latency, connection saturation, lock waits, I/O |
| Kafka | Producer latency, consumer lag, processing rate |
| Cache | Hit rate, operation latency, eviction rate |
| Prediction | Inference latency, throughput, freshness, model error |

Define metric semantics consistently, including start/end timestamps, units, sampling intervals, and aggregation windows.

## 4. Measurement Principles

- Use representative workload mixes and realistic data distributions.
- Measure end-to-end latency as well as individual components.
- Report percentiles alongside averages.
- Separate steady-state, burst, cold-start, and failure-recovery behavior.
- Record concurrency, payload size, GPU type, region, software version, and environment.
- Measure correctness and error rate alongside speed.
- Repeat experiments and document variability.
- Distinguish measured values from estimates and targets.

## 5. Performance Budgeting

Assign latency and resource budgets to critical paths. For a synchronous request, component budgets must fit within the end-to-end objective, including network and serialization overhead. For asynchronous workflows, measure queue wait, processing time, and end-to-end completion separately.

## 6. Capacity and Load Testing

Establish expected normal load, peak load, burst duration, growth assumptions, and failure-mode load. Test saturation, queue growth, dependency degradation, and recovery after load is reduced. Define explicit stop conditions for tests that could affect shared infrastructure.

## 7. Optimization Workflow

1. Establish a baseline.
2. Identify the bottleneck using measurements.
3. Form a specific hypothesis.
4. Change one major variable at a time where feasible.
5. Repeat the benchmark.
6. Compare throughput, latency, resource consumption, correctness, and cost.
7. Retain the change only if the evidence supports it.
8. Document regression thresholds and ongoing monitoring.

## 8. Reporting

Performance reports should include environment, workload, test duration, concurrency, sample count, warm-up method, percentiles, errors, resource usage, and known limitations.

## 9. Ownership

Service owners define and maintain component-level budgets. The platform team coordinates cross-service capacity and load tests. Changes to performance targets should be reviewed against SLOs, cost, reliability, and tenant impact.
