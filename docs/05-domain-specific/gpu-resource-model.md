# GPU Resource Model

## 1. Purpose

Define a normalized representation of GPU resources that can be discovered, priced, scheduled, monitored, and billed consistently.

## 2. Resource hierarchy

A resource is modeled using the following hierarchy:

- **Provider:** The organization operating the infrastructure.
- **Region:** The geographic and operational deployment boundary.
- **Cluster:** A group of managed compute nodes.
- **Node:** A host with CPU, memory, storage, networking, and attached accelerators.
- **GPU device:** A physical accelerator with a vendor, model, memory capacity, and capabilities.
- **GPU partition:** An isolated device slice when supported by the hardware and runtime.
- **Allocation:** A time-bounded reservation of resources for a workload.

A physical GPU and a partition of that GPU must not be advertised as independent full GPUs simultaneously.

## 3. Resource attributes

| Attribute | Meaning |
|---|---|
| `provider_id` | Stable provider identifier |
| `region_id` | Region in which the resource is operated |
| `cluster_id` | Owning cluster |
| `node_id` | Stable node identifier |
| `device_id` | Stable GPU identifier within the inventory namespace |
| `vendor` | Hardware vendor |
| `model` | GPU model or accelerator SKU |
| `memory_bytes` | Device memory capacity in bytes |
| `compute_capability` | Vendor/runtime-specific capability descriptor |
| `partition_profile` | Supported partition profile, if applicable |
| `interconnect` | Available GPU-to-GPU and host connectivity |
| `driver_version` | Installed driver version |
| `runtime_versions` | Supported CUDA, ROCm, or other runtime versions |
| `health_state` | Latest normalized health state |
| `allocatable_state` | Whether the resource may be considered for new allocations |
| `observed_at` | Time the inventory or health data was observed |
| `inventory_version` | Version used to detect stale or conflicting snapshots |

Implementation-specific hardware details should be preserved in structured extension fields rather than discarded during normalization.

## 4. Resource accounting

Track separately:

- **Physical capacity:** Installed hardware capacity.
- **Advertised capacity:** Capacity exposed commercially.
- **Allocatable capacity:** Capacity eligible for new placement after health, reservation, and policy checks.
- **Reserved capacity:** Capacity committed to a reservation or allocation.
- **Consumed capacity:** Capacity currently used by running workloads.
- **Unavailable capacity:** Capacity withheld because of maintenance, failure, isolation, or operator policy.

These values have different meanings. Do not derive allocatable capacity from physical capacity alone.

For a non-partitioned GPU, the scheduler should enforce exclusive device ownership unless an explicitly supported sharing policy exists. For partitioned or shared devices, allocation must use the appropriate enforceable resource unit.

## 5. Normalization and units

Store memory and storage in integer bytes. Represent durations in a defined unit, preferably milliseconds or seconds according to the API contract. Represent prices as decimal amounts with an explicit currency and billing unit, such as currency per GPU-second or GPU-hour.

Do not compare raw vendor-specific utilization metrics without documenting their semantics.

## 6. Lifecycle

`DISCOVERED → VERIFIED → ELIGIBLE → ALLOCATED → RELEASED`

A device can instead move into `QUARANTINED`, `UNHEALTHY`, `MAINTENANCE`, or `RETIRED`. These states are not interchangeable: a temporary telemetry failure may require a different recovery path from a confirmed hardware fault.

## 7. Inventory consistency

Provider agents emit versioned observations. The capacity service validates identity, freshness, and resource ownership before updating the canonical inventory. Duplicate or out-of-order reports must not create duplicate devices or reverse a newer state.

Allocation operations must validate the current inventory version or equivalent capacity generation. If the inventory changed since candidate selection, the scheduler must revalidate before committing.

## 8. Resource constraints

Workloads may request:

- GPU count and model constraints
- Minimum device memory
- Required driver and runtime versions
- CPU, RAM, local disk, and network bandwidth
- GPU interconnect or topology requirements
- Confidentiality, region, and provider trust requirements
- Partitioning or exclusive-device requirements

The scheduler should distinguish hard constraints from soft preferences.

## 9. Auditability

Inventory changes, device quarantine, capacity publication, reservation, allocation, and release must be traceable to an actor or system component and a timestamp. Do not expose serial numbers or host identifiers publicly unless policy explicitly permits it.