# Ordering Guarantees

## 1. Purpose

Define which operations require ordering and how the platform detects
out-of-order or stale messages.

## 2. Ordering Scope

Kafka ordering is provided within a partition, not globally across every
partition in a topic. Events for the same aggregate should use a consistent
partition key when ordered processing is required.

Potential keys:
- `workload_id` for workload lifecycle events.
- `reservation_id` for reservation transitions.
- `checkpoint_id` for checkpoint lifecycle events.
- `tenant_id` only when tenant-wide ordering is genuinely required.
- `provider_id` for provider-level control events when appropriate.

Choosing a broad key such as tenant ID may create hot partitions.

## 3. Event Envelope

A versioned event envelope should contain:
- `event_id`
- `event_type`
- `schema_version`
- `aggregate_id`
- `aggregate_version` or sequence number
- `occurred_at`
- `producer`
- `correlation_id`
- Optional tenant scope and causation reference

Do not rely solely on wall-clock timestamps to establish ordering.

## 4. Consumer Rules

A consumer should:
1. Validate the event schema.
2. Deduplicate the event.
3. Compare its aggregate version with the projection version.
4. Apply a valid transition.
5. Commit the projection and processing marker atomically where possible.
6. Advance the consumer offset only after the required durable processing.

If an event is ahead of the expected version, the consumer may retry, buffer
within a bounded limit, or request reconciliation. If it is stale, ignore it
only when the domain contract confirms that doing so is safe.

## 5. Out-of-Order Completion

Workload attempts require generation-aware handling. A completion event from
an earlier attempt must not mark a newer retry as completed.

Similarly, late capacity observations must not overwrite newer health or
inventory versions.

## 6. Cross-Partition Workflows

Do not assume ordering across multiple topics or partitions. Use correlation
IDs, explicit workflow states, and version checks to coordinate related events.

## 7. Repartitioning

Changing a topic's partition count may change key-to-partition mapping.
Plan ordering-sensitive migrations carefully; preserve per-aggregate sequencing
through controlled cutover or explicit sequence validation.

## 8. Tests

Test duplicate events, reversed delivery, delayed events, partition rebalance,
consumer restart, and events from obsolete workload generations.