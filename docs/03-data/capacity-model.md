# Capacity Data Model

## 1. Purpose

Define the provider, cluster, node, GPU, health, and capacity records used
to advertise and allocate compute resources.

## 2. Entity Hierarchy

`Provider -> Cluster -> Node -> GPU Device`

Capacity snapshots and health reports are observations associated with this
hierarchy. A snapshot should include its observation time and source.

## 3. Cluster

Suggested fields:
- `id`
- `provider_id`
- `name`
- `region`
- `availability_zone`
- `orchestrator_type`
- `cluster_state`
- `registered_at`
- `last_heartbeat_at`

## 4. Node

Suggested fields:
- `id`
- `cluster_id`
- `provider_node_ref`
- `hostname_alias`
- `node_state`
- `cpu_capacity_millicores`
- `memory_capacity_bytes`
- `last_heartbeat_at`
- `agent_version`

Avoid collecting hostnames or network details that are not required for
operation. Apply access restrictions to provider infrastructure metadata.

## 5. GPU Device

Suggested fields:
- `id`
- `node_id`
- `provider_gpu_ref`
- `vendor`
- `model`
- `memory_bytes`
- `compute_capability`
- `device_state`
- `last_observed_at`

GPU inventory identifiers must remain stable enough to correlate telemetry,
reservations, and health changes.

## 6. Capacity Snapshot

Suggested fields:
- `id`
- `cluster_id`
- `node_id`
- `gpu_device_id` where device-level granularity is needed
- `observed_at`
- `total_gpu_count`
- `allocatable_gpu_count`
- `reserved_gpu_count`
- `unavailable_gpu_count`
- `source_version`

A snapshot is historical evidence, not a lock. The scheduler must obtain
a reservation or equivalent atomic allocation before dispatch.

## 7. Health Reports

Health observations may include:
- Agent connectivity
- Node readiness
- GPU health
- GPU memory and utilization
- Temperature and power telemetry
- Driver or runtime compatibility
- Recent hardware or process errors

Use bounded, validated fields and keep high-frequency telemetry in an
appropriate time-series store rather than unbounded relational rows.

## 8. State Semantics

Possible node states:
`PROVISIONING`, `READY`, `DEGRADED`, `DRAINING`, `UNAVAILABLE`, `TERMINATED`

Possible GPU states:
`AVAILABLE`, `RESERVED`, `ALLOCATED`, `UNHEALTHY`, `MAINTENANCE`

Define allowed transitions and ensure unhealthy or stale inventory cannot
be offered as allocatable capacity.

## 9. Freshness

Expose snapshot timestamps and define stale-data thresholds. If telemetry
is stale, scheduling policy should conservatively reduce or reject eligibility
rather than assuming that the last known state remains valid.

## 10. Indexing Candidates

- `(region, cluster_state)`
- `(cluster_id, node_state)`
- `(node_id, device_state)`
- `(gpu_profile, region, observed_at DESC)` on the relevant snapshot or
  inventory projection
- `(cluster_id, observed_at DESC)` for snapshot history