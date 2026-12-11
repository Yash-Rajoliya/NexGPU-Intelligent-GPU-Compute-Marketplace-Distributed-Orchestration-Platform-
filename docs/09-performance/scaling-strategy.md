
# Scaling Strategy

## 1. Purpose

Define how DGCM scales compute resources and platform services while maintaining workload correctness, availability, and predictable performance.

## 2. Scaling Dimensions

- **Horizontal:** add or remove service replicas.
- **Vertical:** increase or decrease resources assigned to a service instance.
- **GPU supply:** onboard, reserve, or retire eligible accelerators.
- **Data platform:** scale database, broker, cache, and storage capacity.
- **Regional:** expand capacity into additional regions or zones.
- **Workload admission:** apply approved limits, queueing, quotas, or deferral when demand exceeds supply.

## 3. Scaling Signals

Use a combination of:

- Request rate and latency.
- CPU and memory saturation.
- Queue depth and oldest-item age.
- Kafka lag and processing rate.
- Database connection and transaction pressure.
- Eligible GPU capacity and placement rejection reasons.
- GPU-class-specific demand.
- Checkpoint and storage throughput.
- Forecast demand and provider supply changes.

CPU utilization alone is insufficient for GPU marketplace scaling.

## 4. Scaling Policies

Define thresholds, measurement windows, scale-up/down rates, cooldowns, minimum and maximum replicas, and safe limits. Avoid rapid oscillation by using suitable stabilization and cooldown policies.

For workload-driven scaling, ensure that queued demand reflects actual work and does not double-count retries or duplicate events.

## 5. Stateful and Coordinated Services

Before horizontally scaling the scheduler or other stateful components, verify shared durable state, leader/lease behavior, fencing, idempotency, and concurrency control. Additional replicas do not automatically improve throughput.

Database and Kafka scaling may require partitioning, schema or query changes, and operational migration plans.

## 6. GPU Capacity Scaling

Scale GPU supply by workload-compatible type, region, memory, and topology. Apply provider verification and health validation before publishing capacity as eligible.

Use demand forecasts as planning inputs, not as authority to allocate unverified resources.

## 7. Scale-Down Safety

Before removing capacity, confirm that active workloads, reservations, checkpoints, and migration policies are respected. Prevent termination of resources that still hold active workload state unless an approved interruption or recovery procedure applies.

## 8. Degraded-Mode Scaling

Plan for loss of a service replica, provider, node, region, or dependency. Remaining resources must have sufficient headroom to handle the expected failover and replay load.

## 9. Validation

Load-test scale-up, scale-down, rolling replacement, cold start, backlog recovery, and provider onboarding. Verify both performance and correctness.

## 10. Governance

Document each scaling policy, owner, trigger, limits, dependencies, failure behavior, and rollback procedure.
