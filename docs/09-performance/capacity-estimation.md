
# Capacity Estimation

## 1. Purpose

Estimate the infrastructure and service capacity required to support DGCM workload demand, control-plane traffic, marketplace activity, and recovery headroom.

## 2. Estimation Inputs

Collect:

- Workload arrival rate and burst distribution.
- GPU model, GPU count, memory, CPU, RAM, storage, and network requirements.
- Average and percentile workload duration.
- Checkpoint frequency, size, and transfer behavior.
- Scheduling and marketplace request rates.
- Provider and node failure rates where evidence exists.
- Regional placement restrictions and tenant quotas.
- Growth assumptions and required failure headroom.

Label each input as measured, inferred, or assumed.

## 3. First-Order Workload Capacity

For a homogeneous workload class, let:

- \(\lambda\) = average arrival rate in workloads per second.
- \(W\) = average time each workload occupies the relevant resource, in seconds.
- \(N\) = average concurrent workloads.

By Little's Law, under a stable system:

\[
N = \lambda W
\]

This estimates average concurrency, not the number of GPUs required for burst peaks or heterogeneous jobs.

If each workload requires \(g\) GPUs on average, the first-order occupied GPU estimate is:

\[
G_{\text{occupied}} \approx \lambda W g
\]

Add headroom for burst demand, placement constraints, failures, maintenance, and GPU fragmentation. Validate the estimate with trace-driven or representative simulations.

## 4. Service Capacity

Estimate control-plane capacity independently for the API gateway, identity, workload, marketplace, capacity, scheduler, checkpoint, billing, and prediction services.

Account for:

- Requests or events processed per unit time.
- CPU and memory per replica.
- Database and cache operations per request.
- Kafka partitioning and consumer parallelism.
- Network and serialization overhead.
- Retry amplification and recovery bursts.

Do not infer service capacity from replica count alone.

## 5. Headroom and Failure Scenarios

Model normal, peak, burst, and degraded modes. Include loss of a node, provider, availability zone, region, or service replica where relevant. A region cannot provide failover capacity unless the remaining eligible GPU inventory and dependent infrastructure have sufficient headroom.

## 6. Estimation Method

1. Build a workload-class inventory.
2. Gather measured arrival and duration distributions.
3. Calculate baseline concurrency.
4. Apply GPU and non-GPU resource requirements.
5. Add explicit burst and failure scenarios.
6. Model placement constraints and fragmentation.
7. Validate with load tests and simulations.
8. Compare predicted and observed utilization.
9. Update assumptions as real workload data becomes available.

## 7. Capacity Review

Revisit estimates after major changes to workload mix, GPU fleet, scheduler policy, provider distribution, service architecture, or traffic volume.

## 8. Outputs

Publish estimated capacity by region, GPU type, service, and scenario, together with assumptions, confidence, bottlenecks, and a recommended scaling or procurement plan.
