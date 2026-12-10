# Marketplace Settlement

## 1. Purpose

Define how accepted marketplace terms, confirmed usage, provider earnings, tenant charges, credits, and adjustments are reconciled into auditable financial records.

Marketplace settlement must be distinct from bid matching, resource allocation, and workload execution.

## 2. Financial concepts

- **Offer or bid acceptance:** Records the agreed commercial terms.
- **Allocation:** Records the capacity assigned to a workload.
- **Usage record:** Reports a measurable interval or billable resource quantity.
- **Charge:** Amount owed under the accepted pricing terms.
- **Provider earning:** Amount attributable to the provider under the marketplace agreement.
- **Fee:** Platform or transaction charge.
- **Credit or refund:** A compensating financial adjustment.
- **Settlement:** Reconciliation and posting of the financial obligations.

## 3. Source of truth

The billing service owns the financial ledger and settlement state. Marketplace and scheduler services provide accepted terms and allocation events; metering components provide usage observations.

Do not allow the marketplace to directly modify ledger balances in another service's database.

## 4. Settlement inputs

A settlement may require:

- Accepted offer, bid, or reservation snapshot
- Tenant, provider, workload, and allocation IDs
- Resource type and billable quantity
- Start/end timestamps and billing granularity
- Price, currency, fees, and applicable taxes
- Interruption, cancellation, and refund policy
- Usage evidence and reconciliation status
- Applicable contract and pricing-policy versions

## 5. Settlement workflow

1. Record accepted commercial terms.
2. Receive authenticated usage events or metering records.
3. Validate allocation ownership and time boundaries.
4. Deduplicate records using stable usage or event identifiers.
5. Reconcile usage against allocation and pricing terms.
6. Calculate tenant charges, provider earnings, and platform fees.
7. Apply rounding and currency rules.
8. Post balanced ledger entries transactionally.
9. Produce invoices, statements, and settlement reports.
10. Reconcile disputes, credits, and corrections through explicit adjustments.

## 6. Idempotency and correctness

Each financial operation must have a stable idempotency key. Duplicate events must not create duplicate charges or provider payouts.

Use decimal arithmetic for money. Define the smallest currency unit, rounding mode, tax treatment, and billing interval rules explicitly.

Where state changes and event publication must occur together, use a transactional outbox or an equivalent reliable mechanism.

## 7. Usage reconciliation

Compare reported usage with the allocation lifecycle, runtime evidence, and accepted terms. Define how to handle clock skew, late events, missing intervals, partial startup, preemption, migration, and overlapping allocations.

Disputed or inconsistent usage should enter a reconciliation state rather than silently generating a final charge.

## 8. Ledger integrity

Use append-only financial entries with references to the original transaction. Corrections should use reversals or compensating entries. Restrict ledger mutation privileges and preserve an audit trail.

## 9. Settlement lifecycle

A conceptual lifecycle is:

`PENDING → USAGE_RECONCILED → CALCULATED → POSTED → SETTLED`

Exception states may include `DISPUTED`, `ON_HOLD`, `FAILED`, and `REVERSED`. Define terminal and retryable states explicitly.

## 10. Security and privacy

Limit access to tenant and provider financial records by role and ownership. Protect payment-related secrets, encrypt sensitive records, and avoid exposing another party's detailed usage.

## 11. Reconciliation and reporting

Generate periodic reconciliation reports across usage, charges, fees, credits, and provider earnings. Alert on unbalanced entries, orphan usage, duplicate records, and long-running unsettled transactions.

## 12. Audit requirements

Record the commercial snapshot, calculation version, usage evidence references, ledger transaction IDs, timestamps, and adjustment reasons. Retain financial records according to applicable legal and contractual requirements.