
# ADR-003: Redis for Low-Latency Ephemeral Data

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Platform Architecture and Runtime Engineering

## Context

DGCM may require low-latency access to derived marketplace views, short-lived lookup results, throttling state, and other ephemeral data. Repeatedly querying the primary database for all such reads can increase load and latency.

## Decision

Use Redis for explicitly defined low-latency and ephemeral use cases. Each cache or coordination use case must document key design, expiry, consistency, availability, and behavior during Redis failure.

Do not use Redis as the sole authoritative store for durable workload, auction, reservation, or billing state unless a separately approved design establishes the required durability guarantees.

## Rationale

Redis supports low-latency data access and common caching primitives. It can reduce repetitive database reads when invalidation and staleness are controlled.

## Alternatives Considered

- **PostgreSQL only:** simpler architecture but may increase read load for cacheable access patterns.
- **In-process cache:** useful for local data but does not provide shared state across replicas.
- **Dedicated coordination service:** may be appropriate for strict coordination requirements but adds another dependency.

## Consequences

Positive:
- Lower latency for suitable read-heavy paths.
- Reduced load on transactional storage.
- Useful short-lived data structures.

Trade-offs:
- Cache invalidation and stale reads require explicit handling.
- Memory limits and eviction policies need operational ownership.
- Redis outages can increase database traffic.
- Coordination features require careful failure and fencing semantics.

## Operational Requirements

- Namespace keys and include required tenant/entity dimensions.
- Apply bounded TTLs where appropriate.
- Monitor memory, eviction, hit rate, latency, and connection pressure.
- Design cache-miss fallback and stampede protection.
- Validate authorization independently of cache lookups.
- Test cache loss and failover.

## Revisit When

Revisit if measured access patterns, consistency needs, or operational costs change.
