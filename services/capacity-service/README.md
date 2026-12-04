# Capacity Service

Capacity Service manages GPU provider registration, cluster inventory, GPU
inventory, GPU health reports, capacity queries, and short-lived capacity
reservations for the Dynamic GPU Cluster & AI Compute Marketplace.

## Responsibilities

- Register and update providers.
- Register clusters and validate provider ownership.
- Maintain GPU inventory and administrative drain/enable operations.
- Ingest GPU health telemetry.
- Report available, allocated, and unhealthy GPU capacity.
- Create, confirm, release, and expire reservations.
- Publish provider, cluster, GPU, health, and reservation events.

## Technology

- Java 21
- Spring Boot
- Spring Web and Jakarta Validation
- Spring Data JPA
- PostgreSQL
- Kafka

## Configuration

Required deployment configuration includes:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `KAFKA_BOOTSTRAP_SERVERS`
- `PROVIDER_AGENT_URL`

Hibernate is configured with `ddl-auto: validate`. Apply database migrations
before starting the service.

## Local development

```bash
mvn test
mvn spring-boot:run

Main endpoints
- POST /v1/providers
- GET /v1/providers/{providerId}
- POST /v1/providers/{providerId}/heartbeat
- POST /v1/clusters
- GET /v1/clusters
- POST /v1/gpus
- GET /v1/gpus
- POST /v1/gpus/{gpuId}/drain
- POST /v1/gpus/{gpuId}/enable
- GET /v1/capacity
- GET /v1/capacity/clusters/{clusterId}
- GET /v1/health/gpus/{gpuId}
Reliability and security
Provider agent requests should use authenticated service identity and
provider-scoped authorization. Do not treat a caller-supplied provider ID
header as proof of ownership.

Capacity reservations must be concurrency-safe. A production deployment
should atomically claim inventory or use a durable allocation ledger rather
than relying solely on an unlocked inventory count.

For guaranteed event delivery, publish domain events through the database
transactional outbox. Restrict access to health reporting and inventory
mutation endpoints to authorized agents and operators.