# Relational Data Model

## 1. Purpose

Describe the core relational entities and their relationships.

This document defines a logical model, not a finalized executable schema.
Column types, constraints, indexes, and migrations must be aligned with the
implementation.

## 2. Modeling Conventions

- Use stable primary keys, preferably UUIDs for externally referenced entities.
- Store timestamps in UTC using timezone-aware database types.
- Use explicit foreign keys within a service-owned database where practical.
- Use external identifiers for references across service boundaries.
- Represent money with fixed-precision decimal or integer minor units.
- Avoid floating-point types for financial amounts.
- Use explicit lifecycle states rather than overloaded Boolean flags.
- Record creation and update timestamps where operationally useful.

## 3. Core Entities

### Identity
- `tenants`
- `users`
- `roles`
- `user_roles`
- `providers`
- `provider_memberships`

### Workloads
- `workloads`
- `workload_attempts`
- `workload_constraints`
- `workload_artifacts`
- `workload_status_history`

### Marketplace
- `marketplace_listings`
- `bids`
- `offers`
- `price_decisions`
- `market_transactions`

### Capacity
- `clusters`
- `nodes`
- `gpu_devices`
- `capacity_snapshots`
- `health_reports`

### Scheduling
- `scheduling_attempts`
- `placement_decisions`
- `resource_reservations`
- `reservation_resources`

### Checkpoints
- `checkpoints`
- `checkpoint_artifacts`
- `checkpoint_restore_attempts`

### Billing
- `usage_records`
- `ledger_accounts`
- `ledger_entries`
- `invoices`
- `invoice_lines`
- `payment_records`

### Prediction
- `forecast_runs`
- `forecast_outputs`
- `model_versions`

## 4. Relationship Overview

- A tenant owns many workloads.
- A workload has one or more execution attempts.
- A workload may reference marketplace offers or price decisions.
- A provider owns or operates clusters according to its agreement.
- A cluster contains nodes; nodes contain GPU devices.
- A scheduling attempt may produce a placement decision.
- A committed placement is associated with one or more reservations.
- A workload may have multiple checkpoints over its lifetime.
- A checkpoint references one or more stored artifacts.
- Usage records reference the billable workload and execution interval.
- Ledger entries record financial movements and must be auditable.
- An invoice contains one or more invoice lines.
- A forecast run uses a specific model version and input window.

## 5. Cross-Service Relationships

Because data is partitioned by service ownership, not every logical
relationship should be enforced with a physical cross-database foreign key.

For example, `workload_id` in a billing record references a workload owned by
workload-service. Billing validates that reference through a trusted contract
or event and preserves enough immutable attribution to audit the charge.

## 6. Important Constraints

Examples of invariants to enforce in the owning service:
- Workload idempotency keys are unique within their defined tenant scope.
- A reservation cannot exceed the capacity it successfully acquires.
- A checkpoint cannot be marked restorable until its artifacts are verified.
- A ledger entry cannot be silently overwritten after posting.
- Invoice totals must reconcile to their line items.
- A forecast output identifies the model version and forecast window used.

## 7. Schema Evolution

Use additive changes first, migrate data in controlled stages, update
consumers, and remove obsolete columns only after compatibility has been
verified. Database migration files are the executable authority for physical
schema.