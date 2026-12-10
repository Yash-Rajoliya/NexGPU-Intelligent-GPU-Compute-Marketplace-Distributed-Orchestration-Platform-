# Billing Data Model

## 1. Purpose

Define auditable usage measurement, ledger posting, invoice generation, and
reconciliation for GPU compute consumption.

## 2. Core Entities

### Usage Record
Suggested fields:
- `id`
- `tenant_id`
- `workload_id`
- `workload_attempt_id`
- `provider_id`
- `reservation_id`
- `meter_type`
- `quantity`
- `unit`
- `unit_price`
- `currency`
- `amount`
- `usage_started_at`
- `usage_ended_at`
- `source_event_id`
- `calculation_version`

### Ledger Entry
Suggested fields:
- `id`
- `account_id`
- `tenant_id`
- `transaction_id`
- `entry_type`
- `amount`
- `currency`
- `posted_at`
- `source_reference`
- `idempotency_key`

Ledger entries should be append-only after posting. Corrections should use
reversals or adjustment entries rather than rewriting history.

### Invoice
Suggested fields:
- `id`
- `tenant_id`
- `invoice_number`
- `period_start`
- `period_end`
- `currency`
- `subtotal`
- `tax_total`
- `total`
- `invoice_state`
- `issued_at`
- `due_at`

### Invoice Line
Suggested fields:
- `id`
- `invoice_id`
- `usage_record_id`
- `description`
- `quantity`
- `unit`
- `unit_price`
- `line_amount`

## 3. Metering Rules

Define whether billing is based on allocated time, actual runtime, GPU count,
GPU type, reserved capacity, storage, network, or a combination. The contract
must specify rounding, minimum charge, grace period, failed-workload policy,
and treatment of preempted work.

Usage records should be generated idempotently from trusted execution and
reservation evidence. Do not accept tenant-submitted runtime as the sole
billing authority.

## 4. Financial Invariants

- Monetary values have an explicit currency.
- Quantities have explicit units.
- Posted entries are immutable.
- Duplicate source events cannot double-charge.
- Invoice totals reconcile to invoice lines and adjustments.
- Credits and refunds have traceable source references.
- Period boundaries use a documented timezone convention, preferably UTC.
- Reconciliation detects missing, duplicate, or inconsistent usage.

## 5. Pricing Snapshot

Persist the applied pricing version or contract reference with usage. Current
market price must not retroactively alter already-recorded usage unless the
contract explicitly permits recalculation.

## 6. Security and Audit

Restrict access to financial records. Log sensitive administrative actions
without exposing payment credentials or secret tokens. Use an approved payment
provider for payment credentials rather than storing raw card data.

## 7. Indexing Candidates

- `(tenant_id, usage_started_at DESC)`
- `(workload_id, workload_attempt_id)`
- Unique `(source_event_id, meter_type)` where suitable
- `(tenant_id, invoice_state, issued_at DESC)`
- `(account_id, posted_at DESC)`