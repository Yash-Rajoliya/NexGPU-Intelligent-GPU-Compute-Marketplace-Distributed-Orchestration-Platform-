
# Checkpoint and Migration Architecture

## 1. Purpose

Define the architecture for saving workload execution state, recovering compatible workloads, and coordinating movement between GPU resources.

Checkpointing and migration are capability-dependent. Not every model, framework, runtime, GPU, or distributed workload supports transparent checkpoint and restore.

## 2. Concepts

- **Checkpoint:** a persisted representation of recoverable execution state.
- **Checkpoint metadata:** information required to identify, validate, secure, and restore a checkpoint.
- **Recovery:** creating a new execution from a compatible checkpoint.
- **Migration:** a coordinated workflow that transfers execution to a destination while handling source state and allocation changes.
- **Preemption:** intentional interruption of a workload according to an explicit policy.
- **Recovery point:** the most recent usable checkpoint or other defined restart point.

A stored file is not automatically a valid or complete checkpoint.

## 3. Component Responsibilities

### Workload service

Owns workload lifecycle state and communicates whether the workload is eligible for checkpointing, interruption, or recovery.

### Scheduler service

Selects eligible destination resources and coordinates reservation and allocation state.

### Checkpoint service

Owns checkpoint metadata, compatibility validation, workflow state, and recovery coordination.

### Object storage

Stores checkpoint payloads and associated artifacts under controlled access policies.

### Runtime integration

Invokes supported checkpoint, restore, stop, or restart operations and reports outcomes.

### Billing service

Applies the platform's usage and interruption policies to recorded usage evidence.

## 4. Checkpoint Lifecycle

1. Validate workload identity, ownership, and checkpoint eligibility.
2. Request the runtime to produce a checkpoint.
3. Receive the runtime's result and verify completion.
4. Persist the checkpoint artifact.
5. Verify required integrity metadata, such as size and checksum.
6. Persist checkpoint metadata and compatibility information.
7. Mark the checkpoint usable only after the required durability conditions are satisfied.
8. Apply retention policy and audit the operation.

A successful request to create a checkpoint is not proof that the artifact was durably stored.

## 5. Checkpoint Metadata

Metadata should include:
- Checkpoint and workload identifiers.
- Tenant ownership.
- Source allocation and runtime references.
- Framework and runtime versions where relevant.
- GPU model or compatibility requirements.
- Artifact object reference.
- Integrity checksum and size.
- Creation time and completion status.
- Encryption and access-policy references.
- Schema version and recovery compatibility status.

Avoid storing credentials or unnecessary sensitive workload data in metadata.

## 6. Migration Workflow

1. Evaluate interruption policy and workload compatibility.
2. Identify and reserve a suitable destination.
3. Ensure required network, storage, runtime, and device capabilities.
4. Create or validate a durable checkpoint.
5. Restore the workload at the destination.
6. Verify destination readiness and execution state.
7. Commit the allocation transition according to the migration protocol.
8. Release source resources only when the source can no longer execute or hold conflicting ownership.
9. Reconcile workload, scheduler, and billing records.

The design must explicitly handle whether source and destination may run concurrently. Where duplicate execution is unsafe, fencing or equivalent ownership controls are required.

## 7. Failure Handling

- **Checkpoint creation failure:** retain the source workload if safe and allowed; otherwise follow the declared interruption policy.
- **Artifact upload failure:** do not mark the checkpoint usable.
- **Destination unavailable:** retry within limits or return to a safe suspended state.
- **Restore failure:** preserve the checkpoint for diagnosis and avoid prematurely releasing required source state.
- **Source disconnection:** reconcile execution and allocation ownership before reassignment.
- **Duplicate completion event:** use idempotent state transitions and validate the current operation identity.

## 8. Storage and Security

Use encrypted object storage with tenant-scoped authorization, integrity verification, retention, and controlled deletion. Prevent workload containers from accessing unrelated checkpoints or provider credentials.

## 9. Performance Considerations

Measure checkpoint creation time, upload throughput, restore time, artifact size, transfer cost, interruption duration, and recovery success rate. A migration objective must account for both data transfer and runtime initialization.

## 10. Validation

Test corrupted artifacts, partial uploads, storage outages, incompatible runtimes, destination reservation races, duplicate recovery requests, source failure, and interrupted migration workflows.
