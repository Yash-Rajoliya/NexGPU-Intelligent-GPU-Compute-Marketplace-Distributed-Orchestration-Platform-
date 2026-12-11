
# Capacity Operations Runbook

## 1. Purpose

Maintain accurate, safe, and usable GPU capacity across DGCM providers, clusters, nodes, and regions.

## 2. Capacity Signals

Monitor total and eligible GPUs, GPU memory, utilization, queue depth, placement failures, node health, provider-agent freshness, reservations, quota usage, fragmentation, and regional demand.

## 3. Capacity Discrepancy

1. Identify the affected provider, cluster, node, GPU, and region.
2. Compare provider-declared inventory with capacity-service records and live telemetry.
3. Check for stale heartbeats, duplicate inventory, node replacement, failed registration, and delayed events.
4. Mark unverified capacity unavailable until the discrepancy is resolved.
5. Reconcile inventory using the approved source-of-truth workflow.
6. Verify that marketplace listings and scheduler eligibility reflect the corrected state.

## 4. Capacity Shortage

- Identify affected workload classes, GPU models, memory requirements, and topology constraints.
- Review queue age, reservations, quotas, regional capacity, and provider availability.
- Consider eligible alternate regions or GPU types only when workload policy permits.
- Apply approved admission control, queue prioritization, or capacity procurement measures.
- Communicate material delays to affected stakeholders.

Do not bypass security, quota, or compatibility constraints to increase reported capacity.

## 5. Capacity Surplus or Underutilization

Review fragmentation, idle reservations, workload placement, provider availability, and pricing signals. Apply changes through approved scheduling or marketplace policies. Avoid abrupt policy changes that could violate reservations or disrupt active workloads.

## 6. Provider or Node Loss

Follow the node/GPU failure runbooks. Prevent new placements, reconcile active workloads, and release capacity only after workload and billing state are consistent.

## 7. Capacity Forecasts

Treat prediction outputs as decision support unless the production policy explicitly authorizes automated action. Monitor model freshness, forecast error, input drift, and disagreement with observed inventory. Maintain safe fallback behavior when forecasts are unavailable.

## 8. Recovery Validation

Confirm inventory accuracy, healthy telemetry, eligible-capacity totals, marketplace consistency, scheduler behavior, and queue recovery.

## 9. Closure

Record capacity lost or restored, affected workloads, provider follow-ups, and any inventory, forecasting, or placement improvements required.
