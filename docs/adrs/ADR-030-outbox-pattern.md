# ADR-030: Transactional Outbox Pattern

- **Status:** Proposed
- **Decision owners:** Data Platform and Service Owners
- **Date:** 2026-10-13

## Context

A service may need to commit business state to a relational database and publish a corresponding Kafka event. Writing to the database and publishing to Kafka as two independent actions creates a dual-write failure window.

If the database commits but the publish fails, downstream services miss the event. If the event publishes but the transaction rolls back, consumers observe a change that never committed.

## Decision

Use the **transactional outbox pattern** for business transitions whose committed state must reliably produce an event.

Within one database transaction, the service writes:
1. The business state change.
2. An outbox record containing the event type, aggregate key, schema version, payload or payload reference, creation time, and publication state.

A separate publisher reads committed outbox records and publishes them to Kafka. It marks records as published only after broker acknowledgement, using a recoverable process that tolerates duplicate publication.

## Alternatives considered

1. **Database commit followed by direct Kafka publish:** Simple but vulnerable to lost events.
2. **Kafka publish before database commit:** Can publish events for rolled-back changes.
3. **Distributed transaction across database and Kafka:** Adds coordination complexity and is not the baseline.
4. **Transactional outbox:** Chosen for atomic database state plus durable publication intent.

## Processing semantics

The outbox ensures that the database change and publication intent commit atomically. It does **not** guarantee exactly-once delivery to all consumers.

The publisher can crash after Kafka accepts an event but before the outbox row is marked published. It may therefore publish the event again. Consumers must deduplicate or process idempotently.

Partition keys should preserve required per-aggregate ordering. Publisher concurrency and retry behavior must not reorder events where order is contractually required.

## Operations

- Monitor outbox backlog size and oldest unpublished event age.
- Retry transient broker failures with bounded backoff.
- Alert on poison records or prolonged publication failures.
- Define retention and cleanup after successful publication.
- Provide replay or repair procedures that do not bypass authorization or event contracts.
- Avoid storing secrets or unnecessarily large binary payloads in the outbox.

## Consequences

### Positive
- Eliminates the database-commit/publish-intent dual-write gap.
- Provides a durable source for event publication recovery.
- Supports auditable event production.

### Negative
- Adds tables, publisher processes, and cleanup work.
- Duplicate delivery remains possible.
- Ordering and schema evolution require explicit controls.

## Validation criteria

- A process crash after database commit does not lose the publication intent.
- A crash after broker acknowledgement can cause duplicates without corrupting consumer state.
- Outbox backlog and publication failures are observable.
- Integration tests verify transactional rollback, restart recovery, and consumer idempotency.