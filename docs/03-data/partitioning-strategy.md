# Database Partitioning Strategy

## 1. Purpose

Define when and how to partition high-volume data without weakening
transactional correctness.

## 2. Candidate Tables

Potential candidates include:
- Capacity and telemetry history
- Workload status history
- Scheduling attempt history
- Usage records
- Event-consumption audit records
- Time-bounded market snapshots

Partitioning should be driven by volume, retention, maintenance, and query
evidence rather than applied to every table.

## 3. Partitioning Options

- **Range partitioning:** suitable for time-based history and retention.
- **List partitioning:** suitable for a small, stable category set where
  justified.
- **Hash partitioning:** may distribute writes or lookups but complicates
  some retention and operational workflows.

Time-based range partitioning is a common starting point for large append-heavy
history tables.

## 4. Partition Key and Constraints

Choose a partition key compatible with common queries and retention operations.
In PostgreSQL, unique constraints and primary keys on partitioned tables
generally need to include the partition key. This can affect global uniqueness
requirements.

Before partitioning a table with a UUID primary key, decide how uniqueness is
enforced across partitions. Options may include a composite key, a separate
unpartitioned identity registry, or a different table design. Validate the
chosen approach against the target PostgreSQL version.

## 5. Retention

Dropping or detaching an expired partition can be more efficient than deleting
millions of rows individually. Before removing a partition:
- Confirm the retention boundary.
- Check legal holds and active references.
- Export or archive data if required.
- Confirm downstream projections no longer depend on it.
- Record the operation and verify completion.

## 6. Partition Management

Automate future-partition creation and monitor missing partitions. Define
a controlled default-partition policy, if one is used, and ensure rows are
moved into the intended partitions safely.

Do not rely on a default partition as a permanent substitute for partition
maintenance.

## 7. Query Design

Queries should include partition-key predicates where appropriate to enable
partition pruning. Validate pruning with `EXPLAIN`; a partitioned table alone
does not guarantee faster queries.

## 8. Migration and Rollback

For large tables:
1. Measure table size and write rate.
2. Test the target design with representative data.
3. Plan primary-key and foreign-key changes.
4. Define backfill and dual-write or cutover strategy if needed.
5. Validate row counts, checksums, and uniqueness.
6. Monitor write latency and lock duration.
7. Retain a rollback path until acceptance criteria pass.

## 9. Decision Gate

Adopt partitioning only when measured operational or query benefits justify
its added complexity. Document the chosen table, key, partition interval,
retention process, and uniqueness strategy in an ADR.