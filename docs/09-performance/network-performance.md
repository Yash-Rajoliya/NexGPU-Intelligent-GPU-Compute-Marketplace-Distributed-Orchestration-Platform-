
# Network Performance

## 1. Purpose

Measure and optimize network behavior across the DGCM control plane, provider infrastructure, GPU workloads, storage, and inter-region communication.

## 2. Network Paths

Evaluate relevant paths between:

- Client and API gateway.
- Gateway and application services.
- Services and PostgreSQL, Kafka, and Redis.
- Provider agent and control-plane endpoints.
- GPU workers and required data sources.
- Checkpoint workers and object storage.
- Source and destination nodes during migration.
- Regions during replication and failover.

## 3. Key Metrics

- Round-trip latency percentiles.
- Throughput and bandwidth utilization.
- Packet loss and retransmissions.
- Connection establishment time.
- Connection resets and timeouts.
- Interface saturation and queue drops.
- DNS and service-discovery latency.
- TLS handshake and connection reuse behavior.
- Checkpoint and migration transfer duration.

## 4. Diagnosis

Correlate network metrics with service traces, node telemetry, and dependency health. Distinguish local interface saturation, cross-zone traffic, provider connectivity, DNS failures, security-policy drops, and remote service saturation.

Check whether apparent network latency is actually caused by queueing or processing at either endpoint.

## 5. Optimization

Potential measures include connection reuse, payload reduction, appropriate transfer concurrency, compression where beneficial, locality-aware placement, and improved routing. Assess CPU overhead and tail latency before enabling compression or increasing concurrency.

Maintain encryption, network policy, tenant isolation, and provider trust boundaries.

## 6. Checkpoint and Migration Traffic

Benchmark realistic object sizes, source/destination locations, concurrent transfers, and storage throttling. Use bounded concurrency to avoid starving workload traffic or control-plane operations.

## 7. Testing

Test normal and peak traffic, packet loss, elevated latency, connection resets, provider disconnection, and cross-region degradation. Ensure retries are bounded and respect the request deadline.

## 8. Acceptance Criteria

Verify end-to-end performance, stable error rates, security controls, and absence of resource starvation. Report throughput together with latency and retransmission behavior.
