# Fair-Share Scheduling

## 1. Purpose

Allocate GPU capacity among tenants and workload classes in a way that limits monopolization while respecting resource feasibility, reservations, priority, and service commitments.

## 2. Fairness dimensions

Fairness can be measured by GPU time, normalized resource consumption, monetary usage, reserved capacity, or weighted share. The platform must state which measure applies to each scheduling policy.

GPU count alone can be misleading when devices differ significantly in performance and cost.

## 3. Tenant policy

Each tenant may have:

- Weight or target share
- Hard quota and burst allowance
- Maximum concurrent workloads
- Priority class
- Reservation entitlements
- Budget or spending limit
- Workload-class restrictions

Enforce hard quotas independently from soft fair-share ranking.

## 4. Scheduling approach

A practical design combines:
1. Hard eligibility and security checks.
2. Quota and reservation validation.
3. A fair-share score based on recent normalized consumption.
4. Priority and queue-age adjustments.
5. Feasible placement optimization.
6. Atomic resource reservation.

Fair-share ranking must only compare candidates that can actually run on available hardware.

## 5. Weighted share

For a simplified resource class, the expected share for tenant \(i\) may be expressed as:

\[
\text{target share}_i = \frac{w_i}{\sum_j w_j}
\]

where \(w_i\) is the tenant's configured weight among eligible tenants. Real multi-resource scheduling requires normalization and separate treatment of heterogeneous GPU models and reservations.

## 6. Usage accounting

Track consumed resources over time, including GPU model or normalized compute class, allocation duration, and relevant reserved capacity. Define how idle reservations, failed starts, checkpoint periods, and preempted jobs contribute to fairness accounting.

Billing usage and fair-share usage may differ; they should not be conflated.

## 7. Starvation prevention

Use queue aging, maximum wait thresholds, and policy-aware priority adjustments. Aging must not bypass hard security constraints or resource compatibility.

Long-running jobs and large gang requests may require separate queue policies so small jobs do not always win and large jobs do not indefinitely block the cluster.

## 8. Preemption

Preemption may restore fairness when policy permits it. Before preempting, evaluate workload interruption class, checkpoint availability, reserved commitments, and interruption costs.

## 9. Observability

Track share deviation, queue wait by tenant and priority, quota violations, starvation duration, preemption frequency, utilization, and fairness across GPU classes.

## 10. Governance

Fairness weights and priority overrides should be versioned, auditable, and reviewed for unintended effects. Operators need a documented process for emergency priority changes.