# GPU Discovery

## 1. Purpose

Define how tenants discover GPU offers and how the platform ensures that search results are useful, comparable, and sufficiently fresh.

## 2. Discovery inputs

A discovery request may specify:

- GPU vendor, model, count, and minimum memory
- Supported driver and runtime versions
- CPU, host RAM, local storage, and network requirements
- Region, availability zone, and data locality
- GPU interconnect or topology requirements
- Provider trust level
- Price ceiling and billing unit
- Capacity type: on-demand, reserved, or spot
- Availability window and estimated duration
- Workload security or compliance constraints

The API must distinguish mandatory filters from ranking preferences.

## 3. Discovery pipeline

1. Authenticate the tenant and authorize the request.
2. Validate filters, units, and supported values.
3. Retrieve candidate offers from the marketplace index.
4. Filter by provider status, trust requirements, region, resource compatibility, and commercial terms.
5. Check capacity freshness and current eligibility.
6. Rank the eligible candidates.
7. Return offers with pricing, constraints, and observation timestamps.
8. Revalidate selected capacity during reservation or placement.

Search results are advisory snapshots. They must not be treated as allocation locks.

## 4. Filtering and ranking

Hard constraints are evaluated before ranking. Ranking may consider effective cost, expected performance, data-transfer cost, locality, reliability, interruption risk, and provider trust.

A possible ranking model is:

`rank = w_cost × cost_score + w_performance × performance_score + w_reliability × reliability_score + w_locality × locality_score`

Scores must be normalized, weights versioned, and missing data handled explicitly. A weighted score must never make an ineligible resource eligible.

## 5. Offer freshness

Each result should expose:

- Offer identifier and version
- Resource type and advertised quantity
- Price and billing unit
- Region and relevant topology
- Capacity observation time
- Health status or eligibility summary
- Reservation or interruption terms
- Expiration time, if the offer is time-bounded

The platform should suppress or mark stale offers rather than present old observations as current availability.

## 6. Index design

Use the authoritative marketplace and capacity services as sources of truth. A search index or cache can accelerate filtering but must be rebuildable and eventually consistent.

Index common filter dimensions, such as GPU model, memory range, region, capacity type, price, and trust category. Avoid indexing secrets or high-cardinality private infrastructure details unnecessarily.

## 7. Pagination and stability

Use bounded page sizes and stable cursors. For price-ranked discovery, document how concurrent listing updates affect subsequent pages. Include offer versions so clients can detect changed terms.

## 8. Security and tenancy

Discovery must enforce tenant access rules and hide private provider information. Public offers may expose approved aggregate attributes, but should not expose node credentials, private addresses, detailed host identifiers, or another tenant's allocation state.

## 9. Observability

Measure search latency, candidate count, filter rejection reasons, stale-offer ratio, result diversity, index lag, and the proportion of selected offers that pass final capacity revalidation.

## 10. Failure handling

If the search index is unavailable, the platform may use a bounded authoritative query or return a retryable error. It must not silently return unverified stale results as guaranteed capacity.