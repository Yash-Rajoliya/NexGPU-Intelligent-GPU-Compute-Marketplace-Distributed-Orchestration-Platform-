# Event Delivery Semantics

## 1. Purpose

Define how events are published, delivered, processed, and recovered across
the marketplace's asynchronous workflows.

## 2. Delivery Models

### At-most-once processing

A message may be lost if the consumer commits progress before its side effect
is durable. Use only where data loss is acceptable.

### At-least-once processing

Messages may be delivered more than once. Consumers must be idempotent and
deduplicate business effects.

### Effectively-once business outcomes

Achieve a single logical outcome through stable event identity, idempotent
processing, durable deduplication, and atomic local state changes. This does
not imply that every network delivery occurs exactly once.

## 3. Publishing

When a database mutation must result in an event, use a transactional outbox
or another explicitly reliable publication design.

The outbox relay may publish duplicates if it crashes after publishing but
before marking an event as sent. Consumers must handle that case.

## 4. Consuming

A consumer should:
1. Deserialize and validate the envelope.
2. Check event identity and schema compatibility.
3. Verify authorization and tenant scope where relevant.
4. Apply the local state transition idempotently.
5. Persist the processing marker with the state change where possible.
6. Commit the offset after the required durable work succeeds.

## 5. External Side Effects

For operations involving provider agents, runtimes, or payment systems, store
a durable operation identity and query or reconcile the remote outcome when
the response is ambiguous.

A Kafka transaction does not make an unrelated external API side effect
atomic.

## 6. Event Envelope

Recommended fields:
- `event_id`
- `event_type`
- `schema_version`
- `producer`
- `aggregate_id`
- `aggregate_version`
- `occurred_at`
- `correlation_id`
- `causation_id`
- Optional tenant scope and payload

## 7. Poison Messages

Use bounded retries for transient failures. Route persistently failing messages
to a dead-letter or quarantine workflow with restricted access and an
operator-visible reason.

Do not silently skip messages that protect critical business invariants.

## 8. Observability

Track publish failures, consumer lag, delivery attempts, duplicate events,
processing latency, dead-letter volume, and end-to-end event age.

## 9. Validation

Test publisher crashes, consumer crashes, duplicate delivery, offset replay,
schema incompatibility, and downstream timeouts.