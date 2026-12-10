
# Marketplace Architecture

## 1. Purpose

Describe how the platform represents GPU capacity offers, matches tenant demand with eligible supply, manages bids or reservations, applies pricing policies, and produces auditable usage and settlement records.

## 2. Core Concepts

- **Provider:** an enrolled entity supplying GPU infrastructure.
- **Capacity inventory:** reported clusters, nodes, GPUs, and their current state.
- **Offer:** a commercial description of capacity available under defined constraints.
- **Workload request:** a tenant's requested compute resources and execution requirements.
- **Bid:** a commercial proposal submitted under an enabled bidding model.
- **Reservation:** a time-bounded or policy-bounded claim on capacity or commercial availability.
- **Allocation:** a committed assignment of specific resources to a workload.
- **Pricing rule:** a versioned policy that determines the applicable price.
- **Usage record:** evidence of resource consumption over a defined interval.
- **Settlement:** the reconciliation and transfer of amounts owed under the applicable provider and tenant agreements.

These entities have different meanings. A marketplace offer does not guarantee capacity, and a commercial reservation does not automatically prove that physical resources have been allocated.

## 3. Component Responsibilities

### Marketplace service

Owns offers, bid state, commercial pricing rules, matching workflows, and marketplace decisions.

### Capacity service

Provides inventory, health, resource attributes, and freshness information. It identifies capacity observations but does not guarantee future availability.

### Scheduler service

Evaluates placement candidates and coordinates resource allocation. It must revalidate constraints and prevent conflicting allocations.

### Workload service

Owns workload specifications and lifecycle state, including the tenant-visible result of admission and execution workflows.

### Billing service

Consumes authoritative usage evidence, applies identifiable pricing rules, and maintains financial records and reconciliation outcomes.

### Prediction service

Provides forecasts that may inform pricing or capacity planning. Predictions cannot override mandatory eligibility, authorization, quota, or reservation rules.

## 4. Marketplace Lifecycle

1. A provider enrolls and submits capacity information.
2. The capacity service validates the inventory report and records freshness.
3. The provider publishes an offer for eligible resources.
4. A tenant submits a workload and its resource and commercial constraints.
5. The platform validates identity, workload requirements, policy, and quota.
6. Marketplace policy discovers eligible offers and applies the configured matching or bidding model.
7. The relevant commercial reservation or match is recorded.
8. The scheduler validates actual resource eligibility and obtains a safe allocation.
9. The runtime executes the workload and reports lifecycle changes.
10. The billing service reconciles usage with the applicable pricing version.
11. Provider settlement and tenant invoicing proceed according to financial policy.

The workflow may be asynchronous. Each transition must have a durable state, a retry policy, and a defined recovery path.

## 5. Pricing Models

The architecture may support:
- Fixed or provider-configured prices.
- Time-based reservations.
- Spot or interruptible compute.
- Auctions and bid matching.
- Dynamic pricing based on demand, supply, or utilization.

Each enabled model must specify eligibility, price calculation, rounding, currency, validity period, cancellation rules, and dispute handling.

A price prediction is not a committed price. The final applied price must reference the authoritative pricing rule or agreement applicable to the usage interval.

## 6. Reservation and Allocation Correctness

The marketplace and scheduler must define ownership of each reservation state.

A reservation workflow should specify:
- Whether the reservation is commercial or physical.
- Which service is authoritative for the state.
- The expiration and renewal policy.
- The atomicity boundary.
- Conflict handling.
- Compensation after partial failure.
- Release behavior after cancellation or completion.

If an offer becomes stale or capacity disappears before allocation, the platform must reject, re-evaluate, or follow a documented fallback policy. It must not allocate unavailable capacity based solely on a prior listing.

## 7. Fairness and Eligibility

Matching and scheduling policies may consider resource compatibility, geography, topology, price, provider eligibility, quotas, fairness, and workload priority.

Hard security and resource constraints must be applied before optimization. Fairness rules must be explicit and measurable, including treatment of reserved capacity, tenant quotas, and priority workloads.

## 8. Billing Integrity

Usage records should identify the workload, allocation, tenant, provider, measured interval, resource type, source, and relevant pricing version.

Duplicate events, delayed telemetry, cancellation races, and recovery must not silently produce duplicate charges or lost usage. Billing discrepancies should be routed to reconciliation rather than hidden by automatic overwrites.

## 9. Security and Abuse Controls

Protect bid submission, offer updates, provider enrollment, price changes, and settlement operations with authorization and audit logging.

Defend against manipulated telemetry, bid flooding, fake capacity, resource hoarding, reservation races, and fraudulent usage reports.

## 10. Observability

Measure offer freshness, search latency, matching outcomes, bid activity, reservation conflicts, allocation success, pricing decisions, metering delay, and reconciliation discrepancies.

## 11. Validation

Test concurrent bidding, stale offers, provider disconnection, reservation expiry, capacity races, price-version selection, duplicate usage events, and settlement reconciliation.
