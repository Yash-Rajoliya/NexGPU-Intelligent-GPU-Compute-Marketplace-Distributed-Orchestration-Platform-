# Database Failure

## 1. Purpose

Define the response to database outages, failover, corruption, connection exhaustion, and data inconsistency.

## 2. Critical data

DGCM databases may contain workload lifecycle state, capacity reservations, tenant and provider records, marketplace transactions, checkpoint metadata, and billing records. Identify authoritative stores and ownership for each entity.

## 3. Failure modes

- Database process or instance unavailable.
- Primary failover or connection interruption.
- Connection pool exhaustion.
- Slow queries, lock contention, or storage exhaustion.
- Replication lag or replica unavailability.
- Failed migrations or incompatible schema changes.
- Corruption, accidental deletion, or unauthorized modification.

## 4. Application behavior

- Set database connection and query timeouts.
- Use bounded connection pools and monitor pool saturation.
- Retry only operations with a safe retry strategy.
- Use transactions for related changes within the same database.
- Enforce uniqueness and state-transition constraints in the database.
- Avoid acknowledging durable writes before the required transaction commits.
- Do not use a lagging read replica for decisions that require current allocation or billing state.

## 5. Failover

Use the database platform's supported failover mechanism. Validate that the promoted primary is authoritative and that application connection pools reconnect safely.

During failover, pause operations that require unavailable authoritative state. Do not create a second independent writer unless the database architecture explicitly supports it.

## 6. Recovery and reconciliation

After service returns:

1. Verify database health and replication status.
2. Inspect failed transactions and ambiguous requests.
3. Reconcile workload, reservation, checkpoint, and billing records against related systems.
4. Replay eligible operations idempotently.
5. Check migration and schema compatibility.
6. Resume traffic gradually.

## 7. Backup and corruption response

Protect backups from ordinary production credentials and accidental deletion. For suspected corruption, preserve evidence, determine the recovery point, restore into an isolated environment, validate integrity, and follow an approved cutover procedure.

## 8. Validation criteria

- Failover does not permit conflicting writers.
- Transactional invariants survive interrupted requests.
- Connection exhaustion is bounded and observable.
- Recovery procedures preserve billing and allocation correctness.
- Backups are periodically restored and verified.