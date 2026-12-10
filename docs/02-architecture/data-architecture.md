
# Data Architecture

## 1. Purpose

Define the platform's data domains, authoritative stores, relationships, and consistency requirements.

## 2. Data Domains

| Domain | Representative data | Logical owner |
|---|---|---|
| Identity | Users, roles, providers, permissions | Identity service |
| Workload | Specifications, lifecycle, execution references | Workload service |
| Marketplace | Offers, bids, pricing rules, commercial reservations | Marketplace service |
| Capacity | Providers' clusters, nodes, GPUs, observations | Capacity service |
| Scheduling | Candidate decisions, allocation coordination, reservation references | Scheduler service |
| Checkpoint | Metadata, compatibility, object references, recovery state | Checkpoint service |
| Billing | Usage evidence, charges, invoices, adjustments | Billing service |
| Prediction | Model versions, forecasts, evaluation results | Prediction service |

The exact ownership of commercial reservations versus physical resource reservations must be reflected consistently in schema, API, and event contracts.

## 3. Persistence Strategy

### PostgreSQL

Use relational storage for authoritative domain records requiring transactions, constraints, joins, and auditable state transitions.

Use foreign keys and unique constraints where appropriate. Critical allocation invariants should be enforced transactionally or through equivalent concurrency-safe mechanisms.

### Kafka

Use Kafka for durable asynchronous communication within configured retention and replication constraints. Event retention is not a replacement for domain persistence or backup policy.

### Redis

Use Redis for cache entries, short-lived coordination, rate limiting, or other explicitly designed use cases. Define eviction, expiration, invalidation, and failure behavior.

### Object storage

Use object storage for large checkpoints, artifacts, and other binary payloads. Store metadata, ownership, integrity checksums, compatibility, and retention references in the appropriate domain service.

## 4. Consistency Classes

- **Strong transactional consistency:** required for individual authoritative transactions, such as reservation commits or financial ledger updates.
- **Optimistic or lease-based coordination:** suitable for selected concurrent workflows when conflict detection and recovery are explicit.
- **Eventual consistency:** acceptable for search projections, dashboards, forecasts, and some analytics views.
- **Bounded staleness:** acceptable for selected capacity displays, but not necessarily for final allocation decisions.

The chosen model must be documented for each operation.

## 5. Data Integrity

- Use stable identifiers and documented uniqueness rules.
- Track timestamps and source versions for capacity observations.
- Define valid state transitions for workloads, reservations, checkpoints, and invoices.
- Preserve event identity and schema version.
- Use idempotency keys or unique business constraints for repeatable commands.
- Reconcile related records after retries, outages, and recovery.
- Keep financial adjustments traceable instead of silently overwriting history.

## 6. Multi-Tenant Data Protection

Every tenant-owned record must have a trustworthy ownership relationship. Apply authorization in application access paths and, where appropriate, database-level protections.

Tenant isolation must also cover object-store keys and access policies, search indexes, cache keys, background consumers, exports, logs, and analytics.

## 7. Schema Evolution

Use versioned migrations and backward-compatible rollout strategies. For breaking changes:
1. Add compatible schema or fields.
2. Deploy readers that support old and new forms.
3. Migrate data.
4. Deploy compatible writers.
5. Remove old structures only after verification and rollback review.

## 8. Backup and Retention

Define backups, point-in-time recovery where supported, retention, restore tests, encryption, and access controls. Apply retention and deletion policies to databases, object storage, event logs, replicas, and backups.

## 9. Validation

Test transactional invariants, unique constraints, tenant isolation, migration compatibility, event replay, backup restoration, and reconciliation after partial failures.
