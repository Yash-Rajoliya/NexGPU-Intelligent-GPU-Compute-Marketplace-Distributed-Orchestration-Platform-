# Database Indexing Strategy

## 1. Purpose

Define a disciplined approach to indexes for transactional queries, queue
polling, time-ordered history, and tenant-scoped access.

## 2. Principles

- Add indexes to support measured query patterns.
- Prefer indexes aligned with filter and ordering predicates.
- Avoid indexing every column by default.
- Evaluate write amplification, storage, and maintenance costs.
- Use production-like data volume for performance validation.
- Treat index changes as version-controlled migrations.

## 3. Common Query Patterns

| Query pattern | Candidate index |
|---|---|
| Tenant workload list by newest | `(tenant_id, created_at DESC)` |
| Tenant workload by state | `(tenant_id, state, created_at DESC)` |
| Pending workloads by priority | `(state, priority, created_at)` |
| Cluster nodes by state | `(cluster_id, node_state)` |
| GPUs by node and state | `(node_id, device_state)` |
| Marketplace listings by region/profile/state | `(region, gpu_profile, listing_state)` |
| Latest price by region/profile | `(region, gpu_profile, effective_at DESC)` |
| Checkpoints for workload | `(tenant_id, workload_id, created_at DESC)` |
| Usage by tenant and time | `(tenant_id, usage_started_at DESC)` |
| Invoice history | `(tenant_id, invoice_state, issued_at DESC)` |
| Recent scheduling attempts | `(workload_id, started_at DESC)` |

These are candidates, not a requirement to create every index exactly as shown.
Column names and sort direction must match the actual schema and query plans.

## 4. Unique Constraints

Prefer database-enforced uniqueness for invariants such as:
- Tenant-scoped idempotency keys
- Workload attempt numbers within a workload
- Stable provider resource references within their owner scope
- Event processing identities where stored
- Invoice numbers within their defined legal or account scope

Define null behavior and key scope explicitly.

## 5. Partial Indexes

Consider partial indexes for frequently queried subsets, such as active
reservations or pending workloads. Keep predicates aligned with the query
predicate so the database can use the index.

Example concept:

    CREATE INDEX idx_active_reservations
    ON resource_reservations (expires_at)
    WHERE reservation_state IN ('PENDING', 'HELD', 'COMMITTED');

Adapt the predicate and state values to the implemented schema before use.

## 6. JSON and Composite Data

Use JSON fields for flexible, versioned metadata only when justified. If a
field becomes a frequent filter or join key, consider a normalized column,
generated column, or suitable expression index.

Do not use opaque JSON documents as a substitute for important constraints.

## 7. Index Validation

For important queries:
1. Capture the representative query.
2. Use `EXPLAIN (ANALYZE, BUFFERS)` in a safe test environment.
3. Compare estimated and actual row counts.
4. Inspect sort, scan, and join operations.
5. Measure write latency and index size.
6. Recheck after schema or workload changes.

## 8. Operations

Monitor slow queries, index bloat, cache hit ratios, lock contention, and
autovacuum behavior. Avoid building large indexes during peak load without
an approved online-migration plan.