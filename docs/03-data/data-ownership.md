# Data Ownership

## 1. Purpose

Define the authoritative owner and permitted access patterns for platform data.

## 2. Ownership Principles

- One domain service owns writes to each authoritative entity.
- Database schemas and credentials should reinforce domain boundaries.
- Consumers maintain local projections only for explicit use cases.
- Cross-service references use stable identifiers, not shared table writes.
- Ownership transfers require a documented migration and compatibility plan.

## 3. Ownership Matrix

| Entity | Authoritative owner | Typical readers |
|---|---|---|
| User and role | identity-service | Gateway and authorized domain services |
| Provider profile | identity-service | Marketplace, capacity, billing |
| Tenant | identity-service | All services through scoped identity claims or APIs |
| Workload | workload-service | Scheduler, checkpoint, billing, consoles |
| Workload attempt | workload-service or explicitly assigned execution domain | Scheduler, billing, operator tools |
| Marketplace listing | marketplace-service | Workload, capacity, web console |
| Bid and offer | marketplace-service | Marketplace, billing where contracted |
| Price decision | marketplace-service | Marketplace, scheduler, billing |
| Cluster and node | capacity-service | Provider console, scheduler |
| GPU inventory | capacity-service | Marketplace, scheduler |
| Capacity snapshot | capacity-service | Scheduler, prediction, dashboards |
| Placement decision | scheduler-service | Workload, operator console, audit tools |
| Resource reservation | scheduler-service | Capacity, workload, billing |
| Checkpoint metadata | checkpoint-service | Workload, scheduler, provider runtime |
| Checkpoint artifact | Object storage, referenced by checkpoint-service | Authorized restore workflows |
| Usage record | billing-service | Invoicing, reconciliation |
| Ledger entry | billing-service | Billing, finance and audit tools |
| Invoice | billing-service | Tenant console, finance tools |
| Forecast run | prediction-service | Marketplace, scheduler, operator console |
| Forecast artifact | prediction-service or configured object store | Authorized consumers |

Where a workload-attempt or reservation record is physically stored is an
implementation choice. It must have exactly one authoritative owner.

## 4. Read and Write Contracts

A service may:
- Read its own authoritative data.
- Read another domain through a documented API.
- Consume events to build a local projection.
- Cache responses with an explicit freshness and invalidation policy.

A service must not:
- Update another service's tables directly.
- Infer authorization solely from a client-supplied tenant identifier.
- Treat a cache entry as proof of a committed transaction.
- Publish an event before its corresponding state change is durable without
  an explicit recovery design.

## 5. Event Ownership

Each event has:
- A producing domain and owner.
- A stable event type and schema version.
- An event ID and aggregate identifier.
- An occurrence timestamp.
- A tenant or security scope when applicable.
- A documented compatibility policy.

Consumers own their processing checkpoints and projections. The producer
remains authoritative for the underlying business entity.

## 6. Ownership Changes

For a domain transfer:
1. Document the reason and new owner.
2. Define old and new identifiers and compatibility rules.
3. Backfill the destination.
4. Validate record counts, checksums, and invariants.
5. Switch reads and writes using a controlled migration.
6. Retain rollback capability until acceptance criteria are met.
7. Remove old storage only after verification and retention approval.

## 7. Enforcement

Use database permissions, service credentials, API authorization, contract
tests, code review, and audit logs to enforce ownership boundaries.