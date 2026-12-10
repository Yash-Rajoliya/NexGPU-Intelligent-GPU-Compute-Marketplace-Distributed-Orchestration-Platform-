# Checkpoint-Aware Preemption

## 1. Purpose

Reduce lost work when a workload must be interrupted by coordinating checkpoint creation with the scheduler and runtime.

Checkpoint-aware preemption is possible only when the workload or framework supports a usable checkpoint mechanism.

## 2. Required capabilities

The workload should declare:
- Checkpoint support and command or API
- Expected checkpoint duration
- Storage destination and access requirements
- Maximum acceptable checkpoint age
- Resume compatibility requirements
- Maximum checkpoint retries
- Behavior when checkpointing fails

The platform must validate that checkpoint storage is available and that the workload can write to it.

## 3. Preemption feasibility

Checkpoint when the estimated completion time fits within the remaining interruption window and the checkpoint is likely to be useful. For urgent hardware faults or security events, stopping immediately may be safer.

The decision should consider checkpoint duration, data size, storage throughput, workload quiescence requirements, and restart cost.

## 4. Workflow

1. Persist a preemption request and operation ID.
2. Notify the workload controller.
3. Quiesce application work or reach a consistent framework state.
4. Write checkpoint data to durable storage.
5. Verify upload completion and integrity metadata.
6. Commit a checkpoint manifest with workload and compatibility information.
7. Mark the checkpoint usable only after validation.
8. Stop the workload and release resources.
9. Schedule resume or restart according to policy.

A partially uploaded checkpoint must not be advertised as resumable.

## 5. Checkpoint metadata

Record checkpoint ID, workload and tenant IDs, source allocation, creation time, object references, checksum, size, framework version, model or application version, resume configuration, and completion status.

Do not store credentials or unnecessary sensitive workload content in metadata.

## 6. Failure handling

If checkpointing fails:
- Retry only within a bounded deadline.
- Preserve the original error and attempt history.
- Apply the workload's declared fallback: terminate, restart from an older verified checkpoint, or continue only if capacity and policy permit.
- Never claim zero-loss recovery without a validated checkpoint and a workload-level guarantee.

## 7. Resume validation

Before resuming, verify checkpoint integrity, ownership, access authorization, framework compatibility, resource requirements, and available capacity. A checkpoint may require a compatible GPU model or software stack.

## 8. Consistency and idempotency

Use a unique checkpoint operation ID and immutable checkpoint identifiers. Repeated completion events must not create multiple billable allocations or overwrite a newer checkpoint with older data.

## 9. Metrics

Track checkpoint duration, success rate, checkpoint size, upload throughput, stale-checkpoint rate, resume success, lost work, and preemption recovery time.

## 10. Security

Encrypt checkpoint data in transit and at rest according to policy. Enforce tenant isolation, scoped access, retention and deletion rules, and audit access to checkpoint artifacts.