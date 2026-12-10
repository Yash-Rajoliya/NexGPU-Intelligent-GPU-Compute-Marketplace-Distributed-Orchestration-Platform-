# Topology-Aware Scheduling

## 1. Purpose

Place workloads according to the connectivity between GPUs, hosts, and data sources so communication overhead does not erase the benefits of accelerator capacity.

## 2. Topology dimensions

Relevant dimensions include:

- GPU-to-GPU links and bandwidth
- NUMA placement and PCIe topology
- NVLink or other accelerator interconnects
- Network interface and host-to-host bandwidth
- Switch, rack, and availability-zone boundaries
- Dataset, checkpoint, and image location

The scheduler should use observed and verified topology information rather than infer connectivity from GPU model alone.

## 3. Workload topology profiles

- **Single-device workload:** Requires one compatible GPU.
- **Single-node multi-GPU:** Requires a sufficient group of devices on one host.
- **Tightly coupled distributed training:** May require high-bandwidth links and predictable network latency.
- **Loosely coupled distributed work:** May tolerate cross-node placement.
- **Data-local workload:** Prefers resources near its dataset or checkpoint storage.

Profiles are defaults; explicit workload constraints remain authoritative.

## 4. Topology discovery

Provider agents or trusted infrastructure integrations report devices, links, node membership, and relevant network characteristics. The capacity service validates freshness and associates topology with a versioned inventory snapshot.

Missing topology information should reduce confidence or make a candidate ineligible when the workload explicitly requires a topology guarantee.

## 5. Placement algorithm

1. Apply hardware and security constraints.
2. Enumerate feasible device groups.
3. Verify required connectivity and topology.
4. Estimate communication cost for each candidate.
5. Consider data-transfer cost and locality.
6. Rank feasible groups by the configured objective.
7. Revalidate topology and reserve all required devices.
8. Verify the runtime received the expected device mapping.

## 6. Distributed placement

For multi-node workloads, placement may need to satisfy both per-node GPU requirements and cross-node network constraints. Gang scheduling or another coordinated reservation mechanism is required when all participants must start together.

A scheduler must not claim gang placement if it only reserves nodes independently.

## 7. Degraded topology

If a link or switch fails, mark affected topology edges degraded and reassess new placements. Running jobs require a workload-specific decision: continue with reduced performance, checkpoint and restart, or migrate when supported.

## 8. Metrics

Track communication-related job slowdown, topology constraint failures, cross-node traffic, link health, placement time, and the difference between predicted and observed performance.

## 9. Testing

Test single-node and multi-node placement, missing link metadata, stale topology snapshots, concurrent reservations, and link degradation. Validate policies against actual hardware and runtime behavior before promising performance levels.