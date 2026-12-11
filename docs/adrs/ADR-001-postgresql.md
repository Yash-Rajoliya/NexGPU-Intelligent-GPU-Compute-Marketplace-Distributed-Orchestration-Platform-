
# ADR-001: PostgreSQL as the Transactional System of Record

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Platform Architecture and Data Engineering

## Context

DGCM manages workloads, provider identities, GPU inventory, reservations, marketplace transactions, checkpoint metadata, and billing records. Several operations require transactional updates, uniqueness constraints, and auditable state transitions.

## Decision

Use PostgreSQL as the primary transactional system of record for relational domain state. Define clear ownership of tables and migrations by service or bounded context. Use transactions and database constraints for invariants that must be enforced atomically.

Use object storage for large checkpoint objects and Kafka for asynchronous event transport rather than placing all payloads in relational tables.

## Rationale

PostgreSQL provides relational constraints, transactions, indexes, mature operational tooling, and a broad ecosystem. These capabilities fit reservation, identity, workload, and financial state.

## Alternatives Considered

- **Document database:** flexible schemas but a less natural fit for many relational constraints and transactional relationships.
- **Distributed SQL database:** potentially attractive for multi-region transactional needs, but introduces different cost and operational trade-offs.
- **Separate database per entity:** can strengthen boundaries but increases operational and cross-service consistency complexity.

## Consequences

Positive:
- Transactional updates and durable constraints.
- Mature migration, backup, and recovery tooling.
- Flexible querying and operational visibility.

Trade-offs:
- Requires careful schema ownership and migration discipline.
- Connection pools, indexes, and hot rows can become bottlenecks.
- Cross-region writes require an explicitly selected consistency and failover model.

## Operational Requirements

- Define backup, point-in-time recovery, retention, and restoration procedures.
- Monitor query latency, locks, connections, replication lag, and storage growth.
- Review indexes and query plans using representative data volumes.
- Use safe schema migration practices.
- Protect tenant boundaries and sensitive fields.
- Preserve billing and audit integrity.

## Revisit When

Revisit if measured scale, regional-write requirements, availability goals, or operational cost justify a different transactional storage architecture.
