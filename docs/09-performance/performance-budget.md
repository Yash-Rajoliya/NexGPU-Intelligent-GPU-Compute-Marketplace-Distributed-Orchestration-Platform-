
# Performance Budget

## 1. Purpose

Define how DGCM assigns latency, throughput, and resource budgets to end-to-end operations and their component dependencies.

## 2. Budget Types

Maintain separate budgets for:

- API response latency.
- Submission-to-placement latency.
- Submission-to-execution latency.
- Auction completion.
- Capacity update propagation.
- Checkpoint and restore.
- Migration and recovery.
- Prediction inference and freshness.
- CPU, memory, database connections, event throughput, and network usage.

## 3. Latency Budgeting

For a synchronous request, define:

\[
T_{\text{total}} =
T_{\text{gateway}} +
T_{\text{service}} +
T_{\text{dependency}} +
T_{\text{network}} +
T_{\text{queueing}}
\]

This is a conceptual decomposition; some phases may overlap. Instrument real traces to avoid double-counting.

Allocate component budgets so that the complete request can meet its end-to-end objective under the defined operating conditions.

## 4. Percentiles

An end-to-end p99 is not generally obtained by adding each component's p99. Component latencies are correlated and may overlap. Validate the end-to-end percentile directly with traces and representative tests.

## 5. Resource Budgets

Define resource ceilings or planning envelopes for CPU, memory, GPU capacity, database connections, Kafka partitions and throughput, cache memory, object storage, and network bandwidth.

Include rolling-deployment overhead and failure headroom.

## 6. Budget Ownership

Each service owner maintains component budgets and regression tests. The platform owner coordinates end-to-end budgets and cross-service dependencies. Product owners define acceptable user-visible behavior.

## 7. Exhaustion and Trade-Offs

When a budget is exceeded, identify whether the cause is queueing, dependency latency, resource saturation, retries, or insufficient capacity.

Do not fix latency by removing required authorization, durability, or consistency controls. Evaluate whether a bounded asynchronous workflow is appropriate for operations that do not require synchronous completion.

## 8. Monitoring

Instrument the budget's start and end points. Track percentiles, error rates, resource saturation, and time spent in dependencies. Alert on sustained degradation or budget consumption that threatens the end-to-end objective.

## 9. Change Management

Review budgets after architectural changes, workload-mix changes, new dependencies, and major releases. Document target revisions and the evidence supporting any change.
