
# Event Architecture

## 1. Purpose

Define asynchronous communication conventions for the Dynamic GPU Cluster & AI Compute Marketplace.

## 2. Design Goals

- Decouple independent domain services.
- Preserve traceability across asynchronous workflows.
- Tolerate duplicate delivery and consumer restarts.
- Make event ownership, ordering, retention, and schema evolution explicit.
- Support controlled replay and reconciliation.

## 3. Event Domains

Representative event families include:

- **Workload:** submitted, validated, rejected, queued, started, completed, failed, cancelled.
- **Marketplace:** offer published, bid submitted, bid matched, reservation requested, commercial reservation changed.
- **Capacity:** inventory reported, capacity changed, GPU health changed, provider disconnected.
- **Scheduling:** placement requested, placement accepted, placement rejected, allocation released.
- **Checkpoint:** checkpoint requested, checkpoint completed, checkpoint failed, recovery requested, recovery completed.
- **Billing:** usage recorded, charge calculated, invoice created, reconciliation discrepancy detected.
- **Operations:** provider enrolled, privileged action performed, incident state changed.

These names are illustrative. Canonical event names and payloads must be defined in the repository's event schema files.

## 4. Event Envelope

Every event should define a versioned envelope with fields equivalent to:

- `event_id`: unique event identifier.
- `event_type`: canonical event name.
- `schema_version`: payload version.
- `occurred_at`: source event timestamp.
- `producer`: publishing service identity.
- `aggregate_type`: affected entity type.
- `aggregate_id`: affected entity identifier.
- `correlation_id`: workflow correlation.
- `causation_id`: triggering command or event, when available.
- `tenant_id`: where relevant and authorized.
- `payload`: event-specific data.

Do not treat timestamps alone as unique event identities or as a universal ordering mechanism.

## 5. Delivery and Idempotency

Assume events can be delivered more than once. Consumers should use durable deduplication or idempotent state transitions.

A consumer must not acknowledge a message before its required processing outcome is durably recorded. When a consumer's database transaction and Kafka offset commit cannot be atomic, use a safe retry and idempotency strategy.

## 6. Transactional Outbox

Where a service must persist domain state and publish a corresponding event reliably, commit the state change and outbox record in one database transaction. A separate publisher sends outbox records to Kafka and marks them delivered or otherwise tracks progress.

The publisher may send an event more than once, so consumers still need idempotency.

## 7. Partitioning and Ordering

Choose partition keys based on required ordering and throughput. Entity identifiers such as workload or allocation IDs are common candidates, but a single hot key may limit throughput.

Ordering is normally guaranteed only within the relevant partition and producer/consumer semantics. Cross-topic or cross-partition global ordering must not be assumed.

## 8. Schema Evolution

- Add optional fields in a backward-compatible manner.
- Define defaults and null semantics.
- Version breaking changes explicitly.
- Validate producer and consumer compatibility in CI.
- Keep old schemas available for retained events and controlled replay.

## 9. Retries and Dead Letters

Use bounded retry with backoff for transient failures. Route repeatedly failing messages to a controlled dead-letter workflow with failure metadata and a remediation path.

Dead-letter replay must verify schema compatibility, authorization, idempotency, and whether the original business operation is still valid.

## 10. Security

Authenticate producers and consumers, limit topic permissions, validate payloads, and avoid publishing secrets or unnecessary sensitive data.

## 11. Observability

Measure publish failures, consumer lag, processing duration, retry counts, dead-letter volume, and duplicate handling. Propagate correlation context through event metadata.

## 12. Validation

Test duplicate delivery, ordering assumptions, outbox recovery, broker unavailability, consumer restarts, schema upgrades, poison messages, and controlled replay.
