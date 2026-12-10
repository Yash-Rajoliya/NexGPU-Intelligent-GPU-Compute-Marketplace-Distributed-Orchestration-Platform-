# Kafka Failure

## 1. Purpose

Define reliable operation when Kafka brokers, partitions, producers, or consumers become unavailable or delayed.

## 2. Critical event flows

Kafka may carry workload lifecycle, capacity, marketplace, billing, and checkpoint events. Document which topics are required for each business operation and which systems remain authoritative.

## 3. Failure modes

- Broker or controller failure.
- Partition leader unavailable.
- Producer timeout or ambiguous acknowledgement.
- Consumer crash or stalled processing.
- Consumer lag growth.
- Rebalance storms.
- Schema incompatibility.
- Retention expiry before recovery.
- Dead-letter destination unavailable.

## 4. Producer behavior

- Configure appropriate acknowledgement and replication policies for the event's criticality.
- Use bounded retries and delivery timeouts.
- Make consumers idempotent because retries and redelivery can produce duplicates.
- Use a transactional outbox or an equivalent reliable publication design when database state and event publication must remain consistent.
- Do not report successful publication merely because an asynchronous send was initiated.

## 5. Consumer behavior

Commit offsets only after the corresponding processing outcome meets the documented durability requirement. For database-backed consumers, coordinate processing and deduplication so a crash does not cause duplicate business effects.

Handle poison messages with bounded retries, diagnostic metadata, and a controlled dead-letter workflow. Avoid silently discarding events that affect workload state or billing.

## 6. Backpressure

Monitor consumer lag, processing latency, broker health, partition availability, and dead-letter volume. Apply admission control or pause affected workflows when backlog threatens retention or resource limits.

## 7. Recovery

After a broker or consumer outage:

1. Verify cluster health and topic availability.
2. Restore consumers gradually.
3. Inspect lag and oldest-message age.
4. Replay messages within retention and policy limits.
5. Deduplicate and validate state transitions.
6. Reconcile event-driven state with authoritative databases.
7. Confirm billing and reservation invariants before declaring recovery complete.

## 8. Validation criteria

Test broker interruption, producer timeouts, duplicate delivery, consumer crashes, rebalances, and dead-letter failures. Verify that no critical event is silently lost and that replay does not duplicate financial or resource-allocation effects.