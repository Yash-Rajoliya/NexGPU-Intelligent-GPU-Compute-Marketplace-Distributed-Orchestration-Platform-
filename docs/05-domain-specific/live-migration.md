# Live Migration

## 1. Purpose

Describe how a running workload may move between compatible resources with limited interruption.

Live migration is an optional capability. It depends on the workload runtime, GPU architecture, driver and framework support, network connectivity, and application state model.

## 2. Migration modes

- **Transparent live migration:** The workload continues with minimal interruption while state and execution are transferred. This requires explicit runtime support.
- **Checkpoint-and-resume migration:** The workload is paused or stopped, state is persisted, and execution resumes elsewhere.
- **Restart migration:** The workload restarts from its beginning or a known recovery point.
- **Traffic or replica relocation:** Stateless inference traffic is moved to another replica without migrating the same process.

These modes provide different continuity and data-loss guarantees.

## 3. Compatibility checks

Before migration, verify:
- GPU model and required device capabilities
- Driver, runtime, and framework compatibility
- Checkpoint or migration support
- Destination CPU, memory, GPU, and topology
- Network and storage access
- Secrets and identity availability
- Data locality and residency policy
- Destination trust level
- Budget and reservation constraints

## 4. Checkpoint-and-resume workflow

1. Create a durable migration operation.
2. Select and reserve a compatible destination.
3. Quiesce the source workload.
4. Create and verify a checkpoint.
5. Prepare destination storage and runtime.
6. Restore the workload at the destination.
7. Verify application health and progress.
8. Commit the new allocation as authoritative.
9. Release the source allocation.
10. Record the migration result and billing boundaries.

If destination startup fails, preserve the source or a recoverable checkpoint when possible. Do not release the only valid state before confirming recovery.

## 5. Ownership and fencing

Use a durable allocation generation or fencing token so only the current allocation can perform authoritative writes. This prevents source and destination instances from simultaneously processing the same logical work after a partial migration.

## 6. Data transfer

Estimate transfer time and cost. Use encrypted transfer, integrity verification, scoped object access, and resumable transfers where supported. Avoid placing sensitive checkpoint references in public events.

## 7. Failure modes

Handle source failure, destination failure, checkpoint corruption, network partition, duplicate migration commands, stale callbacks, and partial release. Reconciliation must determine which allocation is authoritative before retrying.

## 8. Billing

Record source and destination usage intervals, migration overhead, and any contractual treatment of downtime or duplicate overlap. Billing must not double-charge concurrent resources unless the accepted terms explicitly permit it.

## 9. Observability

Measure migration success rate, total interruption, checkpoint and restore duration, bytes transferred, rollback rate, and duplicate-execution incidents.

## 10. Limitations

Do not describe checkpoint-and-resume as transparent live migration. Document exactly which workload classes, GPU models, and runtime versions support each migration mode.