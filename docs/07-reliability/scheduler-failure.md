# Scheduler Failure

## 1. Purpose

Define recovery behavior when the scheduling service becomes unavailable, overloaded, or inconsistent.

## 2. Critical invariants

- One exclusive GPU allocation cannot be committed to conflicting workloads.
- Every placement has a durable identity and state.
- Retries must not create duplicate executions.
- A stale scheduler instance must not overwrite newer decisions.
- Capacity marked unavailable or quarantined must not be scheduled.
- Workload ownership, trust, quota, and locality constraints remain enforced.

## 3. Failure modes

Failures may include scheduler process crash, database outage, stale capacity data, worker saturation, leader loss, duplicate commands, and partial completion of a reservation workflow.

## 4. Immediate response

Keep workload submission available only to the extent that requests can be durably accepted and safely queued. Pause or reject new placement decisions if authoritative reservation state is unavailable.

Use health checks and bounded queues to prevent an overloaded scheduler from exhausting other services.

## 5. Recovery and leader safety

On restart or failover:

1. Establish the active scheduler instance or lease.
2. Load durable workload and reservation state.
3. Reconcile pending and ambiguous placement operations.
4. Verify lease and fencing semantics where used.
5. Recover queued requests idempotently.
6. Resume scheduling gradually.

A leader election mechanism alone does not prevent stale workers from writing unless the storage and operation protocol enforce the necessary fencing or concurrency controls.

## 6. Placement recovery

If a scheduler crashes after reservation but before workload launch, reconcile the reservation with actual cluster state. If launch succeeded but the acknowledgement was lost, detect the existing execution before retrying.

Use explicit states such as pending, reserving, reserved, launching, running, releasing, and failed, with documented transition rules.

## 7. Validation criteria

Test scheduler process termination at each placement stage, concurrent scheduling attempts, leader loss, and duplicate events. Confirm exclusive allocation, durable state, and safe resumption after restart.