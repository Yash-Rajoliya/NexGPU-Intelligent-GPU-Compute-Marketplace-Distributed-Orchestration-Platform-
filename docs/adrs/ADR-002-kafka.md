
# ADR-002: Kafka for Asynchronous Event Streaming

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Platform Architecture and Event Platform

## Context

DGCM services exchange workload lifecycle events, provider health updates, capacity changes, marketplace events, checkpoint transitions, and billing events. Direct synchronous calls alone create tight coupling and make burst handling and replay difficult.

## Decision

Use Apache Kafka as the primary event-streaming platform for asynchronous service integration where durable event delivery, consumer groups, replay, and partitioned processing are required.

Define versioned event schemas, explicit topic ownership, retention policies, partition keys, consumer behavior, and dead-letter handling.

## Rationale

Kafka supports durable event logs, independent consumer groups, partitioned parallelism, and replay-based recovery.

## Alternatives Considered

- **Direct HTTP/gRPC calls:** appropriate for synchronous queries and commands but less suitable as the only mechanism for decoupled event distribution.
- **Traditional message broker:** may be suitable for task queues, but has different replay, retention, and stream-processing trade-offs.
- **Database polling:** simple for limited cases but can increase latency and database load.

## Consequences

Positive:
- Producers and consumers can scale independently.
- Consumers can replay retained events.
- Event streams provide a useful integration boundary.

Trade-offs:
- Requires operational management of partitions, brokers, retention, and consumer groups.
- Duplicate delivery and replay must be handled safely.
- Ordering is scoped to a partition, not globally guaranteed.
- Event publication and database updates require a consistency strategy.

## Operational Requirements

- Use stable partition keys consistent with ordering requirements.
- Monitor consumer lag, under-replicated partitions, failed processing, and event age.
- Version schemas compatibly.
- Define idempotency and dead-letter/replay procedures.
- Use a transactional outbox or equivalent reliable publication design where durable database state and event publication must stay consistent.

## Revisit When

Revisit if event volume, retention requirements, latency needs, or operating cost make the current streaming platform unsuitable.
