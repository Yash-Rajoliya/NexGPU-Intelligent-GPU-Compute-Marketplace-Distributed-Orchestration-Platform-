# GPU Isolation

## 1. Purpose

Define isolation controls for GPU resources shared or allocated by the Dynamic GPU Cluster & AI Compute Marketplace. GPU isolation must protect tenant confidentiality, workload integrity, provider infrastructure, and scheduler correctness.

## 2. Isolation model

The platform distinguishes four isolation dimensions:

1. **Allocation isolation:** only GPUs assigned by the scheduler may be used by a workload.
2. **Process isolation:** a tenant must not inspect or interfere with unrelated GPU processes.
3. **Memory isolation:** one workload must not read residual or live device memory belonging to another workload.
4. **Control-plane isolation:** tenant workloads must not access device-management credentials, provider-agent APIs, or scheduler internals.

Hardware and driver capabilities differ. DGCM must not promise stronger isolation than the underlying device and runtime can enforce.

## 3. Allocation controls

- Maintain a canonical inventory of GPUs, device identifiers, topology, memory capacity, health, and ownership.
- Represent allocations as durable reservations associated with a workload and placement generation.
- Prevent concurrent exclusive allocations of the same GPU.
- Reconcile scheduler reservations with Kubernetes device assignments and observed device state.
- Make allocation and release operations idempotent.
- Reject stale release or completion events that reference an earlier placement generation.
- Do not accept device identifiers supplied directly by tenants as authorization to access a GPU.

## 4. Sharing policy

Classify supported GPU modes:

- **Exclusive device:** one workload owns the full device.
- **Hardware-partitioned device:** workloads receive supported hardware partitions, such as MIG instances, when available and configured.
- **Time-sliced device:** multiple workloads share a device through a supported scheduling mechanism.
- **Unsupported sharing:** use exclusive allocation or reject the requested placement.

Time slicing must not be treated as equivalent to hardware-enforced memory and fault isolation. The platform must disclose applicable performance and isolation limitations to providers and tenants.

## 5. Memory and lifecycle hygiene

- Use supported driver/runtime operations to initialize, reset, or clear device state when releasing allocations.
- Validate cleanup completion before assigning a device to a different trust domain.
- Apply device-specific reset or quarantine procedures after driver faults or suspected compromise.
- Avoid returning a device to available capacity when its health or cleanup status is unknown.
- Do not assume that resetting a device proves the host or firmware is trustworthy.

## 6. Node and driver trust

GPU nodes must run approved driver versions and supported device plugins. Provider-agent reports should be reconciled with platform-observed inventory rather than accepted as the sole source of truth.

Where the threat model requires it, use measured boot, host attestation, signed node images, and controlled driver updates. Attestation availability and coverage must be recorded explicitly; missing attestation must not be represented as successful verification.

## 7. Scheduling integration

The scheduler must consider:

- Device type and count.
- Available device memory.
- Required partition profile.
- Interconnect and topology constraints.
- Driver/runtime compatibility.
- Workload trust class.
- Exclusive versus shared allocation policy.
- Node health and cleanup status.

A placement is not valid until required capacity and device resources have been reserved successfully.

## 8. Incident handling

When cross-tenant access, device-memory leakage, or GPU runtime compromise is suspected:

1. Stop new assignments to the affected device or node.
2. Quarantine impacted workloads.
3. Capture driver, kernel, device, and scheduler telemetry.
4. Revoke credentials that may have been exposed.
5. Perform controlled device and node recovery.
6. Notify affected stakeholders according to the incident policy.

## 9. Validation criteria

- Concurrent requests cannot obtain the same exclusive device.
- Stale scheduler events cannot release current allocations.
- Unsupported sharing modes are rejected.
- Unhealthy or uncleared devices remain unavailable.
- Tenant workloads cannot access host-management interfaces.
- The advertised isolation level matches tested hardware and runtime capabilities.