# Backup Strategy

## 1. Purpose

Define backup requirements for DGCM's authoritative data, configuration, and recovery artifacts.

## 2. Backup scope

Evaluate backup requirements for:

- PostgreSQL databases and transaction logs.
- Tenant and workload metadata.
- Marketplace and billing records.
- Checkpoint metadata and durable artifacts.
- Object-storage contents and versioning metadata.
- Infrastructure definitions and deployment configuration.
- Security audit records.
- Required schemas, event definitions, and migration history.
- Encryption-key recovery configuration and access procedures.

Secrets and key material require separate protection and recovery policies; ordinary backups must not expose them.

## 3. Backup types

Select a combination of:

- Full backups.
- Incremental or differential backups.
- Point-in-time database recovery.
- Object versioning or immutable snapshots.
- Configuration and infrastructure-as-code versioning.
- Replication to a separate failure domain.

Replication is not a substitute for backups because deletion and corruption may replicate as well.

## 4. Frequency and retention

Set backup frequency and retention based on approved RPO, data-change rate, restore performance, legal obligations, and storage cost.

Document retention by data class and ensure expiration policies do not delete records subject to a legal hold or an active incident investigation.

## 5. Protection

- Encrypt backup data and protect the corresponding keys.
- Restrict deletion and restore permissions.
- Separate backup administration from ordinary production administration.
- Use immutable or retention-locked storage where justified.
- Monitor failed, incomplete, and unusually small backups.
- Verify backup integrity and catalog metadata.
- Protect backup credentials against production account compromise.

## 6. Consistency

Define how related data is captured consistently. Database snapshots, event offsets, object versions, and schema versions may need coordinated metadata to support coherent restoration.

Document cross-service reconciliation requirements where a single atomic snapshot is impossible.

## 7. Monitoring

Alert on missed backup windows, failed exports, replication lag, retention drift, storage exhaustion, and integrity-check failures.

## 8. Validation criteria

- Backup completion and integrity are monitored.
- Backup permissions are reviewed.
- Restore tests demonstrate usable data.
- Retention and deletion rules are tested.
- Recovery-point metadata is recorded.
- Backup protection survives the failure scenarios it is designed to address.