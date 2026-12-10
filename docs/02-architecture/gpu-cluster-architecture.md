
# GPU Cluster Architecture

## 1. Purpose

Describe how GPU providers, clusters, nodes, GPU devices, telemetry, and runtime capacity are represented and managed by the platform.

## 2. Resource Hierarchy

The logical hierarchy is:

1. Provider.
2. Cluster.
3. Node.
4. GPU device.
5. Optional GPU partition or allocatable device slice, when supported.
6. Workload allocation referencing the relevant allocatable resources.

The resource model must distinguish physical devices from logical allocatable units. GPU partitioning and sharing are hardware-, driver-, and runtime-dependent capabilities.

## 3. Provider and Cluster Registration

A provider enrolls through an authenticated workflow. Cluster registration records region, runtime capabilities, network characteristics, supported GPU types, and operational metadata.

Registration does not by itself establish that every reported resource is healthy, eligible, or trusted. Inventory should pass validation and applicable provider-verification policy.

## 4. Node Inventory

Node inventory may include:
- Stable node identifier.
- Provider and cluster ownership.
- CPU and memory capacity.
- Operating-system and runtime versions.
- GPU inventory and device identifiers.
- Network and storage capabilities.
- Health state and last observation time.
- Agent version and capability report.

Inventory fields must have documented sources and freshness expectations.

## 5. GPU Resource Model

Each GPU record should distinguish:
- Physical device identity.
- Device model and supported features.
- Total and allocatable memory.
- Current allocation and observed utilization.
- Health and error status.
- Supported partitioning or sharing modes.
- Driver and runtime compatibility.
- Provider and node ownership.
- Last successful report and observation source.

Reported utilization is telemetry, not a guarantee of available memory or schedulable capacity.

## 6. Capacity State

Capacity may be classified as:
- **Reported:** present in the latest accepted inventory.
- **Healthy:** passes configured health checks.
- **Eligible:** satisfies platform, provider, and workload policies.
- **Reserved:** claimed under the reservation protocol.
- **Allocated:** committed to a workload.
- **Unavailable:** offline, unhealthy, quarantined, or administratively disabled.

The exact state machine and transitions must be defined in the capacity and scheduler contracts.

## 7. Telemetry and Health

Provider agents report inventory and health observations. The platform validates identity, schema, timestamps, sequence information where available, and plausible resource transitions.

A disconnected agent or stale report should trigger a freshness policy. Previously reported capacity must not remain indefinitely eligible.

## 8. Cluster and GPU Failures

A health failure may trigger:
1. Marking the affected resource unavailable or quarantined.
2. Preventing new allocations.
3. Identifying affected workloads.
4. Evaluating checkpoint and recovery capability.
5. Reconciling reservations and runtime state.
6. Recording the incident and provider-facing outcome.

Do not release an allocation solely because a heartbeat disappeared; verify the ownership and recovery protocol to avoid conflicting execution.

## 9. Isolation and Trust

The cluster architecture must document host access, GPU device exposure, container privileges, network boundaries, and any hardware isolation capabilities. Provider trust and hardware attestation must be treated as separate capabilities.

## 10. Scaling and Placement

Capacity ingestion, inventory queries, and health aggregation should scale independently from workload execution. Scheduling must consider locality and topology only where the required topology information is available and sufficiently fresh.

## 11. Observability

Track registered and eligible GPU counts, freshness, utilization, allocation conflicts, GPU failures, node failures, agent connectivity, and capacity changes by approved bounded dimensions.

## 12. Validation

Test inventory consistency, stale telemetry, device removal, agent restart, concurrent allocation, health transitions, and recovery after node or cluster failure.
