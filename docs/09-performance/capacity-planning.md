
# Capacity Planning

## 1. Purpose

Define the recurring process for matching DGCM compute supply and platform infrastructure to expected workload demand.

## 2. Planning Principles

- Plan using eligible capacity rather than nominal inventory.
- Separate demand forecasts from committed provider supply.
- Model workload classes independently where resource requirements differ.
- Include peak, burst, failure, maintenance, and recovery scenarios.
- Treat cost, utilization, latency, reliability, and fairness as joint constraints.
- Record assumptions and forecast confidence.

## 3. Planning Inputs

Gather workload arrivals, runtime distributions, GPU requirements, queue age, placement rejection reasons, provider availability, hardware compatibility, utilization, checkpoint demand, API traffic, event volume, and storage growth.

Include supply lead times, provider churn, regional restrictions, and commercial commitments where relevant.

## 4. Planning Cycle

1. Collect actual demand and supply data.
2. Validate data freshness and quality.
3. Produce baseline, peak, and growth forecasts.
4. Calculate capacity by GPU model and region.
5. Estimate service, database, broker, cache, and storage requirements.
6. Model provider, node, and regional failures.
7. Compare forecasts against available and committed capacity.
8. Identify gaps, bottlenecks, and procurement or scaling actions.
9. Assign owners and target dates.
10. Review actual-versus-forecast outcomes.

## 5. Capacity Categories

Track capacity separately as:

- Discovered.
- Pending provider or security validation.
- Healthy and eligible.
- Reserved.
- Allocated.
- Unavailable or under maintenance.
- Quarantined.
- Retired.

Only categories approved by the scheduling and marketplace policies should be treated as allocatable supply.

## 6. Scaling Decisions

Possible responses to a capacity gap include onboarding providers, acquiring additional hardware, expanding a region, changing workload admission, improving placement efficiency, or adjusting approved reservation policy.

Do not rely on utilization optimization alone when the actual issue is a shortage of a specific GPU type or region.

## 7. Capacity Triggers

Define thresholds for queue age, eligible capacity, placement failures, GPU-class scarcity, service saturation, database headroom, and event lag. Base thresholds on measured behavior and business requirements.

## 8. Governance

Capacity plans should have a named owner, review cadence, assumptions, forecast version, risk register, and approved actions. Update the plan after significant demand or supply changes.

## 9. Outputs

Publish a capacity forecast, regional/GPU-class gap analysis, scaling plan, infrastructure budget, risk assessment, and next review date.
