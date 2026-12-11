
# Checkpoint and Migration Runbook

## 1. Purpose

Safely checkpoint, restore, or migrate a workload between eligible GPU resources.

## 2. Preconditions

- The workload's recovery policy permits checkpointing or migration.
- The runtime supports the requested checkpoint method.
- Destination capacity meets resource, hardware, topology, and security constraints.
- Checkpoint storage is reachable and access-controlled.
- The destination runtime is compatible with the checkpoint format and workload version.

## 3. Procedure

1. Identify the workload, current attempt, source node/GPU, destination, and tenant.
2. Determine whether the operation is planned, failure-driven, or preemption-driven.
3. Checkpoint only through the supported runtime integration.
4. Write checkpoint data to the approved storage location.
5. Verify checkpoint metadata, integrity, ownership, compatibility, and completion status.
6. Persist the checkpoint reference and operation state.
7. Reserve or validate destination capacity.
8. Fence the previous execution before activating a restored attempt.
9. Restore from the selected checkpoint or apply the workload's approved restart policy.
10. Validate runtime health, application progress, and expected output.
11. Resume usage metering according to the billing policy.
12. Release source resources only after safe termination and state reconciliation.

## 4. Failure Handling

- **Checkpoint creation fails:** keep or terminate the source according to safety policy; do not claim a usable checkpoint exists.
- **Checkpoint is corrupt:** reject it and try an earlier verified checkpoint if policy allows.
- **Destination unavailable:** retain the checkpoint and retry placement within the configured retry budget.
- **Restore fails:** capture logs and compatibility details, then follow the retry or terminal-failure policy.
- **Source and destination may both be active:** fence or isolate attempts before proceeding.
- **Storage access is unauthorized:** stop the operation and escalate as a security incident.

## 5. Data and Billing Integrity

Treat checkpoint metadata as authoritative only after durable validation. Make checkpoint creation and restore operations idempotent where possible. Record actual resource usage and distinguish checkpoint transfer or recovery costs according to the billing rules.

## 6. Completion Checklist

- [ ] Checkpoint integrity and ownership were verified.
- [ ] Destination capacity was eligible.
- [ ] Previous execution was safely fenced.
- [ ] Restored workload passed health checks.
- [ ] Metering and workload state are consistent.
- [ ] Source capacity was released safely.
- [ ] The operation outcome and audit trail were recorded.
