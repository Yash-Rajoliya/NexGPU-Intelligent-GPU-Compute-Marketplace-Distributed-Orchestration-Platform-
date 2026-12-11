
# Capacity Fragmentation

## 1. Purpose

Describe how DGCM identifies and reduces GPU capacity that is technically available but unusable for current workload requests.

## 2. Definition

Capacity fragmentation occurs when free resources exist but cannot satisfy a request because of resource shape or placement constraints.

Examples include:

- Free GPUs are split across nodes while a workload requires multiple GPUs on one node.
- Available GPUs have insufficient memory for a workload.
- GPU models do not match workload compatibility requirements.
- Topology or locality constraints exclude otherwise free resources.
- Reservations leave isolated capacity gaps.
- Per-tenant quotas or regional policies prevent placement.

## 3. Measurement

Track:

- Total and eligible free GPU count.
- Free GPU memory by device class.
- Unschedulable workload count and queue age.
- Rejections grouped by reason.
- Largest feasible allocation for each relevant GPU class.
- Capacity stranded by node, topology, region, and reservation.
- Workload placement success rate.

Do not classify all unallocated GPUs as fragmented; some capacity may be intentionally reserved or awaiting demand.

## 4. Diagnosis

1. Identify the workload requests that cannot be placed.
2. Inspect scheduler candidate and rejection data.
3. Compare free capacity with the workload's actual resource shape.
4. Check topology, compatibility, quota, and reservation constraints.
5. Verify that inventory and health information is fresh.
6. Distinguish unavoidable fragmentation from stale or incorrect state.

## 5. Mitigation Options

- Improve placement ordering to preserve scarce contiguous capacity.
- Group compatible workloads where appropriate.
- Adjust reservation granularity through approved policy.
- Release expired or unused reservations.
- Use eligible alternate GPU types or regions when workload policy allows.
- Introduce workload deferral or admission controls for unsuitable requests.
- Expand the specific capacity class that is repeatedly constrained.

Do not weaken isolation or placement requirements merely to reduce fragmentation.

## 6. Evaluation

Replay representative workload traces against the baseline and proposed scheduler. Compare placement success, queue latency, GPU utilization, fairness, and completion outcomes.

## 7. Operational Alerts

Alert on sustained growth in unschedulable workloads, unexpected fragmentation changes, stale inventory, or repeated rejection patterns. Set thresholds based on observed demand and service objectives.

## 8. Completion Criteria

An optimization is accepted when it improves useful placement or queue outcomes without creating correctness, fairness, reliability, or cost regressions.
