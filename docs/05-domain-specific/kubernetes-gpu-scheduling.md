# Kubernetes GPU Scheduling

## 1. Purpose

Describe how marketplace-approved GPU allocations are translated into Kubernetes workloads while preserving resource limits, placement constraints, and ownership.

## 2. Responsibilities

- **Marketplace and capacity services:** Determine eligible commercial capacity and inventory.
- **Scheduler service:** Approve and reserve placement.
- **Kubernetes scheduler:** Place Pods according to cluster-visible resources and scheduling constraints.
- **Device plugin or vendor integration:** Advertise supported GPU resources to Kubernetes.
- **Provider agent:** Report infrastructure status and integrate with provider operations.
- **Billing service:** Record usage according to accepted terms and metering policy.

Avoid competing independent authorities for GPU allocation. The platform scheduler must coordinate with Kubernetes rather than assume its reservation automatically changes Kubernetes state.

## 3. Resource requests

GPU workloads typically declare accelerator resources through the device resource name exposed by the installed device plugin, alongside CPU and memory requests.

The exact resource key and device-sharing behavior depend on the GPU vendor, plugin, runtime, and cluster configuration. Validate them against the target deployment.

## 4. Placement constraints

Use appropriate Kubernetes scheduling features, which may include:
- Node selectors and node affinity
- Pod affinity and anti-affinity
- Taints and tolerations
- Topology spread constraints
- Runtime classes where required
- Resource requests and limits
- Custom scheduling gates or admission controls where supported

These mechanisms must reflect trusted, current capacity and must not expose private provider metadata unnecessarily.

## 5. Allocation workflow

1. Approve and reserve capacity in the platform control plane.
2. Confirm the target Kubernetes cluster and node inventory.
3. Create a Pod or workload object with required resources and constraints.
4. Ensure only the approved allocation can claim the reserved devices.
5. Wait for scheduler admission and runtime startup.
6. Validate that the actual device mapping matches the allocation.
7. Monitor Pod, node, and GPU health.
8. Reconcile terminal status and usage.
9. Release the allocation only after runtime resources are confirmed released.

## 6. Device and topology considerations

A Kubernetes GPU resource count may not express all required topology constraints. For tightly coupled multi-GPU workloads, validate device placement and supported topology-aware scheduling mechanisms.

GPU partitioning, time-slicing, and multi-process sharing must be explicitly configured and accounted for. Do not assume that a requested GPU resource always represents an exclusive physical device.

## 7. Failure handling

Handle Pending Pods, insufficient GPU resources, device-plugin failures, image-pull errors, node drain, eviction, and runtime crashes. Classify failures before retrying and avoid repeatedly creating equivalent Pods without reconciling existing ones.

## 8. Security

Use namespace isolation, least-privilege service accounts, admission policies, approved images, resource quotas, and restricted host access. GPU access does not justify privileged containers by default.

Do not permit untrusted tenants to mount arbitrary host paths, access container-runtime sockets, or obtain provider-agent credentials.

## 9. Observability

Correlate platform workload ID, allocation ID, Kubernetes namespace, Pod UID, node identity, and resource version. Track scheduling latency, Pending duration, GPU allocation discrepancies, and cleanup failures.

## 10. Testing

Validate GPU discovery, admission, resource enforcement, multi-GPU placement, node failure, Pod eviction, cancellation, and cleanup on the actual supported cluster configuration.

## 11. Limitations

Kubernetes resource requests alone do not provide cross-region allocation, commercial settlement, provider trust evaluation, or guaranteed live migration. These remain platform-level responsibilities.