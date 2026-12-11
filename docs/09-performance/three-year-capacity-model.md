
# Three-Year Capacity Model

## 1. Purpose

Support long-range planning for DGCM's compute marketplace, regional footprint, platform architecture, and infrastructure investment over a 36-month horizon.

## 2. Forecast Limitations

Three-year forecasts are strategic scenarios, not precise operational predictions. GPU hardware, workload demand, model efficiency, provider economics, and cloud pricing may change materially over this period.

Use ranges and explicit assumptions. Avoid treating a single growth curve as a commitment.

## 3. Planning Dimensions

Model demand and supply by:

- Region and availability zone.
- GPU generation and accelerator class.
- Training, fine-tuning, inference, and batch workloads.
- On-demand, spot, and reserved capacity.
- Provider type and concentration.
- Peak concurrency and workload duration.
- Network, storage, and data-locality requirements.
- Control-plane service and event-processing load.
- Recovery capacity and disaster-recovery requirements.

## 4. Scenario Model

Build low, expected, and high-growth scenarios. Each scenario should state:

- Tenant and workload growth assumptions.
- Expected workload mix and resource intensity.
- Provider onboarding and attrition.
- GPU supply and replacement cadence.
- Regional expansion schedule.
- Performance and utilization assumptions.
- Unit-cost and infrastructure-cost assumptions.
- Failure and recovery capacity requirements.

Do not combine unrelated best-case assumptions into a single optimistic scenario without identifying the risk.

## 5. Fleet Strategy

Evaluate provider diversity, hardware generations, geographic concentration, supply commitments, and compatibility. Account for the possibility that some nominal GPU capacity cannot satisfy a specific workload class.

Compare provider-supplied capacity with owned or reserved capacity only where the corresponding operating and commercial models exist.

## 6. Architecture and Scaling Reviews

At each planning horizon, review whether current database, Kafka, scheduling, identity, telemetry, and regional designs remain suitable.

Identify likely architectural pressure points, such as hot marketplace listings, high-volume capacity events, cross-region state coordination, large checkpoint transfers, and concentrated scheduler contention.

Use measured growth and load-test evidence to trigger architecture changes.

## 7. Investment and Cost Model

Estimate total cost by major category:

- GPU capacity or provider payments.
- Network and data transfer.
- Checkpoint and object storage.
- Database and messaging infrastructure.
- Control-plane compute.
- Monitoring and security.
- Regional redundancy and recovery.
- Engineering and operational overhead.

State unit prices, utilization assumptions, contract terms, and uncertainty. Treat pricing inputs as time-sensitive.

## 8. Resilience Planning

Model loss of a major provider, region, GPU type, or infrastructure dependency. Determine which workloads can be moved, restarted, or delayed and what remaining capacity is required.

A three-year growth plan should include migration and decommissioning paths for obsolete hardware and services.

## 9. Governance

Review strategic scenarios at least quarterly or after material changes in demand, supply, economics, or product direction. Keep the forecast versioned and preserve previous assumptions for comparison.

## 10. Outputs

Produce a 36-month capacity range, regional and GPU-class supply strategy, architecture investment roadmap, cost scenarios, key risks, and decision points requiring earlier action.
