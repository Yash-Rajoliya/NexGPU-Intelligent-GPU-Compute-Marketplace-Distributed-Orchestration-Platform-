
# Capacity Ingestion Throughput

## 1. Purpose

Define performance expectations and measurement for ingesting provider-agent heartbeats, node state, GPU telemetry, and capacity changes.

## 2. Event Categories

Measure independently:

- Provider-agent heartbeat.
- Node readiness and health transition.
- GPU inventory discovery.
- GPU health and utilization telemetry.
- Capacity addition/removal.
- Cluster registration and inventory reconciliation.
- Provider disconnection and recovery.

## 3. Metrics

- Ingested events per second.
- Successfully applied updates per second.
- End-to-end freshness lag.
- Validation and rejection rate.
- Duplicate and out-of-order event rate.
- Kafka lag and consumer processing duration.
- Database write latency and contention.
- Time to propagate a capacity change to scheduler eligibility and marketplace listings.

## 4. Event Semantics

Distinguish event receipt from durable application. Acknowledging an event does not prove that inventory state was updated or propagated downstream.

Use provider, cluster, node, GPU, event version, and timestamp fields according to the established schema. Validate ownership and authorization before applying provider-reported changes.

## 5. Backpressure and Recovery

When ingestion exceeds processing capacity, use bounded buffering and observable backpressure. Avoid silently dropping state transitions. Define retention, replay, and dead-letter behavior for failed updates.

After recovery, measure backlog drain time and ensure that stale events cannot overwrite newer health or inventory state.

## 6. Load-Test Scenarios

Test steady heartbeats, large cluster registration, synchronized agent reconnects, high telemetry rates, duplicate events, out-of-order updates, and recovery after consumer interruption.

## 7. Correctness Requirements

- Capacity state is idempotently updated.
- Untrusted providers cannot alter another provider's inventory.
- Stale updates cannot incorrectly revive failed GPUs.
- Inventory and marketplace views eventually converge.
- Rejected or malformed events are observable.
- Backlogs drain without corrupting state.

## 8. Tuning

Investigate event size, batching, Kafka partition keys, consumer concurrency, database indexes, write amplification, and downstream fan-out. Preserve event ordering where the domain requires it.

## 9. Reporting

Record event rate, successful update rate, freshness percentiles, backlog drain time, rejected events, and inventory reconciliation results.
