# Cache Consistency

## 1. Purpose

Define the role of Redis and other caches without weakening authoritative
business-state guarantees.

## 2. Cache Policy

For every cache, document:
- Source of truth.
- Cache key and scope.
- TTL and freshness requirement.
- Invalidation strategy.
- Behavior on cache miss.
- Behavior when the cache is unavailable.
- Whether stale reads are permitted.

## 3. Cache-Aside

A typical read path is:
1. Read the cache.
2. On a miss, query the authoritative owner.
3. Populate the cache with a bounded TTL.
4. Return the result.

Avoid treating a cache fill as a committed business operation.

## 4. Invalidation

When source data changes, invalidate or refresh relevant entries. For changes
that must reliably propagate, publish invalidation through a durable event
or use versioned cache entries.

A direct database write followed by an unprotected cache invalidation can
leave stale data if the process crashes between those operations.

## 5. TTL and Staleness

Use TTLs appropriate to the data:
- GPU telemetry may tolerate a short, explicit freshness window.
- Marketplace display data may be eventually consistent.
- Identity and permission caches need careful expiry and revocation handling.
- Final reservation and billing decisions must use authoritative state.

TTL expiry alone does not guarantee that all readers stop using a stale
value at the exact same instant.

## 6. Cache Stampede

Use request coalescing, bounded refresh concurrency, jittered TTLs, or stale
while revalidate where safe. Avoid synchronized refreshes that overwhelm
PostgreSQL during a cache outage.

## 7. Cache Keys and Tenant Isolation

Include tenant and relevant authorization scope in tenant-specific cache
keys. Do not use predictable object identifiers as a substitute for access
control.

## 8. Redis Failure

Define whether each feature:
- Fails closed.
- Falls back to the authoritative database.
- Returns a degraded response.
- Temporarily rejects new work.

Do not silently bypass rate limits or exclusivity requirements merely because
Redis is unavailable.

## 9. Observability

Track hit rate, miss rate, evictions, memory usage, latency, invalidation
failures, and stale-data incidents.

## 10. Validation

Test invalidation races, concurrent cache misses, Redis restart, failover,
permission revocation, and tenant-specific cache isolation.