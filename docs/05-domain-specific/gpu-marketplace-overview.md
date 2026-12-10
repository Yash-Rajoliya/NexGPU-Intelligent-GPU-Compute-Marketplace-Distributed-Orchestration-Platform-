# GPU Marketplace Overview

## 1. Purpose

The GPU marketplace connects compute providers with tenants running AI/ML workloads. It exposes discoverable GPU capacity, supports pricing and bidding, and coordinates allocation through the scheduler.

The marketplace separates **commercial decisions**—listings, offers, bids, and prices—from **operational decisions** such as GPU health validation, placement, execution, and recovery.

## 2. Goals

- Make eligible GPU capacity discoverable across providers and regions.
- Present comparable resource, performance, reliability, and pricing information.
- Support on-demand, reserved, and interruptible spot capacity.
- Protect tenants through provider verification, isolation, and auditable transactions.
- Feed accepted purchases or allocations into the workload and scheduling control plane.
- Track capacity changes and market outcomes through events and metrics.

## 3. Domain actors

| Actor | Responsibilities |
|---|---|
| Tenant | Submits workloads, defines constraints, compares offers, and pays for usage |
| Provider | Registers infrastructure, advertises capacity, and operates GPU nodes |
| Marketplace service | Maintains listings, offers, bids, and market state |
| Capacity service | Reports allocatable resources and health |
| Scheduler service | Selects eligible resources and coordinates placement |
| Billing service | Records billable usage and financial adjustments |
| Operator | Reviews trust, incidents, abuse, and marketplace integrity |

## 4. Core concepts

- **Provider:** An organization or account supplying compute.
- **Cluster:** A logical group of provider-managed nodes.
- **GPU device:** A physical GPU or supported partition exposed for allocation.
- **Capacity offer:** A commercially available quantity of a resource under specified terms.
- **Listing:** A discoverable representation of an offer.
- **Bid:** A tenant's price and constraint proposal.
- **Allocation:** A scheduler-approved assignment of capacity to a workload.
- **Reservation:** A time-bounded commitment to capacity.
- **Spot capacity:** Interruptible capacity offered under market-defined terms.

A listing is not proof that a GPU is currently healthy or available. Before placement, the scheduler must validate fresh capacity and eligibility.

## 5. High-level workflow

1. A provider registers and completes required trust checks.
2. Provider agents report node inventory, GPU capabilities, and health.
3. The capacity service calculates allocatable resources.
4. The marketplace publishes eligible capacity as listings or offers.
5. Tenants discover capacity and submit a purchase, reservation, or bid.
6. The marketplace validates commercial terms.
7. The scheduler validates resource feasibility and places the workload.
8. Capacity and marketplace state are updated through durable state changes and events.
9. Billing records actual billable usage and applicable market terms.

Commercial acceptance must not be confused with successful scheduling. If placement fails after acceptance, the system needs an explicit rejection, retry, cancellation, or refund policy.

## 6. Service boundaries

| Component | Owns |
|---|---|
| Identity service | Accounts, authentication, roles, and provider identities |
| Marketplace service | Listings, bids, offer terms, auction outcomes, and market state |
| Capacity service | Inventory snapshots, health, and allocatable capacity |
| Scheduler service | Placement decisions and allocation coordination |
| Workload service | Workload lifecycle and tenant-facing workload state |
| Billing service | Usage records, ledger entries, invoices, and adjustments |
| Provider agent | Node observations and provider-side execution integration |

Services should not directly mutate another service's private database tables. Cross-service changes use authenticated APIs or versioned events.

## 7. Invariants

- A resource cannot be allocated beyond its available allocatable capacity.
- Provider identity and authorization are verified before publishing offers.
- Stale health or capacity data cannot silently establish placement eligibility.
- Bid acceptance and allocation are separately recorded.
- Every price decision records its model or policy version and input snapshot.
- Usage charges are based on idempotently processed usage records.
- Tenant-visible market data excludes secrets and other tenants' private information.

## 8. Observability

Track listing freshness, eligible capacity, offer acceptance, bid-to-allocation conversion, placement failure rate, price distribution, provider health, and discrepancies between advertised and allocatable capacity.

Use correlation IDs across marketplace requests, allocation attempts, workload events, and billing records.

## 9. Security and audit

All provider and tenant actions require authenticated authorization. Administrative changes to provider status, listing eligibility, pricing policy, and auction outcomes must be auditable. Secrets, credentials, and private node access details must never be included in public listings.

## 10. Non-goals

The marketplace does not independently guarantee GPU performance, execute arbitrary tenant workloads, or replace the scheduler. Performance guarantees require explicit offer terms, verification mechanisms, and enforcement policies.