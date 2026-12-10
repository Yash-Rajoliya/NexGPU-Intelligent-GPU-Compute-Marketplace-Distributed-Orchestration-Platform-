# Kafka Partitioning Strategy

## 1. Purpose

Define partition keys and partition-count decisions for workload, marketplace,
capacity, scheduler, checkpoint, and billing events.

## 2. Goals

- Preserve required per-aggregate ordering.
- Distribute load across brokers and consumers.
- Avoid hot partitions.
- Support expected throughput and retention.
- Keep replay and migration manageable.

## 3. Key Selection

| Event family | Candidate key | Reason |
|---|---|---|
| Workload lifecycle | `workload_id` | Order events for one workload |
| Workload attempts | `workload_id` or attempt aggregate | Preserve relevant lifecycle ordering |
| Reservation lifecycle | `reservation_id` | Order transitions for a reservation |
| Checkpoint lifecycle | `checkpoint_id` | Order capture and restore metadata |
| Provider state | Provider or resource ID | Keep related observations together |
| Market prices | Region and GPU profile key | Order decisions for a pricing aggregate |
| Billing usage | Stable usage or transaction key | Support idempotent processing |

Use the narrowest aggregate key that satisfies the contract.

## 4. Hot Partitions

A popular tenant, provider, region, or shared key may dominate a partition.
Monitor per-partition throughput and lag.

Do not change the key casually if consumers depend on strict aggregate ordering.

## 5. Partition Count

Estimate based on throughput, message size, consumer parallelism, retention,
and broker capacity. Validate with load tests rather than a universal
partitions-per-topic rule.

## 6. Increasing Partition Count

Increasing the number of partitions may remap keys to new partitions and
break continuity of per-key ordering across the migration boundary.

For ordering-sensitive topics:
1. Define a cutover protocol.
2. Pause or fence old producers where required.
3. Drain or record old-partition offsets.
4. Switch producers and consumers coherently.
5. Verify aggregate versions and ordering after cutover.

## 7. Cross-Topic Ordering

Kafka does not guarantee total order across topics. Use aggregate versions,
causation references, and explicit workflow state for related events across
multiple streams.

## 8. Validation

Test skewed key distributions, rebalance behavior, partition expansion, and
replay across a partitioning change.