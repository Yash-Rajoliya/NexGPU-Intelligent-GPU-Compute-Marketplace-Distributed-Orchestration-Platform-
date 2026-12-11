
# ADR-013: Object Storage for Checkpoint Artifacts

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Storage and Runtime Architecture

## Context

GPU workload checkpoints can be large and require durable storage, integrity validation, lifecycle policies, and retrieval for recovery or migration. Storing large checkpoint payloads directly in transactional relational tables is generally inefficient.

## Decision

Store checkpoint artifacts in an object-storage system with appropriate durability, access control, encryption, and lifecycle policies. Store checkpoint metadata, ownership, compatibility information, checksums, and lifecycle state in the transactional system.

Treat a checkpoint as recoverable only after the artifact and its metadata have reached the required durable and validated state.

## Rationale

Object storage is suited to large artifacts and separates bulk transfer from transactional metadata operations.

## Alternatives Considered

- **Relational database blobs:** simplify some transactions but can increase database size, backup cost, and I/O pressure.
- **Node-local storage only:** low latency but vulnerable to node loss and unsuitable for many migration paths.
- **Provider-local storage only:** may reduce transfer costs but complicates recovery across providers.

## Consequences

Positive:
- Scalable storage for large checkpoint artifacts.
- Separation of metadata transactions from bulk data transfer.
- Potential portability across compatible compute resources.

Trade-offs:
- Restore and migration depend on network and storage availability.
- Metadata and artifact state must be reconciled.
- Cross-region transfer can incur latency and cost.
- Format and hardware compatibility still limit portability.

## Operational Requirements

- Encrypt artifacts in transit and at rest.
- Enforce tenant and workload ownership checks.
- Validate checksums before accepting or restoring artifacts.
- Use unique artifact identities and idempotent upload workflows.
- Avoid exposing long-lived storage credentials to workloads.
- Define retention, deletion, recovery, and audit procedures.
- Test interrupted uploads, partial objects, and failed restores.

## Revisit When

Revisit if measured checkpoint volume, locality, cost, or runtime compatibility makes another storage model more appropriate.
