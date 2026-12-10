
# Scope and Boundaries

## 1. In Scope

### Platform control plane

- Identity, tenant, and provider management.
- Workload submission and lifecycle state.
- GPU capacity inventory and health metadata.
- Marketplace listings, pricing, bids, and reservations according to supported policy.
- Scheduling decisions and resource reservations.
- Checkpoint orchestration and eligible recovery workflows.
- Usage metering, billing records, and settlement workflows.
- Capacity and demand prediction.
- Operator visibility, auditability, and incident support.

### User interfaces

- Web console for workload owners.
- Provider console for capacity contributors.
- Operator console for platform administration and incident investigation.

### Integrations

- Provider agent.
- Kubernetes scheduler/runtime integration.
- Ray integration.
- Relational database, event broker, cache, and object storage.
- Monitoring, logging, and tracing systems.

## 2. Out of Scope Unless Explicitly Added

- Hardware manufacturing and physical data-center management.
- Guaranteed hardware attestation across all providers.
- Universal support for arbitrary GPU devices or execution frameworks.
- Transparent migration of any process between any two hosts.
- Automatic legal or tax determination for every jurisdiction.
- Guaranteed zero downtime or zero data loss.
- Unrestricted execution of privileged tenant containers.
- Guaranteed predictions of capacity, job duration, or market prices.
- Certification or regulatory approval merely from architectural documentation.

## 3. Trust Boundaries

### Tenant boundary

Separates one tenant's identities, workloads, artifacts, usage records, and administrative actions from another tenant.

### Provider boundary

Separates platform control-plane responsibilities from provider-controlled infrastructure. Provider-reported information must be validated according to risk and policy.

### Runtime boundary

Separates control-plane services from workload execution. Tenant workloads must not inherit unrestricted access to host credentials, provider-agent privileges, or platform secrets.

### Service boundary

Each service validates inputs and authorization for its operations. A trusted gateway may establish identity context, but downstream services must authenticate the calling service and protect sensitive operations.

### Financial boundary

Usage metering, pricing, billing, and settlement records require provenance, controlled mutation, and reconciliation.

## 4. Responsibility Boundaries

| Component | Primary responsibility | Not solely responsible for |
|---|---|---|
| API Gateway | Entry-point routing and cross-cutting request controls | Domain authorization in every service |
| Identity Service | Identity, credentials, and authorization-related domain data | Runtime isolation |
| Capacity Service | Inventory and capacity state | Proving provider honesty |
| Marketplace Service | Listings, bids, and pricing policy | Actual workload execution |
| Scheduler Service | Placement and reservation decisions | Physical hardware correctness |
| Checkpoint Service | Checkpoint workflow and metadata | Universal application checkpoint compatibility |
| Billing Service | Usage-derived financial records | Guaranteeing raw telemetry is truthful |
| Provider agent | Provider-side observation and supported operations | Independent attestation of its host |
| Runtime integration | Applying execution operations | Marketplace financial policy |

## 5. External Dependencies

Databases, brokers, object storage, Kubernetes, Ray, provider hardware, and identity or observability integrations may fail independently. Their failure modes and contracts must be documented.

## 6. Boundary Changes

Any change that moves authoritative state between services, adds a new trust relationship, changes financial semantics, or expands workload privileges requires an architecture review and, where appropriate, an ADR.
