# ADR-022: Event-Driven Architecture

- **Status:** Proposed
- **Decision owners:** Platform Architecture
- **Date:** 2026-10-13

## Context

The marketplace contains independently deployed services for workloads, capacity, scheduling, marketplace transactions, checkpoints, billing, and prediction. Direct synchronous calls between every service would increase coupling and make transient failures propagate through long request chains.

Many platform activities are naturally asynchronous: provider registration, GPU health updates, workload state changes, market updates, checkpoint completion, usage metering, and prediction refreshes.

## Decision

Use **Kafka-based asynchronous events** for cross-service propagation of durable business state changes and for workflows that do not require an immediate synchronous result.

Use synchronous APIs for request-response operations that require immediate validation or a direct result. Events complement APIs; they do not replace them.

Events must:
- Use versioned schemas and documented ownership.
- Include a unique event ID, event type, schema version, occurrence time, producer identity, and correlation context.
- Identify the affected aggregate or resource.
- Define ordering scope and delivery expectations.
- Exclude secrets and unnecessary sensitive payloads.
- Be validated before being accepted by consumers.

Consumers must tolerate duplicate delivery, retry transient failures, and route unrecoverable messages to a dead-letter workflow with sufficient diagnostic metadata.

## Alternatives considered

1. **Synchronous service calls only:** Straightforward for simple flows but tightly couples availability and latency.
2. **Database polling:** Useful for limited integrations but introduces polling delay and database load.
3. **Kafka event-driven integration:** Chosen for durable, scalable asynchronous workflows and replay capabilities.

## Delivery and ordering

Assume at-least-once delivery unless a specific contract proves otherwise. Consumers must be idempotent. Partition messages by the aggregate key when per-aggregate ordering is required; do not assume global ordering across partitions.

Kafka transactions may support particular Kafka-to-Kafka processing paths, but they do not automatically make a Kafka publish atomic with a relational database transaction.

## Event publication

For state changes that must be reliably published, use the transactional outbox pattern documented in ADR-030. Publish events only after the authoritative state transition has committed.

## Observability

Propagate correlation and trace identifiers where available. Monitor consumer lag, processing latency, retries, dead-letter volume, schema validation failures, and event age.

## Consequences

### Positive
- Producers and consumers can evolve independently within contract boundaries.
- Bursty workloads can be buffered.
- Replay supports selected recovery and projection-rebuild workflows.

### Negative
- Business state may be temporarily inconsistent across services.
- Event schema governance and consumer idempotency are mandatory.
- Debugging requires cross-service correlation.

## Validation criteria

- Duplicate and out-of-order event tests cover applicable consumers.
- Schema compatibility is checked in CI.
- Critical events have an owner, retention policy, and recovery procedure.
- Outbox-backed state changes survive process failure between database commit and event publication.