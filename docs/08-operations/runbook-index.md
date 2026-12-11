
# Runbook Index

## 1. Purpose

Provide a single entry point for operational procedures in the DGCM documentation set.

## 2. Operations Foundations

| Runbook or document | Path | Use when |
|---|---|---|
| Operations overview | `docs/08-operations/operations-overview.md` | Establishing the operational model |
| Service ownership | `docs/08-operations/service-ownership.md` | Finding accountable service owners |
| Environment management | `docs/08-operations/environment-management.md` | Provisioning or decommissioning environments |
| Configuration management | `docs/08-operations/configuration-management.md` | Changing runtime configuration |
| Secrets operations | `docs/08-operations/secrets-operations.md` | Creating, rotating, or revoking credentials |
| On-call operations | `docs/08-operations/on-call.md` | Responding to pages and handing over incidents |
| Incident management | `docs/08-operations/incident-management.md` | Coordinating a service incident |
| Disaster-recovery operations | `docs/08-operations/disaster-recovery-operations.md` | Recovering from major outages |
| Operational checklists | `docs/08-operations/operational-checklists.md` | Routine, deployment, and recovery checks |

## 3. Provider and Infrastructure Runbooks

| Runbook | Path |
|---|---|
| Provider onboarding | `docs/08-operations/provider-onboarding-runbook.md` |
| Provider offboarding | `docs/08-operations/provider-offboarding-runbook.md` |
| Cluster registration | `docs/08-operations/cluster-registration-runbook.md` |
| GPU failure | `docs/08-operations/gpu-failure-runbook.md` |
| Node failure | `docs/08-operations/node-failure-runbook.md` |
| Capacity operations | `docs/08-operations/capacity-operations-runbook.md` |
| Database operations | `docs/08-operations/database-operations-runbook.md` |
| Kafka operations | `docs/08-operations/kafka-operations-runbook.md` |

## 4. Service and Workload Incidents

| Runbook | Path |
|---|---|
| Scheduler failure | `docs/08-operations/scheduler-failure-runbook.md` |
| Marketplace incident | `docs/08-operations/marketplace-incident-runbook.md` |
| Checkpoint and migration | `docs/08-operations/checkpoint-migration-runbook.md` |
| Regional failover | `docs/08-operations/regional-failover-runbook.md` |
| Stuck workload | `docs/08-operations/workload-stuck-runbook.md` |

## 5. Release Operations

| Runbook | Path |
|---|---|
| Deployment | `docs/08-operations/deployment-runbook.md` |
| Rollback | `docs/08-operations/rollback-runbook.md` |

## 6. Reliability References

Consult `docs/07-reliability/` for availability objectives, component-failure behavior, recovery models, disaster recovery, and chaos-engineering practices.

## 7. Performance References

Consult `docs/09-performance/` for capacity estimation, throughput, latency, GPU utilization, data-platform performance, checkpointing, and prediction performance.

## 8. Runbook Maintenance

Each operational runbook should have a service owner, last-reviewed date, escalation path, and links to live dashboards and alert definitions. Verify paths when new files are added or moved. Validate all commands and automation in a safe environment before production use.

This index describes the intended documentation layout; it does not prove that corresponding dashboards, alert rules, or automation have been deployed.
