# Kafka Design

## 1. Purpose

Define the event-streaming conventions for asynchronous coordination between
marketplace services.

## 2. Kafka Responsibilities

Kafka carries domain events and selected durable asynchronous work. It is not
the authoritative database for every business entity and is not a substitute
for explicit workflow state.

## 3. Topic Design

Organize topics by domain and event purpose. Illustrative names:

- `workload.lifecycle.v1`
- `market.listings.v1`
- `market.price-decisions.v1`
- `capacity.observations.v1`
- `scheduler.placements.v1`
- `checkpoint.lifecycle.v1`
- `billing.usage.v1`
- `platform.dead-letter.v1`

The final naming convention must be consistent across services and deployment
configuration.

## 4. Partition Keys

Choose keys based on required ordering and expected volume:
- Workload events: `workload_id`.
- Reservation events: `reservation_id`.
- Checkpoint events: `checkpoint_id`.
- Provider observations: `provider_id` or another documented resource key.

Avoid unnecessarily broad keys that create hot partitions.

## 5. Producer Requirements

- Use stable event IDs.
- Publish versioned schemas.
- Configure suitable delivery acknowledgements and replication.
- Use idempotent producers where supported.
- Use a transactional outbox for reliable database-to-event publication.
- Bound producer buffers and define behavior during broker outages.

Producer idempotence does not remove the need for business-level consumer
idempotency.

## 6. Consumer Requirements

- Use explicit consumer groups.
- Commit offsets after required durable processing.
- Handle rebalances and duplicate delivery.
- Monitor lag and processing failures.
- Bound polling and processing batches.
- Define poison-message and replay behavior.

## 7. Retention

Set retention based on replay, recovery, storage, and privacy requirements.
Configure compacted topics only for use cases where latest-key state semantics
are appropriate. Compaction does not guarantee immediate deletion of all
historical copies.

## 8. Security

Apply TLS, authentication, least-privilege topic ACLs, and secret management.
Restrict access to dead-letter topics because they may contain sensitive data.

## 9. Reliability

Document replication factor, minimum in-sync replicas, acknowledgement policy,
unclean leader-election policy, and recovery expectations for the production
cluster.

The exact settings depend on the deployment and must be validated under the
supported broker version.

## 10. Operations

Monitor broker health, under-replicated partitions, ISR changes, disk usage,
request latency, consumer lag, failed sends, and partition skew.

## 11. Testing

Validate broker restart, leader change, consumer rebalance, duplicate
publication, event replay, and schema compatibility.