
# GPU Failure Runbook

## 1. Purpose

Respond to a GPU health failure while protecting workloads, data integrity, and capacity accounting.

## 2. Detection Signals

Possible signals include GPU telemetry gaps, hardware error reports, repeated device resets, uncorrectable memory errors, thermal or power anomalies, driver failures, and workload errors correlated with a device. Use platform-defined thresholds rather than assuming one threshold applies to every GPU model.

## 3. Immediate Actions

1. Confirm the alert, affected GPU identifier, node, cluster, provider, and region.
2. Determine whether the signal is confirmed, intermittent, or caused by missing telemetry.
3. Mark the GPU suspect or unhealthy according to the capacity policy.
4. Prevent new placements on the affected GPU.
5. Identify active workloads and associated checkpoint/retry policies.
6. Notify the provider and incident owner if impact crosses the applicable threshold.

## 4. Workload Protection

- Determine whether affected workloads are still executing.
- Fence or stop unsafe execution before starting replacement attempts.
- Use a validated checkpoint when available and permitted.
- Otherwise apply the workload's restart/retry policy.
- Ensure duplicate execution cannot cause duplicate side effects or billing.
- Preserve workload, checkpoint, telemetry, and billing evidence.

## 5. Diagnosis and Remediation

Inspect device health, host/kernel logs, driver/runtime versions, temperatures, power, and relevant workload errors. Coordinate physical repair or replacement with the provider. Avoid repeated resets when they could worsen hardware damage or corrupt workload state.

## 6. Return to Service

1. Complete repair or the approved recovery action.
2. Verify device visibility and expected hardware identity.
3. Run approved health diagnostics.
4. Confirm telemetry has resumed and remains stable for the policy-defined observation period.
5. Verify node/runtime compatibility.
6. Re-enable the GPU only through the authorized health-state transition.
7. Confirm capacity and marketplace inventory have converged.

## 7. Escalate When

- Multiple GPUs or nodes are affected.
- Workload data integrity is uncertain.
- The same GPU repeatedly fails after repair.
- A provider's inventory or telemetry appears manipulated.
- There is a possible security compromise or tenant impact.

## 8. Closure

Record the failure mode, affected workloads, recovery method, time unavailable, capacity impact, repair outcome, and follow-up actions.
