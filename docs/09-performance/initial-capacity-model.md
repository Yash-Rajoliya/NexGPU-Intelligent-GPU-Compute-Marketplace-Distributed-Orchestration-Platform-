
# Initial Capacity Model

## 1. Purpose

Establish a baseline model for sizing the Dynamic GPU Cluster & AI Compute Marketplace (DGCM) during initial deployment and early workload onboarding.

## 2. Scope

Estimate capacity for:

- GPU workloads and provider inventory.
- API gateway and control-plane services.
- Marketplace and auction operations.
- Scheduler and capacity ingestion.
- Checkpoint and object-storage traffic.
- PostgreSQL, Kafka, and Redis.
- Monitoring, logging, and recovery headroom.

The model is a planning artifact. Replace assumptions with measured traffic and workload data before procurement or production commitments.

## 3. Required Inputs

Record each input, its source, unit, confidence, and last-updated date.

| Input | Symbol | Unit |
|---|---|---|
| Average admitted workload arrival rate | \(\lambda\) | workloads/second |
| Average GPU occupation duration | \(W\) | seconds |
| Average GPUs per workload | \(g\) | GPUs/workload |
| Peak-to-average demand factor | \(P\) | ratio |
| Target occupied-capacity ratio | \(U\) | fraction |
| Failure/maintenance reserve | \(F\) | fraction |
| Control-plane request rate | \(R\) | requests/second |
| Capacity telemetry rate | \(E\) | events/second |
| Average checkpoint size | \(S\) | bytes |
| Checkpoint frequency | \(C\) | checkpoints/workload/time |

## 4. First-Order GPU Estimate

For a stable workload population, Little's Law gives average concurrency:

\[
N = \lambda W
\]

A first-order occupied GPU estimate is:

\[
G_{\text{avg}} = \lambda W g
\]

For initial planning, an approximate provisioned GPU count is:

\[
G_{\text{planned}} =
\left\lceil
\frac{G_{\text{avg}} \cdot P}{U(1-F)}
\right\rceil
\]

This is a simplified sizing equation. Do not apply peak factor, utilization, and reserve factors mechanically if they overlap or have different definitions. Validate the model using workload-class distributions and simulations.

For heterogeneous workloads, calculate demand separately by GPU model and compatibility class.

## 5. Capacity Eligibility

Not every discovered GPU is eligible for allocation. Exclude or separately account for:

- Unhealthy or unverified devices.
- Maintenance capacity.
- Provider inventory awaiting approval.
- Devices incompatible with workload requirements.
- Capacity unavailable due to region, topology, or policy restrictions.
- Reserved capacity that cannot serve the modeled demand.

Plan from eligible capacity, not physical inventory alone.

## 6. Control-Plane Baseline

Size application services using measured requests, event processing rates, resource use per operation, and dependency limits. Model each service independently, including:

- API gateway and identity.
- Workload and marketplace services.
- Capacity and scheduler services.
- Checkpoint and billing services.
- Prediction service.

Account for replica overhead, readiness during rolling deployments, failure headroom, and database connection limits.

## 7. Data Platform Baseline

Estimate PostgreSQL storage and I/O from workload metadata, marketplace transactions, telemetry summaries, checkpoint metadata, and billing records. Estimate Kafka storage from event rate, average event size, retention, replication, and replay requirements. Size Redis for measured working-set memory and the chosen availability model.

Do not treat object storage for checkpoints as interchangeable with transactional database storage.

## 8. Initial Load Tests

Test representative steady load, peak load, bursts, provider disconnects, scheduler restart, database degradation, and checkpoint transfers. Measure latency percentiles, successful throughput, queue growth, utilization, and recovery duration.

## 9. Outputs

The initial capacity review should produce:

- Eligible GPU capacity by model and region.
- Expected and peak workload concurrency.
- Control-plane replica and resource estimates.
- Database, cache, Kafka, and object-storage estimates.
- Failure headroom and scaling triggers.
- Cost assumptions and confidence ranges.
- Known constraints and the date of the next review.
