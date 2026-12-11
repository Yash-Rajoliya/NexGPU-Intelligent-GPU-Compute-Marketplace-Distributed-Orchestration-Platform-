
# One-Year Capacity Model

## 1. Purpose

Plan DGCM capacity for the next 12 months using observed demand, expected growth, provider onboarding, workload mix, and reliability requirements.

## 2. Planning Principles

A one-year forecast must distinguish measured baseline data from assumptions. Update the forecast as actual usage, provider supply, workload duration, GPU mix, and marketplace activity change.

Create monthly projections for at least:

- Workload submissions and admitted jobs.
- GPU-hours consumed and peak concurrent GPUs.
- Eligible supply by GPU model and region.
- API requests and marketplace operations.
- Scheduler decisions and queue demand.
- Telemetry events and Kafka traffic.
- Checkpoint bytes and restore demand.
- Database growth and object-storage retention.
- Operational cost and reserved capacity.

## 3. Forecast Model

For an input metric \(X_0\) and assumed monthly growth rate \(r\), a simple compound-growth estimate is:

\[
X_m = X_0(1+r)^m
\]

where \(m\) is the number of months after the baseline.

This model is appropriate only when the growth assumption is plausible for that metric. Provider supply, GPU capacity, request rate, and storage growth may follow different trajectories.

For seasonal or rapidly changing demand, use historical time series and scenario-based forecasting instead of a single compound rate.

## 4. Demand Scenarios

Maintain at least three scenarios:

- **Conservative:** slower tenant acquisition and limited provider expansion.
- **Expected:** demand and supply consistent with the current business plan.
- **High growth:** faster onboarding, higher peak concurrency, or a more demanding workload mix.

For each scenario, specify growth assumptions and confidence. Do not assign precise probabilities without supporting evidence.

## 5. GPU Supply Planning

Forecast supply by GPU type, region, provider, and availability class. Apply eligibility, maintenance, failure, topology, and reservation constraints.

Evaluate whether remaining capacity can absorb a provider or zone outage. Nominal aggregate GPU count can conceal shortages of a particular model or region.

## 6. Control-Plane Scaling

Project request and event volume independently for each service. Estimate resource needs using benchmarked throughput per replica and a headroom policy.

Account for database, Kafka, cache, network, and external dependency limits. Avoid extrapolating linear replica scaling unless measurements demonstrate it.

## 7. Storage and Retention

Project growth in:

- Workload and audit metadata.
- Marketplace bids, auctions, and reservations.
- Capacity history and aggregated telemetry.
- Billing and settlement records.
- Kafka retained events.
- Checkpoint objects and metadata.

Define retention and archival rules according to operational, legal, and recovery requirements.

## 8. Capacity Review Cadence

Review actual-versus-forecast demand monthly or at the organization's approved cadence. Reforecast after major tenant onboarding, new GPU supply, regional expansion, product changes, or sustained forecast error.

## 9. Deliverables

Publish monthly demand and supply projections, capacity gaps, procurement lead times, scaling actions, expected cost, assumptions, and accountable owners.
