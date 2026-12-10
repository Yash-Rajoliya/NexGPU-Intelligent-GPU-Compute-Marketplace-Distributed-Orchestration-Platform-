
# Latency Requirements

## 1. Objective

Define measurable response-time expectations for public APIs, marketplace discovery, workload admission, scheduling decisions, capacity ingestion, and asynchronous processing.

## 2. Measurement Rules

- Report p50, p95, and p99 latency where sample volume permits.
- Measure server-side processing separately from end-to-end client latency.
- Separate successful responses from errors and timeouts.
- Identify the test environment, concurrency, request mix, payload sizes, and data volume.
- Do not combine scheduling latency with time spent waiting for capacity or executing a workload.
- Record cold-start and warm-path measurements separately where relevant.

## 3. Candidate Targets

The following are initial design targets to validate, not measured performance claims.

| Operation | Candidate target |
|---|---|
| Read-only public API | p95 ≤ 200 ms |
| Workload submission validation | p95 ≤ 500 ms, excluding external execution |
| Marketplace discovery | p95 ≤ 500 ms for bounded queries |
| Admission decision | p95 ≤ 1 s, excluding external policy dependencies |
| Scheduling decision | p95 ≤ 2 s for a bounded candidate set |
| Capacity report acceptance | p95 ≤ 500 ms for a bounded payload |
| Internal synchronous service call | p95 ≤ 100 ms when no external I/O is required |

These values must be revised after profiling and representative load testing.

## 4. Requirements

- **LAT-001 (P0):** Each critical API shall have a documented latency objective.
- **LAT-002 (P0):** Requests shall have bounded timeouts.
- **LAT-003 (P0):** End-to-end timeout budgets shall account for downstream calls and retries.
- **LAT-004 (P0):** A request shall not synchronously wait for workload execution completion unless the API explicitly defines that behavior.
- **LAT-005 (P1):** Marketplace queries shall use bounded pagination and query limits.
- **LAT-006 (P1):** Scheduling shall have explicit limits for candidate evaluation and optimization time.
- **LAT-007 (P1):** Latency metrics shall be segmented by operation and outcome.
- **LAT-008 (P1):** Background analytics and prediction workloads shall be isolated from latency-critical paths.

## 5. Timeout Budgeting

A request timeout must cover:
1. Gateway processing.
2. Authentication and authorization.
3. Domain validation.
4. Required downstream calls.
5. Persistence and response serialization.

Retries consume the same end-to-end budget; they must not restart the clock indefinitely. Operations that can exceed the request budget should become asynchronous workflows with durable status.

## 6. Verification

Run baseline, steady-state, peak, burst, and saturation tests. Record tail latency, errors, resource consumption, queue depth, and dependency latency. A target is considered verified only for the stated test conditions.
