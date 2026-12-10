# Multi-Region Capacity

## 1. Purpose

Define how GPU capacity is discovered, compared, reserved, and allocated across multiple regions while respecting latency, residency, resilience, and cost requirements.

## 2. Region model

A region is an operational boundary containing capacity, networking, and potentially independent control-plane dependencies. Regions may differ in GPU availability, hardware generation, price, trust evidence, data-transfer cost, and runtime compatibility.

A region must not be considered interchangeable with another solely because it offers the same GPU model.

## 3. Placement constraints

Evaluate:
- Data residency and contractual location restrictions
- Network latency and bandwidth
- Dataset and checkpoint location
- GPU model, memory, and topology
- Provider trust and security requirements
- Capacity availability and freshness
- Effective compute and data-transfer cost
- Regional failure domains
- Deadline and recovery requirements

Hard residency and trust requirements must be applied before cost optimization.

## 4. Capacity aggregation

Each region reports versioned inventory and health observations. A global view may aggregate these observations for discovery, but it must preserve the source region, observation time, and freshness.

Aggregated capacity is an estimate of potential supply, not a global reservation. The authoritative regional allocator must confirm capacity before an allocation is committed.

## 5. Cross-region placement

1. Resolve tenant and workload restrictions.
2. Discover eligible regional capacity.
3. Estimate compute cost, data-transfer cost, and latency.
4. Rank feasible regions using the policy.
5. Reserve capacity in the selected region.
6. Stage data or verify existing locality.
7. Launch and verify the workload.
8. Persist region ownership and usage records.

## 6. Regional reservations

Use region-scoped reservations with explicit expiry and ownership. If a workflow reserves capacity in multiple regions, define the compensation process for partial failure and avoid treating separate reservations as one atomic commitment unless a coordination protocol guarantees it.

## 7. Failover

Regional failover may use:
- New workload placement after a regional outage
- Checkpoint restore in a compatible region
- Replicated control-plane state
- Reconciliation of in-flight reservations and usage events

Recovery depends on checkpoint availability, compatible hardware, data access, and policy. A region failure does not guarantee immediate replacement capacity elsewhere.

## 8. Data handling

Define where datasets, checkpoints, logs, and metadata may be stored or transferred. Apply encryption, scoped access, residency checks, and retention policies. Keep control-plane metadata and large workload artifacts under appropriately separated access controls.

## 9. Consistency

Use explicit regional ownership, durable allocation records, idempotent commands, and fencing tokens where needed. During a partition, do not allow two regions to independently claim authoritative ownership of the same logical workload.

## 10. Observability

Track regional allocatable capacity, inventory freshness, placement success, inter-region transfer volume, latency, price differences, failover duration, and capacity shortfalls.

## 11. Testing

Exercise region unavailability, stale global views, partial reservation failures, delayed events, interrupted transfers, and failover to insufficient capacity. Document the tested recovery objectives and limitations.