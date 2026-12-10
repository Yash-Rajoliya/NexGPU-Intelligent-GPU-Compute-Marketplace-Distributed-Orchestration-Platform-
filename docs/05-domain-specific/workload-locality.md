# Workload Locality

## 1. Purpose

Reduce unnecessary data movement and improve end-to-end workload performance by considering the location of datasets, container images, checkpoints, and dependent services during placement.

## 2. Locality dimensions

- **Data locality:** Distance between compute and input datasets.
- **Checkpoint locality:** Cost and time to write or restore checkpoint artifacts.
- **Image locality:** Availability of container images in regional registries or caches.
- **Network locality:** Distance to dependent APIs, storage systems, and services.
- **Topology locality:** Placement within a host, rack, or network domain.
- **Compliance locality:** Required geographic boundaries for data processing.

## 3. Locality metadata

Workload specifications may identify data references, permitted regions, expected data volume, preferred storage locations, and whether data can be replicated.

Store references and metadata rather than embedding credentials or sensitive dataset contents in scheduling records.

## 4. Cost model

A conceptual effective-cost estimate is:

`effective_cost = compute_cost + data_transfer_cost + storage_cost + expected_recovery_cost`

Estimated completion time should also include data staging, network throughput, and startup overhead. Keep monetary cost and latency as distinct objective dimensions unless the policy explicitly converts them into a normalized score.

## 5. Scheduling workflow

1. Resolve hard residency and data-access constraints.
2. Determine source locations and approximate transfer sizes.
3. Filter regions and providers that cannot access the required data safely.
4. Estimate staging time, transfer cost, and compute performance.
5. Rank feasible candidates.
6. Verify storage permissions and data availability.
7. Place the workload and stage data if required.
8. Monitor transfer completion and actual data access.
9. Apply retention and cleanup policies after completion.

## 6. Caching and replication

Use regional caches or controlled dataset replication where permitted. Cache keys should account for immutable object identity or content version to prevent stale data.

Replication must preserve access controls, encryption, residency requirements, and deletion semantics. Do not make private tenant datasets globally accessible merely to improve locality.

## 7. Checkpoint locality

Checkpoint recovery should consider whether the destination can access the checkpoint directly or requires transfer. Validate integrity before resume and include transfer time in recovery estimates.

## 8. Locality versus availability

A nearby resource may be unavailable, expensive, or incompatible. Hard constraints determine eligibility; locality generally ranks feasible choices unless policy explicitly makes locality mandatory.

## 9. Observability

Measure data-staging duration, bytes transferred, cache hit rate, transfer failures, locality-related scheduling decisions, and the difference between estimated and observed transfer cost.

## 10. Security and governance

Enforce tenant-scoped access, signed or authenticated object references, encryption, and data retention policies. Log locality decisions without exposing dataset contents or secrets.