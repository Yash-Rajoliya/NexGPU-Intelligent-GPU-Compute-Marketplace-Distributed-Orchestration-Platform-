# GPU Bin Packing

## 1. Purpose

Describe how the scheduler packs workloads onto available GPU resources while balancing utilization, performance, isolation, and future placement flexibility.

## 2. Problem definition

GPU placement is a constrained packing problem. Workloads consume multiple resource dimensions, and devices are not interchangeable merely because they have the same nominal memory capacity.

Constraints can include GPU model, memory, CPU, host RAM, device partitions, interconnect topology, runtime compatibility, and provider policy.

## 3. Strategies

### Best fit
Choose the smallest compatible resource set that can satisfy the workload. This can preserve larger devices for workloads that need them, but may create fragmentation.

### Worst fit
Prefer resources with more remaining capacity. This can spread load and preserve headroom, but may reduce packing density.

### First fit
Select the first feasible candidate under a stable ordering. This is simple and efficient but may be sensitive to candidate order.

### Topology-aware fit
Prefer a feasible placement that satisfies device connectivity and minimizes communication penalties.

### Cost-aware fit
Compare effective cost among feasible placements while retaining required reliability and performance.

## 4. Multi-dimensional feasibility

A candidate is feasible only when all mandatory dimensions pass. GPU count alone is insufficient: a workload requiring four tightly connected GPUs cannot necessarily run on four unrelated devices across multiple nodes.

For shared or partitioned GPUs, enforce the actual supported resource unit and isolation policy. Do not treat fractional memory accounting as proof of compute or memory isolation.

## 5. Fragmentation management

Fragmentation occurs when free capacity exists but cannot satisfy a particular request due to size, model, topology, or partition constraints.

Track:
- Free devices by model and region
- Largest feasible placement by topology
- Unallocated memory and partition capacity
- Requests rejected despite nonzero free capacity
- Reserved capacity that is idle or underused

Use compaction, reservation expiry, or workload migration only where the runtime and policy support them. Avoid moving running workloads merely to improve a theoretical utilization metric.

## 6. Placement objective

A policy may minimize a weighted objective:

`objective = a × cost + b × fragmentation_penalty + c × communication_penalty + d × risk_penalty`

All terms must be normalized, and hard constraints are evaluated before optimization. Weights should be versioned and evaluated against representative workloads.

## 7. Fairness and isolation

Packing must not allow one tenant to exceed quotas or monopolize shared capacity. Apply tenant limits and reservation rules before optimizing physical utilization.

## 8. Evaluation

Compare policies using utilization, job completion time, queue wait, rejection rate, energy or cost where measurable, fragmentation, and fairness. Use replay or simulation before deploying a new strategy.

## 9. Failure handling

When actual inventory differs from the scheduler's snapshot, discard or recompute the candidate and retry with bounded limits. Never resolve a packing conflict by silently exceeding a device's enforceable capacity.