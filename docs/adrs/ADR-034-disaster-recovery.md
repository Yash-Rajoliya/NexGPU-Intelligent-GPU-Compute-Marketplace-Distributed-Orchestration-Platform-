# ADR-034: Disaster Recovery

- **Status:** Proposed
- **Decision owners:** SRE, Data Platform, and Security
- **Date:** 2026-10-13

## Context

A regional outage, data-store failure, accidental deletion, security incident, or infrastructure misconfiguration may make parts of the marketplace unavailable or cause data loss. Recovery must restore not only application availability but also consistent workload ownership, capacity reservations, checkpoint metadata, billing state, and event processing.

## Decision

Adopt a **documented, tested disaster-recovery strategy based on explicit recovery objectives and data ownership**.

For each critical service and data store, define:
- Recovery time objective (RTO).
- Recovery point objective (RPO).
- Backup and replication method.
- Restore dependencies and ordering.
- Recovery owner and escalation path.
- Data validation and reconciliation steps.
- Criteria for declaring recovery complete.

Do not assign numerical RTO or RPO guarantees until they have been approved and validated through representative recovery exercises.

## Recovery architecture

- Maintain protected backups for authoritative databases and essential configuration.
- Use replication where it supports the service's availability and recovery requirements.
- Store checkpoint payloads separately from checkpoint metadata and test their joint recovery.
- Preserve event schemas, infrastructure definitions, and deployment artifacts needed to rebuild services.
- Keep backup access credentials separate from ordinary application credentials.
- Protect backup retention and deletion controls against compromised production credentials.

## Recovery procedure

1. Declare the incident and identify the affected failure domain.
2. Determine whether recovery in place, regional failover, or restore from backup is appropriate.
3. Fence unsafe writers and prevent conflicting active ownership.
4. Restore infrastructure, identity, databases, messaging, and storage in dependency order.
5. Validate database integrity and schema versions.
6. Reconcile workload execution state, reservations, checkpoint references, and billing records.
7. Resume event consumers from verified positions or rebuild derived projections.
8. Re-enable scheduling and provider capacity in controlled stages.
9. Validate tenant access, critical APIs, and monitoring.
10. Record data loss, recovery duration, and follow-up actions.

## Alternatives considered

1. **Backups without tested restores:** Rejected because backup existence does not prove recoverability.
2. **Synchronous multi-region operation for all data:** May improve some recovery characteristics but adds latency and coordination complexity.
3. **Service-specific recovery plans with periodic exercises:** Chosen to align recovery controls with service criticality.

## Security and integrity

Backups must be encrypted, access-controlled, monitored, and protected against unauthorized alteration. Restore environments must not expose recovered tenant data to unauthorized identities. A security-related recovery may require credential rotation and forensic preservation before normal operations resume.

## Consequences

### Positive
- Recovery responsibilities and objectives become explicit.
- Regular exercises expose missing dependencies and unsafe assumptions.
- Reconciliation protects business correctness after restoration.

### Negative
- Replication, backup retention, and exercises incur cost.
- Recovery can require temporary reductions in platform functionality.
- Cross-system reconciliation is operationally complex.

## Validation criteria

- Restore exercises measure actual RTO and RPO against approved objectives.
- Checkpoint objects and metadata are recovered consistently.
- Event replay does not create duplicate billing or workload operations.
- Recovery access is audited and least-privileged.
- Findings from each exercise are assigned owners and tracked to closure.