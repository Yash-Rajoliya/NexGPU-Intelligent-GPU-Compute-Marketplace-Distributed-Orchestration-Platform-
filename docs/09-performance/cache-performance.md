
# Cache Performance

## 1. Purpose

Define how DGCM measures and optimizes Redis or other caching layers while preserving correctness and tenant isolation.

## 2. Cache Use Cases

Potential cache targets include:

- Frequently accessed marketplace listings.
- Provider and GPU discovery metadata.
- Read-heavy configuration and policy data.
- Short-lived lookup results.
- Idempotency and coordination records, where supported by the chosen design.
- Derived views that can tolerate explicitly defined staleness.

A cache must not silently become the only source of truth for durable business state.

## 3. Key Metrics

- Hit and miss rates.
- Operation p50/p95/p99 latency.
- Evictions and memory pressure.
- Connection count and saturation.
- Expiration rate and key churn.
- Hot-key concentration.
- Cache errors and timeouts.
- Backend database load.
- Stale-read incidents and invalidation delay.

## 4. Hit Rate

For a defined interval:

\[
\text{Hit rate} =
\frac{\text{cache hits}}
{\text{cache hits}+\text{cache misses}}
\times 100\%
\]

Exclude failed operations or report them separately so errors do not distort the metric.

A high hit rate is not proof of good performance if cached values are stale or the remaining misses are unusually expensive.

## 5. Key Design and Isolation

Use explicit key namespaces and include the required tenant, region, entity, and version dimensions. Validate authorization independently of cache lookup. Never allow a shared cache key to return one tenant's private data to another tenant.

Avoid unbounded key cardinality and uncontrolled storage of sensitive payloads.

## 6. TTL and Invalidation

Set expiry and invalidation rules according to the data's consistency requirements. For marketplace capacity and provider health, stale information must not authorize unsafe placement. Revalidate critical state before durable allocation.

Document behavior during cache loss, restart, failover, or network partition.

## 7. Cache Stampedes and Hot Keys

Consider request coalescing, bounded refresh concurrency, jittered expiry, and controlled fallback to the source of truth. Ensure that fallback traffic cannot overwhelm the database during cache failure.

## 8. Benchmarking

Measure cold-cache and warm-cache behavior, key distribution, payload sizes, concurrency, expiration bursts, cache restart, and backend degradation.

## 9. Acceptance Criteria

Verify latency improvement, backend-load reduction, bounded memory use, tenant isolation, invalidation correctness, and safe behavior when the cache is unavailable.
