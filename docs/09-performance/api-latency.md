
# API Latency

## 1. Purpose

Define how DGCM API latency is measured, budgeted, and improved.

## 2. Measurement Boundaries

Measure client-observed latency and server-side latency separately. Record time spent in the gateway, authentication, service logic, database, cache, messaging calls, and downstream dependencies.

For asynchronous APIs, distinguish response latency from eventual operation completion.

## 3. Percentiles and Error Rates

Report p50, p95, and p99 latency with request volume and error rate. Averages alone can hide tail latency. Ensure the sample size is sufficient for the percentile being reported.

Segment by endpoint, method, response code, region, tenant class where appropriate, and request size.

## 4. Latency Budget

Allocate an end-to-end budget across gateway processing, service execution, dependencies, and network overhead. Avoid allocating the entire budget to individual components independently.

Include authentication and authorization checks; they are not optional performance overhead to remove.

## 5. Diagnostic Signals

- Request duration and timeout rate.
- CPU throttling, memory pressure, and garbage collection.
- Connection pool usage and database query latency.
- Cache hit/miss rate and eviction behavior.
- Kafka producer latency where synchronous publishing is used.
- Downstream API latency.
- Retries, queueing, and connection establishment.
- Payload size and serialization overhead.

## 6. Benchmark Design

Use representative request mixes, realistic data volumes, warm-up, sustained load, and burst tests. Include cold starts and dependency degradation where relevant. Measure correctness and authorization behavior alongside latency.

## 7. Optimization Options

Consider query/index tuning, connection reuse, payload reduction, caching with explicit consistency rules, bounded concurrency, asynchronous processing, and removal of unnecessary serial dependency calls.

Do not cache authorization-sensitive results without appropriate identity and invalidation controls.

## 8. Regression Policy

Define service-specific thresholds based on SLOs and baseline evidence. Block or investigate releases that materially worsen tail latency or error rates.

## 9. Reporting

Record test environment, request mix, concurrency, successful request rate, p50/p95/p99, errors, and component-level bottlenecks.
