
# Bottleneck Analysis

## 1. Purpose

Provide a repeatable method for finding and resolving DGCM performance bottlenecks.

## 2. Symptoms

Common signals include:

- Rising p95/p99 latency.
- Reduced successful throughput.
- Increasing queue age or backlog.
- High CPU, memory, GPU, disk, or network saturation.
- Database lock waits or exhausted connection pools.
- Kafka lag or uneven partition load.
- Checkpoint or migration delays.
- Growing placement rejection rates.
- Stale capacity or prediction outputs.

A symptom is evidence to investigate, not proof of root cause.

## 3. Investigation Workflow

1. Define the affected user-visible operation.
2. Establish the time window and impact.
3. Compare the current behavior with a known baseline.
4. Trace the operation across service boundaries.
5. Identify queueing, compute, I/O, network, and dependency time.
6. Correlate service telemetry with infrastructure metrics.
7. Form a falsifiable bottleneck hypothesis.
8. Test the hypothesis in a controlled environment.
9. Apply the smallest safe change.
10. Re-measure and verify correctness.
11. Document findings and monitor for regression.

## 4. Common Bottleneck Categories

### Application

CPU saturation, inefficient algorithms, serialization, garbage collection, thread-pool exhaustion, or excessive retries.

### Database

Slow queries, missing or unsuitable indexes, lock contention, long transactions, connection saturation, or storage latency.

### Messaging

Hot partitions, insufficient consumer parallelism, slow event handlers, frequent rebalances, or retry amplification.

### Cache

Low hit rate, hot keys, memory pressure, invalidation delays, or cache stampedes.

### GPU Workloads

GPU memory constraints, poor batch utilization, data-loading stalls, incompatible placement, or fragmentation.

### Network and Storage

Bandwidth saturation, packet loss, cross-region traffic, storage throttling, or oversized transfers.

### Architecture and Coordination

Serialized scheduling decisions, shared-state contention, synchronous dependency chains, or inconsistent cache/state assumptions.

## 5. Evidence Requirements

Capture traces, metrics, logs, query plans, event identifiers, resource profiles, workload shape, and exact software/configuration revisions. Protect sensitive data and tenant isolation during investigation.

## 6. Prioritization

Rank issues by user impact, correctness risk, recurrence, scope, and cost of mitigation. Address correctness or security violations before optimizing throughput.

## 7. Verification

Compare baseline and post-change latency percentiles, successful throughput, error rates, resource usage, and business invariants. A change is not proven beneficial merely because one metric improves.

## 8. Closure

Record the root cause or remaining uncertainty, evidence, remediation, owner, follow-up tasks, and any alert or benchmark changes needed to prevent recurrence.
