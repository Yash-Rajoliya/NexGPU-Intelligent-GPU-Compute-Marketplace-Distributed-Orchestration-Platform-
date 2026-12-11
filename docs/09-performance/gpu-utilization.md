
# GPU Utilization

## 1. Purpose

Define how DGCM measures GPU utilization and identifies idle, underused, saturated, unhealthy, or unavailable compute resources.

## 2. Utilization Dimensions

GPU utilization is multidimensional. Track separately:

- Compute utilization over time.
- GPU memory used and available.
- Memory bandwidth where supported.
- Power and thermal behavior.
- Active workload count and allocated GPU count.
- Eligible, reserved, allocated, and unavailable GPU capacity.
- Workload throughput and application progress.
- Idle time between workload assignments.

High compute utilization does not necessarily mean high application throughput. Similarly, low utilization may be expected for latency-sensitive inference or workloads waiting on data.

## 3. Metrics and Definitions

For a defined measurement window:

\[
U_{\text{compute}} =
\frac{\text{measured active compute time}}
{\text{total eligible observation time}}
\times 100\%
\]

Use hardware telemetry definitions consistently. Do not treat missing telemetry as zero utilization.

Track both device-level and workload-level metrics, and distinguish utilization while eligible from time unavailable due to maintenance or failure.

## 4. Data Collection

Collect provider-agent telemetry at an approved interval. Include timestamps, GPU identity, node, cluster, provider, health state, and measurement source. Validate freshness and reject unauthorized or inconsistent inventory updates.

Protect tenant privacy when associating hardware metrics with workloads.

## 5. Diagnosis of Low Utilization

Investigate:

- Insufficient workload demand.
- Workloads queued for CPU, memory, storage, or network resources.
- Small batch sizes or poor parallelism.
- GPU memory constraints.
- Data-loading bottlenecks.
- Placement fragmentation and topology restrictions.
- Idle reservations and long gaps between jobs.
- Telemetry gaps or inaccurate device attribution.

## 6. Optimization

Potential measures include improved workload placement, batching where application semantics allow it, reducing data-loading stalls, matching GPU types to workload requirements, releasing idle reservations, and improving admission forecasting.

Do not force higher utilization by violating quotas, isolation, deadlines, or workload requirements.

## 7. Marketplace and Provider Implications

Use verified utilization and availability signals to support provider reporting, capacity planning, and pricing analysis. Distinguish physical utilization from billable allocation time and marketplace availability.

## 8. Validation

Measure application throughput, job completion time, reliability, cost, and utilization before and after an optimization. A utilization increase is beneficial only if overall service and workload outcomes remain acceptable.
