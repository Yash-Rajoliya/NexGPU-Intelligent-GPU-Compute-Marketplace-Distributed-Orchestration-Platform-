# Backup and Restore Strategy

## 1. Purpose

Define backup, recovery, and restoration expectations for the marketplace's
authoritative data stores and stored artifacts.

## 2. Recovery Objectives

Each production service must define:
- Recovery Point Objective (RPO): maximum acceptable data loss.
- Recovery Time Objective (RTO): target time to restore service.
- Backup frequency and retention.
- Required consistency between dependent systems.
- Restoration owner and escalation path.

Numeric RPO/RTO values must be agreed by the service owner and business
stakeholders rather than assumed by this document.

## 3. Systems in Scope

| System | Protection strategy |
|---|---|
| PostgreSQL | Managed backups, point-in-time recovery where available, restore tests |
| Kafka | Replication plus explicit retention and recovery design |
| Redis | Persistence only where required; rebuild cache where possible |
| Object storage | Versioning or replication where justified; checksum verification |
| Model artifacts | Immutable versioned artifacts and provenance |
| Metrics and logs | Backend-specific snapshots and retention policy |
| Configuration and secrets | Protected backup or controlled recreation procedures |

Replication is not a substitute for backups; accidental deletion and corruption
can propagate to replicas.

## 4. PostgreSQL

Define and test:
- Base backup schedule
- WAL archival and point-in-time recovery, if supported
- Backup encryption and access controls
- Cross-zone or cross-region recovery where required
- Database and schema compatibility
- Restore ordering for dependent services

Validate backup completion and age continuously.

## 5. Object Storage

Checkpoint artifacts should have stable metadata references, checksums, and
a documented replication policy. Verify that restored metadata points to
available artifacts and that artifact checksums match the manifest.

Avoid assuming that a database backup and object-storage snapshot represent
the same instant. Use versioned manifests, immutable artifact references, or
a documented recovery reconciliation procedure.

## 6. Recovery Procedure

1. Declare the incident and select the approved recovery point.
2. Isolate damaged systems to prevent further writes.
3. Restore infrastructure, secrets, and dependencies in a controlled order.
4. Restore databases and validate schema versions.
5. Restore or verify object artifacts.
6. Resume event consumers using the approved offsets and replay plan.
7. Reconcile workloads, attempts, reservations, checkpoints, and billing.
8. Validate tenant access and critical invariants.
9. Resume traffic gradually and monitor error rates and lag.
10. Document recovery time, data loss, and follow-up actions.

## 7. Cross-System Consistency

Recovery may expose records whose related event, artifact, or remote operation
was not committed at the same time. Use idempotent replay and reconciliation
rather than assuming every system shares a transaction boundary.

Never create a second billable execution or duplicate ledger posting during
recovery. Reconcile source event IDs, attempt generations, and reservation
identities before resuming metering.

## 8. Access and Security

Encrypt backups, restrict restore permissions, audit access, and protect
backup credentials separately from application credentials. Test that a
restored environment does not expose production secrets or tenant data to
unauthorized users.

## 9. Restore Testing

Perform scheduled restore exercises. Capture:
- Backup selected and backup age
- Restore duration
- Data integrity checks
- Application smoke-test results
- Reconciliation results
- Measured RPO and RTO
- Unresolved issues

A backup is not considered operationally reliable until restoration has been
demonstrated.