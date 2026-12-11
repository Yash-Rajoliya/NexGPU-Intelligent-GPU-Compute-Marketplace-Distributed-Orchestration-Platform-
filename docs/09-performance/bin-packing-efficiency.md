
# Bin-Packing Efficiency

## 1. Purpose

Evaluate how effectively the DGCM scheduler assigns heterogeneous workloads to available GPU resources while respecting resource, topology, fairness, and reliability constraints.

## 2. Packing Dimensions

Placement decisions may involve:

- GPU count and model.
- GPU memory requirements.
- CPU and host-memory requirements.
- GPU interconnect and topology.
- Node and region constraints.
- Gang-scheduling requirements.
- Workload duration and interruption tolerance.
- Reservations, quotas, and fair-share policy.

A single utilization percentage does not capture these constraints.

## 3. Metrics

Track:

- Eligible GPU capacity allocated to workloads.
- Workloads successfully placed.
- GPU memory and compute utilization.
- Unallocated capacity that cannot satisfy queued requests.
- Placement rejection reasons.
- Fragmentation by GPU model, memory, topology, and region.
- Queue wait and scheduling latency.
- Workload completion and failure rates.

## 4. Allocation Efficiency

A useful basic measure is:

\[
E_{\text{allocation}} =
\frac{\text{eligible capacity allocated}}
{\text{total eligible capacity}}
\times 100\%
\]

Define the capacity unit explicitly, such as GPU count, GPU-hours, or a normalized resource score. This measure is not equivalent to compute utilization or successful packing efficiency.

## 5. Scheduling Strategies

Potential strategies include best-fit, first-fit variants, topology-aware placement, workload-size grouping, reservation-aware placement, and placement scores that consider expected duration or fragmentation cost.

The chosen strategy must preserve scheduling correctness and tenant fairness.

## 6. Benchmark Scenarios

Test homogeneous and heterogeneous GPU fleets, mixed workload sizes, large multi-GPU jobs, topology constraints, long-running reservations, bursty arrivals, and provider failures.

Compare algorithms against the same workload trace and capacity snapshot.

## 7. Optimization Trade-Offs

More aggressive packing can reduce stranded capacity but may increase scheduling computation, reduce future flexibility, or create resource contention. Spreading workloads can improve fault isolation but increase fragmentation.

Evaluate the impact on queue latency, throughput, reliability, and cost rather than optimizing packing in isolation.

## 8. Acceptance Criteria

Define policy-specific objectives for placement success, queue latency, fragmentation, and fairness. Validate that the algorithm never allocates beyond eligible capacity or violates mandatory placement constraints.
