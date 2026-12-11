
# Performance Benchmarks

## 1. Purpose

Define the benchmark catalog and reporting format used to compare DGCM performance across releases, environments, and architectural changes.

## 2. Benchmark Catalog

Maintain separate benchmarks for:

| Domain | Representative measurement |
|---|---|
| API | Successful requests/sec and p95/p99 latency |
| Marketplace | Bid acceptance and auction completion latency |
| Scheduler | Successful placements/sec and queue latency |
| Capacity ingestion | Applied updates/sec and freshness lag |
| GPU workloads | Application throughput and device utilization |
| Checkpointing | Durable checkpoint duration and effective throughput |
| Migration | Time to resume and application interruption |
| PostgreSQL | Transaction latency under representative concurrency |
| Kafka | Event processing rate and backlog recovery |
| Redis | Operation latency and backend-load reduction |
| Prediction | Inference latency and forecast quality |

## 3. Benchmark Specification

Every benchmark must define:

- Purpose and owner.
- Application revision and dependency versions.
- Hardware and environment.
- Dataset size and workload mix.
- Input rate, concurrency, and duration.
- Warm-up and measurement windows.
- Metrics, units, and aggregation.
- Correctness assertions.
- Pass/fail criteria.
- Known limitations and reproduction steps.

## 4. Reproducibility

Version test scripts, datasets or generators, configuration, and results. Record hardware differences and avoid comparing results from materially different environments without qualification.

## 5. Statistical Reporting

Report sample counts and latency percentiles alongside throughput and error rates. Repeat important benchmarks to understand variability. Distinguish a measured result from a target, estimate, or vendor specification.

## 6. Release Regression Checks

Run a fast benchmark subset for changes affecting critical paths and a broader suite for major releases or architecture changes.

Investigate regressions in tail latency, successful throughput, resource consumption, or correctness even when averages remain stable.

## 7. Benchmark Integrity

Avoid cherry-picking warm-up periods, excluding failures without explanation, or changing test conditions between baseline and candidate runs. Keep raw results where permitted so findings can be reproduced.

## 8. Reporting Template

For each run, record:

- Benchmark name and run identifier.
- Date, environment, revision, and hardware.
- Workload shape and concurrency.
- Successful throughput and latency percentiles.
- Error and retry rates.
- Resource utilization.
- Correctness results.
- Comparison with baseline and target.
- Follow-up actions and owner.

## 9. Governance

Service owners maintain their component benchmarks. Platform engineering maintains end-to-end benchmark profiles and ensures that performance objectives remain consistent with reliability and security requirements.
