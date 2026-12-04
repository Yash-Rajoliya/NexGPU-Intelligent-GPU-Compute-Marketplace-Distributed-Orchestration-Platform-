# Scheduler Service

The Scheduler Service chooses eligible GPU capacity for workloads, records placement
decisions, tracks scheduling state, and publishes placement events.

## Responsibilities

- Apply bin-packing, fair-share, topology-aware, spot, and reservation strategies.
- Reject candidates that do not satisfy GPU model, count, region, or price constraints.
- Persist placement and retry state through PostgreSQL.
- Publish placement-created and placement-failed events to Kafka.
- Integrate with capacity, marketplace, and checkpoint service APIs.

## Runtime

- Java 21
- Spring Boot 3.4.x
- PostgreSQL
- Kafka

## Configuration

Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `KAFKA_BOOTSTRAP_SERVERS`,
`CAPACITY_SERVICE_URL`, `MARKETPLACE_SERVICE_URL`, and `CHECKPOINT_SERVICE_URL`.
Secrets should be provided by the deployment secret manager.

## Build and test

```bash
mvn test
mvn package
docker build -t dgcm/scheduler-service:1.0.0 .

Scheduling input
A placement request includes workload and tenant IDs, GPU model and count, a maximum
hourly price, optional region and topology requirements, a strategy, and capacity
candidates returned by the trusted capacity discovery layer.

Candidate data must not be accepted from an untrusted tenant request in production.
The service should retrieve or validate candidate data server-side and should reserve
capacity atomically before reporting a placement as committed.
Reliability notes
Kafka sends in this implementation are not transactionally coupled to database writes.
For durable event publication, use the database outbox pattern and a relay/CDC publisher.
Capacity reservation also requires an atomic, idempotent capacity-service operation.