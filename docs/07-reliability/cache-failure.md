# Cache Failure

## 1. Purpose

Define how DGCM behaves when Redis or another caching layer becomes unavailable, slow, or inconsistent.

## 2. Cache role

Document whether each cached value is an optimization or an authoritative coordination primitive. Examples include API response caches, rate-limit counters, session data, scheduling hints, and short-lived coordination records.

Loss of an optimization cache may be tolerable; loss of a lock, lease, or coordination record can affect correctness.

## 3. Failure modes

- Cache unavailable.
- Eviction or memory pressure.
- Failover or data loss.
- Stale values.
- Connection pool exhaustion.
- Hot keys or request stampedes.
- Expired or duplicated coordination records.

## 4. Fallback policy

For non-authoritative cache entries, bypass the cache only if the backing store can safely handle the additional load. Apply concurrency limits, request coalescing, and admission control to prevent a cache outage from overwhelming the database.

For authorization, allocation, billing, or other critical decisions, do not trust stale cache entries when the policy requires current authoritative state.

## 5. Coordination semantics

If Redis is used for locks, leases, or idempotency, document the exact safety assumptions and failure semantics. Use fencing tokens or equivalent protections where stale lock holders could perform conflicting writes.

Do not assume that a distributed lock alone guarantees exactly-once processing or safe GPU allocation.

## 6. Recovery

- Verify primary and replica health.
- Check eviction, memory, and latency metrics.
- Rebuild caches gradually.
- Avoid simultaneous cache misses for expensive keys.
- Invalidate entries whose consistency cannot be established.
- Reconcile critical operations that depended on cache-backed coordination.

## 7. Validation criteria

Test total cache outage, failover, stale entries, eviction, and hot-key traffic. Confirm that the platform remains bounded under load and preserves allocation, authorization, and billing correctness.