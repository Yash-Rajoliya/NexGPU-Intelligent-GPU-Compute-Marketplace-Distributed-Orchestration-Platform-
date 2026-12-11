
# Service Ownership

## 1. Purpose

Define clear accountability for DGCM services and shared infrastructure.

## 2. Ownership Model

Every production service must have a primary owner, a backup owner, an operational contact, and an escalation path. A team name alone is insufficient unless the team has an active on-call mechanism.

| Component | Accountable domain | Key operational duties |
|---|---|---|
| API gateway | Platform/API | Routing, authentication enforcement, rate limits |
| Identity service | Identity | Users, providers, tokens, permissions |
| Workload service | Compute control plane | Workload lifecycle and admission |
| Marketplace service | Marketplace | Listings, bids, pricing, matching |
| Capacity service | Compute infrastructure | GPU inventory, health, capacity reporting |
| Scheduler service | Compute control plane | Placement, fairness, retries |
| Checkpoint service | Compute reliability | Snapshot metadata and recovery |
| Billing service | Finance/platform | Usage ledger, settlement, invoices |
| Prediction service | ML platform | Forecasting, model serving, model monitoring |
| Provider agent | Provider integration | Node telemetry, registration, secure reporting |
| Kubernetes/Ray runtimes | Runtime platform | Execution integration and runtime compatibility |
| PostgreSQL/Kafka/Redis | Data/platform | Availability, capacity, backup, recovery |

## 3. Required Ownership Metadata

Maintain a service catalog containing:

- Service name and repository path.
- Business and technical owner.
- On-call rotation and escalation contact.
- Production environments and regions.
- Upstream and downstream dependencies.
- Data classification and state ownership.
- SLOs, dashboards, and alert links.
- Deployment, rollback, and recovery runbooks.
- Backup, retention, and disaster-recovery requirements.

## 4. Responsibility Boundaries

- The **service owner** is accountable for service correctness, operability, and remediation.
- The **platform owner** maintains shared runtime and infrastructure capabilities.
- The **incident commander** coordinates response and communication during an incident.
- The **change approver** authorizes changes under the applicable change policy.
- The **security owner** handles security-risk decisions and security incident escalation.

One person may hold multiple roles in a small team, but critical actions should retain appropriate separation of duties.

## 5. Ownership Changes

When ownership changes, transfer dashboards, alerts, credentials administration, deployment access, known risks, open incidents, and pending remediation tasks. Confirm that the receiving owner acknowledges responsibility.

## 6. Review Cadence

Review ownership after major architecture changes, team changes, service launches, and production incidents. Remove stale contacts and revoke access that is no longer required.
