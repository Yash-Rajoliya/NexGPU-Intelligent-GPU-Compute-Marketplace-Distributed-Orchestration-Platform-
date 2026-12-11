# ADR-033: Failure Recovery

- **Status:** Proposed
- **Decision owners:** SRE, Scheduler, and Runtime Owners
- **Date:** 2026-10-13

## Context

Workloads may fail because of GPU faults, node loss, provider-agent disconnection, runtime crashes, checkpoint corruption, scheduler failures, or regional outages. Recovery must preserve workload correctness, avoid duplicate execution, and account for the fact that some workloads are not checkpointable or safe to restart.

## Decision

Adopt a **state-driven, policy-based recovery model**. Recovery controllers reconcile observed execution state with authoritative workload state and use explicit transitions rather than blindly retrying failed operations.

Recovery behavior must depend on:
- Workload retry policy and remaining retry budget.
- Whether the workload is idempotent or checkpointable.
- Last verified checkpoint and runtime compatibility.
- Current capacity and provider health.
- Tenant policy, budget, priority, and data residency.
- Whether the previous execution may still be running.
- The failure classification and confidence of the diagnosis.

## Recovery workflow

1. Detect a failure or loss of expected progress.
2. Mark the affected resource or execution as suspect.
3. Reconcile scheduler, provider-agent, runtime, and heartbeat observations.
4. Establish whether the previous execution has stopped or fence it from further state changes.
5. Select a recovery action: retry, resume from checkpoint, requeue, migrate, or terminate.
6. Reserve eligible replacement capacity before dispatch.
7. Execute the recovery operation with an idempotency key.
8. Verify the new execution and update the workload state.
9. Emit auditable events and update usage accounting.

## Recovery safety

A missing heartbeat does not prove that a workload has stopped. Network partitions may leave the workload running while the control plane considers it unavailable. The platform must avoid concurrent active executions when the workload semantics prohibit them.

Retries must use bounded exponential backoff with jitter, respect deadlines, and stop when the retry budget is exhausted. Permanent errors should not be retried indefinitely.

Checkpoint restore must validate integrity, ownership, compatibility, and freshness. Workloads that cannot safely resume should follow an explicit restart or terminal-failure policy.

## Alternatives considered

1. **Unconditional restart:** Simple but can duplicate side effects and waste GPU capacity.
2. **Manual recovery only:** Appropriate for selected high-risk incidents but too slow for common recoverable failures.
3. **State-driven automated recovery with guarded manual intervention:** Chosen for routine resilience and controlled exception handling.

## Consequences

### Positive
- Recovery decisions are repeatable and auditable.
- Retry storms and duplicate execution are reduced.
- Checkpoint-aware recovery can limit lost computation.

### Negative
- Requires reliable state reconciliation and fencing.
- Some ambiguous failures require operator intervention.
- Recovery policies vary by runtime and workload type.

## Validation criteria

- Fault injection covers node loss, stale heartbeats, scheduler restarts, and checkpoint failures.
- Recovery does not exceed configured retry budgets.
- Duplicate execution is prevented where workload semantics require exclusivity.
- Recovery attempts are visible through logs, metrics, traces, and events.
- Terminal failures retain sufficient evidence for diagnosis.