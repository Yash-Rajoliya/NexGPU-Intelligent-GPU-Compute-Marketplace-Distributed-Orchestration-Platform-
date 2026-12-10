# Checkpoint Failure

## 1. Purpose

Define how DGCM handles failed, delayed, corrupted, or unavailable workload checkpoints.

## 2. Failure modes

- Checkpoint upload interruption.
- Object-storage outage.
- Metadata commit failure.
- Partial or corrupted checkpoint object.
- Missing encryption key or revoked access.
- Expired upload/download credentials.
- Insufficient storage capacity.
- Incompatible runtime or model version during restore.

## 3. Checkpoint state

Represent checkpoint lifecycle explicitly, for example:

`REQUESTED → WRITING → VALIDATING → AVAILABLE`

Failure paths should transition to a documented failed, expired, or quarantined state. A checkpoint is not restorable merely because an upload began or an object key exists.

## 4. Integrity requirements

Before marking a checkpoint available, verify expected metadata and, where supported, size, checksum, object version, encryption status, and workload ownership. Store enough runtime and compatibility metadata to evaluate restore eligibility.

## 5. Recovery

- Retry transient uploads using bounded, idempotent operations.
- Remove incomplete temporary artifacts after a safe retention period.
- Reconcile storage objects with checkpoint metadata.
- Preserve valid prior checkpoints when a new checkpoint fails.
- Restore only checkpoints that pass authorization, integrity, and compatibility checks.
- Quarantine suspect artifacts rather than attempting unsafe restoration.

## 6. Workload policy

If checkpointing fails, follow the workload's configured interruption policy. A workload may continue when safe, pause, retry checkpoint creation, migrate only when supported, or fail with an explicit reason.

Never claim zero-loss recovery unless the checkpoint and execution semantics support that guarantee.

## 7. Validation criteria

Test interrupted uploads, metadata/object-store inconsistency, corrupt checksums, missing keys, and restore incompatibility. Verify that incomplete checkpoints are not advertised as valid and that tenant boundaries remain enforced.