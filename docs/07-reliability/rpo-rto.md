# Recovery Point Objective and Recovery Time Objective

## 1. Purpose

Define how DGCM establishes and validates recovery objectives for critical data and services.

## 2. Definitions

- **Recovery Point Objective (RPO):** the maximum acceptable data-loss window, expressed as time.
- **Recovery Time Objective (RTO):** the target maximum time to restore a defined service or capability after a disruption.

An RPO is not simply the backup interval. Actual recoverability depends on successful backups, replication lag, transaction consistency, and available recovery procedures.

An RTO must specify which capability is restored and what constitutes usable service.

## 3. Candidate objectives

The following are illustrative planning values, not approved DGCM commitments.

| Data or capability | Illustrative RPO | Illustrative RTO |
|---|---:|---:|
| Identity and tenant records | 5 minutes | 60 minutes |
| Workload and reservation state | 1 minute | 30 minutes |
| Marketplace bids and transactions | 1 minute | 60 minutes |
| Billing and usage records | 1 minute | 60 minutes |
| Checkpoint metadata | 5 minutes | 60 minutes |
| Checkpoint artifacts | Based on checkpoint replication policy | Based on artifact size and restore throughput |
| Critical control-plane APIs | Not applicable by itself | 30 minutes |
| Regional workload recovery | Workload-specific | Workload-specific |

These values must be adjusted based on actual architecture, service criticality, replication design, and recovery-test evidence.

## 4. Objective definition

For each capability, document:

- Business impact of downtime and data loss.
- Authoritative data store.
- Backup and replication method.
- Recovery dependencies.
- Target RPO and RTO.
- Measurement start and stop conditions.
- Validation procedure.
- Accountable owner.

## 5. Measurement

Measure RPO using the newest recoverable, consistent point compared with the last confirmed durable operation before failure.

Measure RTO from the declared or objectively detected incident start to restoration of the specified usable capability. Include dependency restoration, reconciliation, security checks, and traffic validation where required.

Report observed results separately from targets.

## 6. Trade-offs

Lower RPO may require more frequent durable replication, transaction-log retention, or coordinated recovery metadata. Lower RTO may require standby infrastructure, tested automation, sufficient spare GPU capacity, and rapid credential recovery.

Do not promise a recovery target that depends on unavailable provider capacity or untested cross-region consistency.

## 7. Validation

Perform scheduled restore and failover exercises. Capture recovery-point timestamps, recovered transaction identifiers, service restoration time, data discrepancies, and manual intervention.

## 8. Governance

Business and engineering owners must approve objectives. Reassess them after material workload, data, provider, regulatory, or infrastructure changes.