
# Workload Stuck Runbook

## 1. Purpose

Diagnose workloads that remain queued, starting, running without progress, checkpointing, or terminating longer than expected.

## 2. Identify the Stuck Phase

Determine the workload ID, tenant, current attempt, state-transition timestamps, region, provider, node, GPU, and last successful progress signal.

Classify the workload as:

- Queued or awaiting admission.
- Waiting for capacity or placement.
- Assigned but not starting.
- Running with no progress.
- Checkpointing or restoring.
- Terminating but still consuming resources.
- Completed or failed but not reconciled.

## 3. Initial Checks

1. Inspect workload events and state-transition history.
2. Check scheduler queue age, quota, placement constraints, and capacity freshness.
3. Verify provider-agent and node health.
4. Inspect runtime logs, GPU telemetry, storage access, and network connectivity.
5. Check checkpoint activity and Kafka consumer lag where applicable.
6. Look for stale leases, expired reservations, or missing terminal events.

## 4. Remediation

- **Queued:** determine whether constraints are unsatisfiable, capacity is unavailable, or admission is blocked.
- **Assigned but not starting:** verify destination readiness and reconcile the assignment before retrying.
- **Running without progress:** inspect runtime/application health and determine whether a safe cancellation or checkpoint is supported.
- **Checkpointing:** verify storage and checkpoint-worker progress before retrying.
- **Terminating:** confirm the previous process is stopped before releasing resources.
- **State mismatch:** reconcile against authoritative durable records and event history.

Do not directly modify state records or repeatedly retry a workload without understanding duplicate-execution risk.

## 5. Retry and Cancellation

Apply the workload's retry budget and policy. Use idempotent operations where supported. Before restarting, fence the prior attempt and verify that it cannot continue consuming resources or producing side effects.

## 6. Recovery Validation

Confirm the workload reaches a valid state, resources are correctly allocated or released, usage is accurately metered, and alerts return to normal.

## 7. Escalation

Escalate persistent state inconsistencies to the workload/scheduler owner, hardware failures to the provider operations owner, and suspicious cross-tenant behavior to security.

## 8. Closure

Record the stuck phase, duration, root cause or remaining unknowns, recovery action, and whether a timeout, alert, or state-transition safeguard needs improvement.
