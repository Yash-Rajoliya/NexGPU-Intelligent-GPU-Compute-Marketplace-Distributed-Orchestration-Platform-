# Scheduler State Model

## 1. Purpose

Describe durable records required to explain scheduling attempts, placement
decisions, and resource reservations.

## 2. Scheduling Attempt

Suggested fields:
- `id`
- `workload_id`
- `workload_attempt_id`
- `attempt_number`
- `scheduler_version`
- `policy_version`
- `started_at`
- `finished_at`
- `outcome`
- `failure_code`
- `correlation_id`

A scheduling attempt is an auditable attempt to place a workload, not proof
that a placement is running.

## 3. Placement Decision

Suggested fields:
- `id`
- `scheduling_attempt_id`
- `provider_id`
- `cluster_id`
- `node_id` where applicable
- `selected_gpu_ids`
- `score`
- `decision_reason`
- `capacity_snapshot_id`
- `decision_at`

Record enough information to explain why a candidate was selected or rejected.
Do not persist secrets or unrestricted provider-internal details in the reason.

## 4. Resource Reservation

Suggested fields:
- `id`
- `workload_id`
- `workload_attempt_id`
- `placement_id`
- `resource_type`
- `resource_id`
- `quantity`
- `reservation_state`
- `expires_at`
- `committed_at`
- `released_at`
- `version`

Possible states:
`PENDING`, `HELD`, `COMMITTED`, `RELEASING`, `RELEASED`, `EXPIRED`, `FAILED`

## 5. Reservation Invariants

- A reservation has a unique operation or idempotency identity.
- Capacity cannot be committed twice for the same exclusive resource.
- Expired holds cannot be used for dispatch.
- Release operations are idempotent.
- Reservation expiry and renewal are explicit.
- A workload must not start before placement and reservation are confirmed.
- Recovery reconciles scheduler state with runtime and capacity observations.

## 6. Concurrency and Fencing

Use database constraints, compare-and-set updates, row locks, leases, or another
documented concurrency mechanism. Lease-based ownership should include a
fencing token or monotonic generation so a stale scheduler cannot commit after
losing ownership.

## 7. Recovery

On restart:
1. Find pending or held reservations.
2. Check expiry and ownership.
3. Query the runtime for actual execution state.
4. Reconcile committed reservations against capacity.
5. Release orphaned holds safely.
6. Retry scheduling only after idempotency and workload-generation checks.

## 8. Persistence Boundary

Do not use process-local maps as the only durable representation of placements
or reservations in a production deployment. In-memory caches may accelerate
reads but must be reconstructable.