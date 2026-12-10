# Capacity Fragmentation

## 1. Purpose

Explain why GPU capacity may remain unused even when a workload is waiting, and define controls for measuring and reducing fragmentation without violating workload or reservation guarantees.

## 2. Types of fragmentation

- **GPU-count fragmentation:** Free devices exist, but not enough are available together.
- **Memory fragmentation:** Available device memory cannot satisfy the requested memory or allocation pattern.
- **Topology fragmentation:** Enough GPUs exist, but not in a required connected group.
- **Model fragmentation:** Free GPUs are of incompatible models or capabilities.
- **Partition fragmentation:** Available GPU slices do not match requested partition profiles.
- **Regional fragmentation:** Capacity exists in other regions but cannot be used because of latency, residency, or locality constraints.
- **Reservation fragmentation:** Capacity is committed to separate time windows or tenants and cannot be freely combined.
- **Resource-vector fragmentation:** GPU capacity exists, but CPU, RAM, storage, or network constraints prevent placement.

## 3. Measurement

Track fragmentation by resource class, region, and time window. Useful indicators include:
- Allocatable versus unallocatable GPU capacity
- Free devices by model
- Largest feasible device group
- Requests blocked despite free capacity
- Idle reserved capacity
- Failed placements by constraint
- Average wait time by requested resource shape

A single utilization percentage cannot fully describe fragmentation.

## 4. Root-cause classification

When a request cannot be placed, record the limiting constraint: device count, memory, model, topology, CPU, host RAM, trust, region, reservation, or stale inventory.

Distinguish genuine fragmentation from unavailable, unhealthy, reserved, or policy-ineligible capacity.

## 5. Mitigation strategies

### Better placement ordering
Use best-fit or topology-aware packing to preserve scarce configurations for workloads that require them.

### Workload shaping
Offer compatible alternatives only when they satisfy the workload's declared requirements and the tenant consents to them.

### Reservation management
Expire unused holds, enforce bounded reservation windows, and expose unused committed capacity to authorized owners where policy permits.

### Defragmentation
Migrate, checkpoint, or restart workloads to consolidate resources only when supported and when expected benefit exceeds interruption and transfer cost.

### Capacity planning
Use historical demand and workload shapes to inform provider capacity acquisition and regional supply decisions.

## 6. Safety constraints

Never overcommit physical resources merely to improve a fragmentation metric. Do not preempt non-preemptible workloads for routine packing without authorization. Do not relax topology, trust, residency, or isolation requirements automatically.

## 7. Optimization objective

A policy may balance utilization, placement success, cost, completion time, and disruption:

`objective = utilization_benefit - placement_delay_penalty - migration_cost - interruption_risk`

The objective is conceptual and requires normalized terms and workload-aware weights. Hard constraints remain mandatory.

## 8. Simulation and rollout

Evaluate packing and defragmentation strategies with representative workload traces, heterogeneous GPU inventories, reservation patterns, and failure scenarios. Use gradual rollout and compare against a baseline.

## 9. Observability

Track fragmentation by category, mitigation attempts, successful consolidations, migrations triggered, lost work, and changes in placement latency.

## 10. Governance

Make defragmentation policy versioned and auditable. Provide controls to disable migration-based optimization during incidents or when provider conditions make movement unsafe.