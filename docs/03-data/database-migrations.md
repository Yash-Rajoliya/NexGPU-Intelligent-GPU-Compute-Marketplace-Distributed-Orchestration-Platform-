# Database Migration Strategy

## 1. Purpose

Define how database schema and data changes are versioned, deployed,
validated, and rolled back.

## 2. Source of Truth

Version-controlled migration files are the executable authority for database
schema changes. Architecture documents describe intent but do not replace
migration scripts.

Use one migration framework and a consistent naming convention per service.
For example:

    V001__create_workloads.sql
    V002__add_workload_state_index.sql

Do not reuse migration version numbers within the same migration history.

## 3. Migration Principles

- Keep migrations deterministic and reviewable.
- Avoid destructive changes in the same release that introduces replacements.
- Separate schema expansion, data backfill, application cutover, and cleanup.
- Make long-running operations observable.
- Test against the supported PostgreSQL version.
- Avoid assuming all services deploy simultaneously.

## 4. Expand-and-Contract

For a column rename or schema redesign:

1. Add the new column or structure.
2. Deploy code that can read compatible old and new representations.
3. Backfill existing records in bounded batches.
4. Switch writes and verify consistency.
5. Switch reads to the new representation.
6. Observe production behavior.
7. Remove the old column only in a later compatible release.

Use equivalent staged steps for event schemas and APIs.

## 5. Data Backfills

Backfills should be:
- Idempotent or safely resumable.
- Bounded by batch size and execution time.
- Rate-limited to protect production workloads.
- Observable through progress and error metrics.
- Verified using counts, checksums, and domain invariants.

Avoid holding long transactions across a large table when it could increase
lock contention, WAL growth, or replication lag.

## 6. Deployment Ordering

For each migration, specify:
- Compatible application versions
- Whether the change is online
- Lock and runtime expectations
- Required backfill
- Roll-forward plan
- Rollback limitations
- Monitoring and validation criteria

Deploy additive schema changes before deploying code that requires them.

## 7. Rollback

A schema rollback is not always safe after new data has been written.
Prefer a tested roll-forward fix for irreversible data changes. If rollback is
required, document how new data is preserved or transformed.

Never assume reverting application code automatically reverses a migration.

## 8. Constraints and Large Indexes

Before adding constraints, inspect existing data for violations. For large
tables, evaluate online index creation and staged constraint validation.
The exact syntax and locking behavior must be checked against the target
PostgreSQL version.

## 9. Migration Verification

CI and release checks should cover:
- Fresh database installation
- Upgrade from the previous supported version
- Migration ordering and checksums
- Constraint and index creation
- Representative query behavior
- Backfill correctness
- Recovery from an interrupted migration where applicable

## 10. Operational Controls

Use a controlled migration identity, record migration results, alert on
failures, and avoid allowing every application replica to race to perform
production schema changes unless the migration framework safely coordinates
execution.