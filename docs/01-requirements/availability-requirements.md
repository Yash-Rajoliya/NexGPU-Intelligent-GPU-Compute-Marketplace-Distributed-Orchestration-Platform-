
# Availability Requirements

## 1. Objective

Define availability measurement and continuity requirements for platform APIs, scheduling, marketplace access, capacity ingestion, execution coordination, and billing.

## 2. Measurement

Availability must be calculated from a defined user-visible operation and measurement window.

A candidate formula is:

`Availability = successful eligible requests / total eligible requests`

The measurement policy must explicitly define excluded traffic, planned maintenance, client errors, dependency errors, timeouts, and partial failures. Exclusions must not hide genuine platform failures.

## 3. Proposed Initial Targets

These are planning targets, not contractual commitments.

| Capability | Candidate monthly availability |
|---|---:|
| Public API and identity-dependent access | 99.9% |
| Workload submission and status APIs | 99.9% |
| Marketplace discovery | 99.5% |
| Scheduling control path | 99.9% |
| Billing record access | 99.9% |

The final targets must reflect deployment topology, operational maturity, budget, and business commitments.

## 4. Functional Availability Requirements

- **AVL-001 (P0):** Health endpoints shall distinguish process health from readiness to serve critical requests.
- **AVL-002 (P0):** A service shall not report readiness when mandatory dependencies prevent it from safely handling its declared responsibilities.
- **AVL-003 (P0):** A failed service instance shall not permanently lose acknowledged durable business state.
- **AVL-004 (P0):** Retriable requests shall use idempotency or equivalent protections when repetition can create side effects.
- **AVL-005 (P0):** Dependency outages shall not cause unbounded retries or resource exhaustion.
- **AVL-006 (P1):** Stateless API replicas should support horizontal scaling and controlled replacement.
- **AVL-007 (P1):** Operator interfaces should communicate degraded capabilities and stale data rather than present misleading healthy states.

## 5. Degraded Modes

Where safe, the platform should continue read-only operations during partial outages. Examples include viewing previously persisted workload state while new scheduling is paused.

The platform must not allocate capacity based on stale data when freshness limits or reservation uncertainty make the decision unsafe.

Billing must preserve recorded evidence during dependency failures and avoid silently discarding usage records.

## 6. Dependencies

Availability planning must cover:
- PostgreSQL and database connection capacity.
- Kafka and event-consumer lag.
- Redis where used by critical paths.
- Object storage for artifacts and checkpoints.
- Kubernetes or Ray runtime endpoints.
- Provider agents, nodes, and external networks.
- DNS, ingress, certificates, and secret delivery.

## 7. Verification

Validate targets through synthetic probes, load tests, fault injection, dependency outage exercises, failover tests, and production monitoring. Publish actual measurements only after evidence is collected.
