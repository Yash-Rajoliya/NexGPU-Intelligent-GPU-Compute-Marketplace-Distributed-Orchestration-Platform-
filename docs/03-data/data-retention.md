# Data Retention Policy

## 1. Purpose

Define how retention periods are assigned, enforced, and audited across
transactional records, telemetry, events, and stored artifacts.

## 2. Policy Principles

- Assign a retention class to each data category.
- Retain data only for an approved operational, contractual, legal, or
  security purpose.
- Apply legal holds before automated deletion.
- Distinguish primary records from backups and derived copies.
- Document exceptions and obtain the required approval.
- Verify deletion jobs and alert on repeated failures.

## 3. Retention Classes

| Class | Typical examples | Policy requirement |
|---|---|---|
| Identity | User profile, memberships | Account lifecycle and legal requirements |
| Operational | Workload and scheduling state | Support, recovery, and audit needs |
| Financial | Usage, ledger, invoice | Applicable financial and statutory requirements |
| Security audit | Access and administrative actions | Approved security and compliance policy |
| Telemetry | Metrics, logs, health samples | Incident response and monitoring requirements |
| Event log | Kafka records and DLQ entries | Replay, recovery, and privacy requirements |
| Checkpoint artifacts | GPU memory/model state and related files | User contract, storage cost, restore needs |
| Derived data | Search indexes, forecasts, aggregates | Source-data policy and reproducibility needs |

This document does not prescribe universal numeric retention periods. Exact
durations must be set by the product, legal, security, and operations owners
for the applicable jurisdiction and customer contract.

## 4. Expiry Metadata

Where appropriate, store:
- `created_at`
- `retention_until`
- `deletion_state`
- `legal_hold`
- `deletion_requested_at`
- `deleted_at`

Do not rely solely on timestamps supplied by an untrusted client.

## 5. Enforcement

Use scheduled cleanup jobs, lifecycle rules in object storage, Kafka retention
settings, log rotation, and database archival or deletion procedures.

Each automated process must have:
- A documented selection predicate
- Bounded batch sizes
- Retry and error handling
- Metrics for processed, skipped, and failed records
- An audit trail
- A dry-run or review mode where deletion risk warrants it

## 6. Backups and Replicas

Define backup expiry independently. Expired data may remain in a protected
backup until that backup reaches its scheduled expiry. Document how a restore
avoids unintentionally reintroducing data that was legitimately deleted after
the backup was taken.

## 7. Kafka and Dead-Letter Queues

Retention must balance replay needs with data minimization. Restrict access to
dead-letter queues, avoid storing unnecessary sensitive payloads, and define
a controlled process for deleting or redacting records where supported.

## 8. Checkpoint Retention

Checkpoint expiry must account for active restores, workload recovery policy,
customer agreements, and legal holds. Delete metadata and artifacts using a
tracked workflow; do not leave unbounded orphan objects.

## 9. Review

Review retention rules when data usage, law, contracts, incident requirements,
or storage architecture changes. Test deletion behavior during disaster
recovery exercises.