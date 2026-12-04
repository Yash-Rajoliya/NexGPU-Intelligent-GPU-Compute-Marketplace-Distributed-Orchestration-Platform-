# Checkpoint Service

The Checkpoint Service manages checkpoint metadata and coordinates checkpoint
storage, workload recovery, preemption snapshots and cross-cluster migration.

## Responsibilities

- Store checkpoint metadata and integrity checksums.
- Upload and download checkpoint payloads through an object-storage adapter.
- Verify payload integrity after retrieval.
- Track migration state transitions.
- Request workload restoration from the workload service.
- Publish checkpoint, migration and recovery events.

## Technology

- Java 21
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Kafka
- Object storage
- Docker

## Configuration

Required production configuration includes database credentials, Kafka bootstrap
servers, workload-service URL, and object-storage credentials. Supply secrets via
the deployment's secret manager rather than source control.

## Build and test

```bash
mvn clean verify

Operational considerations
- Store checkpoint payloads in durable object storage, not in the relational
  database.
- Use stable checkpoint IDs and deterministic object keys.
- Validate checksums before restoring workloads.
- Make recovery requests idempotent.
- Reconcile incomplete uploads and migrations after process restarts.
- Restrict checkpoint access by authenticated tenant and workload ownership.
- Prefer a transactional outbox for reliable event publication.
- Define retention, encryption, deletion and backup policies.
Limitations
The object-storage interface is an abstraction; an implementation and its
credentials must be configured in the running application. Database changes
and Kafka publication are not atomic in this implementation. A production
deployment should use an outbox and recovery/reconciliation workers.