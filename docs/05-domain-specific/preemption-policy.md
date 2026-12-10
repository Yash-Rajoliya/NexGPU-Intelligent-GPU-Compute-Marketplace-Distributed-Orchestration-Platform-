# Preemption Policy

## 1. Purpose

Define when and how a running workload may be interrupted to reclaim capacity, protect infrastructure, honor commitments, or enforce scheduling policy.

Preemption is a controlled workload lifecycle operation, not simply deletion of a running process.

## 2. Eligible reasons

- Spot capacity reclamation
- Higher-priority workload admission
- Reservation fulfillment
- Quota or fair-share enforcement
- Hardware or node failure
- Security quarantine
- Operator maintenance
- Workload deadline or policy violation

The reason determines urgency, permitted actions, notifications, and financial consequences.

## 3. Workload classes

Each workload declares an interruption class:
- **Non-preemptible:** Do not preempt for ordinary capacity optimization; emergency safety actions may still require termination.
- **Checkpointable:** Attempt a bounded checkpoint before stopping when safe.
- **Restartable:** Stop and retry within configured limits.
- **Best-effort:** May be interrupted under explicitly accepted terms.

Classification does not override security response or physical infrastructure failure.

## 4. Preemption decision

Evaluate:
1. Whether the target workload is legally and contractually eligible.
2. Whether a higher-priority requirement exists.
3. Whether alternatives avoid interruption.
4. Checkpoint availability and estimated checkpoint duration.
5. Deadline, restart cost, and lost work.
6. Required notification and grace period.
7. Whether the target resource must be quarantined immediately.

## 5. Execution sequence

1. Persist the preemption intent and reason.
2. Notify the workload controller and tenant when time permits.
3. Stop new work or enter a quiescing state.
4. Checkpoint if supported and safe.
5. Terminate or release runtime resources.
6. Reconcile actual resource usage.
7. Update scheduler, capacity, and workload state.
8. Apply billing policy and emit audit events.
9. Reschedule or close the workload as appropriate.

For urgent safety events, the grace period may be skipped under policy.

## 6. State machine

A typical flow is:

`RUNNING → PREEMPTION_REQUESTED → QUIESCING → CHECKPOINTING → STOPPING → PREEMPTED`

The system may skip checkpointing when unsupported or unsafe. Failure paths include `CHECKPOINT_FAILED`, `TERMINATION_FAILED`, and `RECOVERY_REQUIRED`.

## 7. Idempotency and concurrency

Use a unique preemption operation ID and conditional state transitions. Duplicate commands must not initiate multiple checkpoint uploads, double-charge the workload, or release resources owned by a newer allocation.

## 8. Recovery

The scheduler may resume from a verified checkpoint, restart from the beginning, or leave the workload pending if no compatible capacity exists. Retry budgets and deadlines must be respected.

## 9. Billing and fairness

Define treatment of partial billing intervals, checkpoint overhead, failed startup, and unused reservation capacity. Record preemption separately from workload failure to support correct reporting and dispute resolution.

## 10. Metrics

Track preemption rate and reasons, warning time, checkpoint success, lost compute time, recovery success, rescheduling delay, and tenant impact.

## 11. Audit

Record policy version, initiating actor or event, target allocation, decision inputs, notification attempts, checkpoint outcome, termination result, and final disposition.