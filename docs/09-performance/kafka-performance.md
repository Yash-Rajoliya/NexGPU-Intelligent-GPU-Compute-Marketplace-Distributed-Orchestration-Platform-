
# Kafka Performance

## 1. Purpose

Define how DGCM measures Kafka producer, broker, consumer, and end-to-end event-processing performance.

## 2. Performance Dimensions

Evaluate:

- Producer throughput and acknowledgement latency.
- Broker request latency and resource saturation.
- Partition distribution and leader balance.
- Consumer throughput and lag.
- End-to-end event propagation delay.
- Retry and dead-letter volume.
- Replication health and storage usage.
- Rebalance frequency and recovery duration.

## 3. Key Metrics

| Component | Metrics |
|---|---|
| Producer | Events/sec, bytes/sec, send latency, failures |
| Broker | Request latency, disk I/O, network use, partition health |
| Consumer | Events/sec, processing duration, lag, failures |
| End-to-end | Event age, durable application delay, reconciliation time |
| Reliability | Under-replicated partitions, offline partitions, replay outcomes |

Define whether a metric counts attempted, acknowledged, consumed, or durably applied events.

## 4. Partitioning

Choose partition keys based on ordering and workload distribution requirements. Hot keys can limit parallelism; excessive partition counts can increase operational overhead. Validate key distribution using representative event traffic.

Do not change partitioning without reviewing ordering assumptions and consumer behavior.

## 5. Producer and Consumer Tuning

Evaluate batching, compression, producer concurrency, consumer concurrency, fetch behavior, and processing batch size. Keep acknowledgement and replication settings aligned with durability requirements.

Increasing consumer replicas does not necessarily increase throughput beyond the available partition parallelism or downstream capacity.

## 6. Backpressure and Lag

Monitor lag by consumer group and partition. Determine whether the cause is insufficient consumers, expensive processing, downstream failures, rebalances, or hot partitions.

Use bounded retry behavior and an explicit dead-letter strategy. Prevent retry storms and avoid uncontrolled replay during a live incident.

## 7. Benchmark Scenarios

Test steady traffic, bursts, large events, uneven keys, broker loss, consumer restart, slow database dependencies, and backlog recovery. Include duplicate delivery and replay correctness checks.

## 8. Acceptance Criteria

Meet the required event throughput and freshness objectives while preserving ordering, durability, idempotency, and acceptable recovery behavior.

## 9. Reporting

Record successful processing throughput, latency percentiles, lag, replication health, resource use, and business-state reconciliation results.
