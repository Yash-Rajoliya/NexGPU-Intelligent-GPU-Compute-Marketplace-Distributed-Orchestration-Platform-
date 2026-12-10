# Zero-Loss Recovery

## 1. Purpose

Define recovery controls intended to minimize or prevent loss of acknowledged workload progress after failures.

**Zero-loss recovery is not a universal platform guarantee.** It is achievable only for state covered by appropriate durability, consistency, checkpointing, and application-level guarantees.

## 2. Define the protected state

Identify what must be preserved:
- Workload configuration and lifecycle state
- Scheduler allocation and ownership records
- Acknowledged input or event offsets
- Application progress and training state
- Checkpoints and their manifests
- Usage and billing ledger entries
- Control-plane events required for reconciliation

Different data classes require different recovery objectives.

## 3. Durability principles

- Persist critical state before acknowledging successful operations.
- Use transactional updates for related records where supported.
- Use a transactional outbox or equivalent reliable publication mechanism for state changes and events.
- Make consumers idempotent and deduplicate by stable event or operation IDs.
- Store checkpoints durably and verify their integrity.
- Keep backups and test restore procedures.
- Use fencing or allocation generations to prevent stale owners from writing.

## 4. Recovery point and recovery time

Define recovery point objective (RPO) and recovery time objective (RTO) per data and workload class.

A zero RPO target for acknowledged progress requires that the relevant progress is durably committed before acknowledgment and remains available through the failure scenario being claimed. Replication alone does not prove this guarantee if acknowledgments can occur before durable commit.

## 5. Workload recovery workflow

1. Detect the failure and identify affected allocations.
2. Fence stale execution owners.
3. Reconcile durable workload and scheduler state.
4. Find the latest valid checkpoint or replayable input position.
5. Validate compatibility and resource requirements.
6. Reserve replacement capacity.
7. Restore state or replay safely.
8. Verify progress and application health.
9. Commit the new authoritative allocation.
10. Reconcile usage, billing, and audit records.

## 6. Duplicate execution and side effects

Exactly-once execution is generally not guaranteed merely by a messaging system. For external side effects, use idempotency keys, deduplication, transactional writes, or application-level reconciliation.

If a job is retried after uncertain completion, the system must determine whether the previous attempt committed results before repeating non-idempotent actions.

## 7. Control-plane recovery

Persist operation IDs and state transitions. On restart, reconcile pending reservations, dispatches, checkpoint operations, and billing events. Do not rely solely on in-memory queues or local process state for critical recovery decisions.

## 8. Validation

Test process crash, node loss, network partition, duplicate events, delayed events, storage failure, checkpoint corruption, and database failover. Measure actual data loss and recovery time against declared objectives.

## 9. Audit and limitations

Record recovery source, checkpoint or offset, replayed operations, detected duplicates, and final state. Publish guarantees by failure domain and workload type; never label all workloads “zero-loss” without evidence.