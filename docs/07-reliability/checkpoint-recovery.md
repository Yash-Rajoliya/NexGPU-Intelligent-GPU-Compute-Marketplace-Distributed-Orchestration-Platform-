# Checkpoint Recovery

## 1. Purpose

Define how DGCM identifies, validates, and restores checkpoints after workload interruption.

## 2. Recovery prerequisites

A checkpoint is eligible for recovery only when:

- It belongs to the expected tenant and workload.
- Its metadata and artifact are present.
- Integrity checks pass.
- Encryption and authorization requirements are satisfied.
- The target runtime and hardware are compatible.
- Its lifecycle state indicates that it is complete and available.

## 3. Recovery sequence

1. Identify the interrupted workload and current placement generation.
2. Load the latest eligible checkpoint metadata.
3. Verify tenant ownership, access permissions, integrity, and compatibility.
4. Select eligible replacement capacity.
5. Reserve the required resources.
6. Restore the artifact into an isolated runtime.
7. Validate model, framework, and application state.
8. Resume execution with a new placement generation.
9. Confirm progress and emit lifecycle events.
10. Reconcile usage and checkpoint metadata.

## 4. Fallback behavior

If the newest checkpoint is corrupt or incompatible, evaluate an earlier valid checkpoint according to retention and workload policy. If no valid checkpoint exists, restart from the beginning only when permitted; otherwise fail explicitly.

Never silently restore another tenant's artifact or bypass integrity checks to accelerate recovery.

## 5. Duplicate execution protection

The original workload may still be active during a network partition. Establish execution ownership and use generation identifiers or equivalent fencing so stale workers cannot publish completion or mutate current workload state.

## 6. Data and billing correctness

Track checkpoint creation time, workload progress where available, restore attempts, and execution generations. Reconcile billable usage using the approved metering source and policy; do not assume checkpoint time equals execution time.

## 7. Validation criteria

Test corrupt artifacts, missing keys, storage outages, incompatible runtime versions, duplicate recovery attempts, and interrupted restore operations. Confirm that only validated checkpoints are restored and that stale executions cannot overwrite current state.