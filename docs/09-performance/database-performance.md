
# Database Performance

## 1. Purpose

Measure and improve database performance for DGCM workload state, marketplace transactions, capacity records, checkpoints, billing, and identity data.

## 2. Key Metrics

- Query and transaction latency percentiles.
- Transactions and queries per second.
- Connection pool utilization.
- Lock waits, deadlocks, and long-running transactions.
- CPU, memory, storage throughput, and I/O latency.
- Cache hit behavior at the database layer.
- Index size, table growth, and query plans.
- Replication lag and recovery behavior.
- Failed transactions and connection errors.

## 3. Query Analysis

Identify expensive queries using database statistics and sampled query plans. Check filter selectivity, join behavior, sort operations, index use, row estimates, and data growth.

Avoid adding indexes without evaluating write amplification, storage cost, and migration impact.

## 4. Transaction Design

Keep transactions appropriately scoped. Avoid holding locks across slow network operations or long application computations. Use explicit concurrency control for conflicting workload assignments, reservations, and financial updates.

Correctness requirements take precedence over throughput improvements.

## 5. Connection Management

Use bounded connection pools, suitable connection timeouts, and predictable request concurrency. Pool sizes across all replicas must fit within the database's connection capacity. Increasing replicas can worsen saturation if total connections are not budgeted.

## 6. Schema and Index Changes

Review schema migrations and index changes before production. Estimate lock impact, table size, backfill duration, and compatibility with mixed application versions. Prefer staged or online techniques where supported by the database and workload.

## 7. Performance Tests

Use representative row counts, data distributions, concurrency, read/write ratios, and transaction contention. Include peak load, burst load, recovery after database interruption, and background maintenance activity.

## 8. Data Integrity

Benchmark transactional correctness under concurrency. Validate uniqueness, idempotency, tenant boundaries, reservation invariants, and billing ledger integrity. Never improve measured performance by disabling required durability or integrity constraints without an approved architecture decision.

## 9. Recovery Performance

Measure restart, failover, backup restoration, and replay/reconciliation duration separately from steady-state query performance.

## 10. Reporting

Record the workload profile, query/transaction latency, throughput, resource usage, lock contention, consistency results, and proposed remediation.
