
# Kafka Operations Runbook

## 1. Purpose

Operate DGCM Kafka infrastructure and recover safely from broker, producer, consumer, and event-processing incidents.

## 2. Key Signals

Monitor broker availability, under-replicated partitions, offline partitions, disk usage, request latency, produce/fetch errors, consumer lag, rebalance frequency, failed processing, and dead-letter volume.

## 3. Broker or Cluster Degradation

1. Identify affected brokers, topics, partitions, and consumer groups.
2. Check broker health, disk pressure, network connectivity, replication state, and recent changes.
3. Confirm whether partitions remain available and whether durability requirements are met.
4. Follow the platform's broker recovery procedure; avoid destructive reassignment or deletion during an active incident.
5. Verify replication and partition health before declaring recovery.

## 4. Consumer Lag

1. Identify the lagging group and affected partitions.
2. Inspect processing latency, error rates, rebalances, downstream dependencies, and consumer capacity.
3. Determine whether the backlog is caused by slow processing, repeated failures, partition imbalance, or a downstream outage.
4. Scale consumers only when partition count, downstream capacity, and ordering requirements permit it.
5. Repair poison events or move them through the approved dead-letter procedure.
6. Confirm lag declines without violating ordering or duplicate-processing guarantees.

## 5. Event Processing Safety

- Use documented event schemas and compatibility rules.
- Preserve event keys and ordering requirements.
- Make consumers idempotent where duplicate delivery is possible.
- Use the documented retry and dead-letter strategy.
- Reconcile important business events with durable source records.
- Avoid manually advancing offsets without approval and impact analysis.

## 6. Retention and Capacity

Check topic retention, partition count, replication settings, disk headroom, and expected throughput against operational policy. Do not reduce retention during an incident without assessing replay and recovery implications.

## 7. Recovery Validation

Verify broker and partition health, consumer progress, dead-letter handling, downstream service health, and reconciliation of critical workload, marketplace, capacity, checkpoint, and billing events.

## 8. Escalation

Escalate data-loss risk, widespread broker unavailability, repeated event corruption, or unresolved ordering/integrity problems to the platform and affected service owners.

## 9. Closure

Record affected topics and groups, lag duration, messages requiring replay or reconciliation, and follow-up capacity or reliability work.
