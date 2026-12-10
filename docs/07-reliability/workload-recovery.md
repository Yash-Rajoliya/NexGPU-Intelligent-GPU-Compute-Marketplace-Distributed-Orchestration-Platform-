# Workload Recovery

## 1. Purpose

Define the lifecycle and decision process for recovering tenant workloads after GPU, node, provider, cluster, or regional interruption.

## 2. Recovery classes

Classify workloads by their recovery capabilities:

- **Restartable:** can restart from the beginning.
- **Checkpointable:** can resume from a valid checkpoint.
- **Migratable:** can move using a supported migration mechanism.
- **Non-recoverable:** requires explicit failure when execution is lost.
- **Deadline-sensitive:** recovery is constrained by a deadline or latency requirement.

A workload's recovery class must be determined by its supported runtime and declared policy, not by assumption.

## 3. Recovery triggers

Triggers may include device failure, node loss, agent disconnection, provider suspension, preemption, cluster outage, regional failure, or a failed runtime health check.

A trigger must identify the affected execution generation and record its source and timestamp.

## 4. Decision sequence

1. Determine whether the original execution may still be running.
2. Mark uncertain capacity unavailable.
3. Evaluate workload retry limits and deadline.
4. Check checkpoint availability and compatibility.
5. Find replacement capacity satisfying trust, quota, locality, and hardware constraints.
6. Reserve resources safely.
7. Restart, restore, migrate, or fail according to policy.
8. Confirm progress and reconcile workload state.

## 5. Idempotency and fencing

Each recovery attempt must have a durable identifier. Lifecycle transitions must reject stale or conflicting updates. A delayed completion from an old execution must not mark a newer execution complete.

## 6. Recovery limits

Use bounded retry counts and backoff. Avoid retry storms during provider or regional outages. If eligible capacity is unavailable, queue or defer the workload according to policy instead of weakening security constraints.

## 7. User-visible state

Expose stable states such as queued, running, recovering, interrupted, completed, and failed. Provide a machine-readable reason where practical. Do not report a workload as running until execution has been sufficiently confirmed.

## 8. Usage reconciliation

Maintain enough execution and metering metadata to distinguish productive runtime, recovery overhead, interruption, and retries. Apply the documented pricing and billing rules.

## 9. Validation criteria

Exercise failures at submission, reservation, launch, execution, checkpoint, and completion stages. Confirm correct state transitions, no duplicate allocation, tenant-safe recovery, and accurate usage accounting.