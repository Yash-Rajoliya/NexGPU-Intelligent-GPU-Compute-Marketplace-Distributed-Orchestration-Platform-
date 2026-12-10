# Data Lifecycle

## 1. Purpose

Define the lifecycle of data from creation through active use, archival,
retention expiry, and verified deletion.

## 2. Lifecycle Stages

1. **Collection** — receive data through authenticated APIs, agents, or events.
2. **Validation** — verify schema, ownership, bounds, and authorization.
3. **Persistence** — commit authoritative records to the owning store.
4. **Distribution** — publish events or update approved derived projections.
5. **Operational use** — query records for scheduling, marketplace, billing,
   support, and monitoring.
6. **Archival** — move eligible records or artifacts to lower-cost storage.
7. **Expiry** — identify records whose retention period has ended.
8. **Deletion** — remove data and dependent copies according to policy.
9. **Verification** — record deletion outcome and handle failed cleanup.

## 3. Lifecycle by Data Category

| Category | Creation | Active use | End-of-life considerations |
|---|---|---|---|
| Identity | Account and membership flows | Authentication and authorization | Account closure, legal obligations |
| Workload | Submission | Scheduling and execution | Output deletion, audit retention |
| Capacity | Registration and observations | Placement and health | Snapshot expiry, inventory retirement |
| Marketplace | Listings and bids | Matching and price discovery | Contract and market-history retention |
| Scheduler | Placement and reservations | Allocation and recovery | Audit retention, reservation cleanup |
| Checkpoint | Capture and upload | Restore and migration | Artifact expiry and orphan cleanup |
| Billing | Metering and ledger posting | Invoicing and reconciliation | Financial and statutory retention |
| Prediction | Forecast and model execution | Planning and decisions | Model reproducibility and input expiry |
| Telemetry | Metrics and logs | Monitoring and incident response | Rotation, aggregation, deletion |

## 4. Lifecycle State and Ownership

Each owning service defines valid state transitions and the conditions for
creation, modification, and deletion. Cross-service cleanup is an orchestrated
workflow, not an assumption that deleting one row deletes all related data.

## 5. Derived and Replicated Data

Identify all copies in:
- Kafka topics and dead-letter queues
- Redis caches
- Search indexes and analytics tables
- Object storage
- Backups and replicas
- Export files and diagnostic bundles

Define how each copy expires or is rebuilt. Deletion from a primary database
does not immediately remove every retained copy.

## 6. Deletion Workflow

1. Authenticate the requester and verify ownership.
2. Determine whether legal, contractual, or financial retention applies.
3. Mark the resource as pending deletion where necessary.
4. Stop new operations and resolve active jobs or restores.
5. Delete primary data and associated artifacts in the correct order.
6. Publish deletion events using a reliable mechanism.
7. Invalidate caches and remove derived projections.
8. Track asynchronous cleanup and retry failures.
9. Record the result without retaining unnecessary deleted content.

## 7. Failure Handling

Cleanup operations must be idempotent. A partial failure should leave a
trackable state that can be retried safely. Do not mark deletion complete
until all required deletion steps have met their documented completion criteria.

## 8. Audit

Record who or what initiated the lifecycle transition, when it occurred,
the resource identifier, outcome, and correlation ID. Avoid duplicating the
sensitive payload being deleted into the audit record.