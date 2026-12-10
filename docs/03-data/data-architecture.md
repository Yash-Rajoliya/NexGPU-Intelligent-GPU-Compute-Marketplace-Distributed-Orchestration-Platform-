# Data Architecture

## 1. Purpose

Define how the Dynamic GPU Cluster & AI Compute Marketplace stores, owns,
exchanges, protects, and retires platform data.

## 2. Design Goals

- Establish clear ownership for every persistent business entity.
- Keep transactional writes within the owning service.
- Separate operational state from analytical and historical data.
- Support tenant isolation and provider data boundaries.
- Preserve workload, billing, and scheduling auditability.
- Enable recovery without relying on caches or event replay alone.
- Minimize cross-service database coupling.

## 3. Logical Data Stores

| Store | Primary responsibility | Durability |
|---|---|---|
| PostgreSQL | Transactional records and authoritative state | Durable |
| Kafka | Asynchronous events and replay within retention | Retained event log |
| Redis | Cache, ephemeral coordination, rate limits | Rebuildable or bounded |
| Object storage | Checkpoint artifacts and large immutable objects | Durable, policy-controlled |
| Metrics backend | Time-series telemetry and service metrics | Retention-controlled |
| Search/analytics store | Optional derived query and analytical views | Rebuildable where possible |

PostgreSQL remains authoritative for business entities unless a specific
domain contract explicitly states otherwise. Redis must not silently become
the sole source of truth for billing, workload ownership, or checkpoint
metadata.

## 4. Domain Data Ownership

| Domain | Owning service | Core records |
|---|---|---|
| Identity | identity-service | Users, roles, credentials, providers |
| Workloads | workload-service | Workloads, submissions, lifecycle state |
| Marketplace | marketplace-service | Listings, offers, bids, pricing decisions |
| Capacity | capacity-service | Clusters, nodes, GPUs, health and capacity snapshots |
| Scheduling | scheduler-service | Placement decisions, reservations, scheduling attempts |
| Checkpoints | checkpoint-service | Checkpoint metadata, artifact references, restore history |
| Billing | billing-service | Usage records, ledger entries, invoices |
| Prediction | prediction-service | Forecast runs, model versions, forecast outputs |

The provider-agent and runtime integrations report observations or execute
commands; they do not independently redefine business ownership.

## 5. Data Access Rules

1. A service writes authoritative records only in its own domain.
2. Other services access domain data through documented APIs or events.
3. Cross-domain workflows use identifiers and versioned contracts.
4. Distributed workflows must tolerate retries and duplicate events.
5. Consumers track event identity and processing status where needed.
6. Derived views may be rebuilt from authoritative data and retained events.
7. Secrets and credentials are not copied into ordinary domain records.
8. Every externally visible record has an explicit tenant or ownership policy.

## 6. Transaction Boundaries

Use a local database transaction for changes within one service. When a
database change must produce an event, prefer a transactional outbox or an
equivalent reliable publication mechanism.

Do not assume that a database transaction and Kafka publication form one
atomic transaction. Consumers must handle duplicate delivery and replay.

Cross-service operations use state machines, idempotency keys, timeouts,
compensation, and reconciliation rather than distributed database
transactions.

## 7. Data Categories

- Identity data: user and provider identity, access grants.
- Transactional data: workload submissions, bids, reservations, invoices.
- Operational data: health reports, scheduling attempts, runtime observations.
- Large artifacts: checkpoints, logs, and workload outputs.
- Telemetry: utilization, temperatures, memory, latency, and error metrics.
- Derived data: forecasts, dashboards, search indexes, aggregates.

Each category has separate access, retention, and recovery requirements.

## 8. Consistency Model

Strong consistency is required for critical local invariants such as ledger
posting, unique workload submission identifiers, and reservation ownership.

Cross-domain views are generally eventually consistent. Consumers should
expose freshness timestamps or versions when stale data could affect a
decision.

Scheduling must validate capacity at reservation time; a previously observed
capacity snapshot is not sufficient evidence that resources remain available.

## 9. Reliability and Recovery

- Back up authoritative databases.
- Define recovery point and recovery time objectives by domain.
- Monitor consumer lag, replication health, storage capacity, and backup age.
- Reconcile workload, reservation, checkpoint, and billing records after
  recovery.
- Treat caches and derived indexes as rebuildable unless explicitly documented
  otherwise.

## 10. Security

Apply least-privilege database credentials, encryption in transit and at rest,
tenant-scoped authorization, audit logging, and controlled secret management.
Avoid placing tokens, private keys, or raw credentials in events and logs.

## 11. Architecture Decisions

The exact PostgreSQL deployment topology, Kafka retention configuration,
object-storage provider, metrics backend, and analytics platform are
deployment decisions and must be documented in the relevant infrastructure
and ADR files.