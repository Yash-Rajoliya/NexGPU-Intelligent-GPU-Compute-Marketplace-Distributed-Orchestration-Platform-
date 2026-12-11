
# Database Operations Runbook

## 1. Purpose

Safely diagnose and recover DGCM database performance, availability, and data-integrity incidents.

## 2. Initial Assessment

Check database reachability, connection pool saturation, query latency, transaction failures, lock waits, deadlocks, storage capacity, CPU/memory pressure, replication health, and recent schema or deployment changes.

Identify the affected database, service, region, and data domain before making changes.

## 3. High Latency or Connection Exhaustion

1. Check connection pool metrics and active database sessions.
2. Identify expensive queries, long-running transactions, lock contention, and unexpected traffic.
3. Compare symptoms with recent releases and configuration changes.
4. Reduce nonessential load through approved controls if needed.
5. Apply a reviewed query/index/configuration change or roll back a confirmed faulty release.
6. Verify that the change improves latency without introducing data-integrity issues.

Do not terminate sessions indiscriminately; assess transaction and recovery impact first.

## 4. Database Unavailability

- Confirm whether the failure affects one service, one database, or the entire database platform.
- Follow the database provider's documented recovery or failover procedure.
- Prevent conflicting writers and split-brain operation.
- Verify the promoted instance and recovery point before reopening writes.
- Reconcile in-flight operations and application retries.

## 5. Migration Incidents

Stop further rollout if a migration fails or creates an unexpected schema state. Inspect the migration history and actual schema. Use the documented forward-fix or rollback plan. Never assume a schema rollback is safe after data has been written in the new format.

## 6. Backup and Restore

Use the approved backup procedure and validate backup freshness, retention, and recoverability. For restore operations, establish the target recovery point, isolate the restore environment, verify integrity, and obtain approval before directing production traffic to restored data.

## 7. Integrity and Reconciliation

For workload assignments, reservations, checkpoints, and billing ledger records, compare durable records and related event history. Do not silently rewrite financial or audit records; use approved reconciliation workflows.

## 8. Recovery Validation

Confirm database health, application connectivity, replication state, query performance, and consistency of critical business records.

## 9. Closure

Document the failure, data-loss assessment, recovery point if relevant, schema changes, customer impact, and corrective actions.
