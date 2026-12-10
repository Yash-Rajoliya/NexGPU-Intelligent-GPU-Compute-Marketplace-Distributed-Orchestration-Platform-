# Lease Management

## 1. Purpose

Define leases for time-bounded ownership, worker claims, reservation holds,
and control-plane coordination.

## 2. Lease Types

Distinguish:
- Coordination leases for leader or shard ownership.
- Work leases for claiming a durable task.
- Resource reservation holds for temporary capacity allocation.
- Runtime leases or heartbeats used to infer execution liveness.

These leases have different safety requirements and must not share ambiguous
semantics.

## 3. Lease Record

A durable lease may contain:
- `lease_id`
- `resource_key`
- `owner_id`
- `generation`
- `acquired_at`
- `expires_at`
- `last_renewed_at`
- `lease_state`

Use a unique constraint or equivalent atomic acquisition mechanism for the
protected resource.

## 4. Acquisition

Acquisition must be atomic from the perspective of competing owners.
A client must not read an expired lease and then assume it owns the resource
without a successful conditional acquisition.

## 5. Renewal

Renew before expiry with a bounded retry policy. Stop protected operations
when renewal can no longer be confirmed. Use fencing to prevent a stale
owner from writing after a successor acquires the lease.

## 6. Expiry

Expiry permits a new acquisition only under the coordination mechanism's
defined semantics. It does not automatically prove that the old worker or
runtime has stopped.

For GPU reservations, reconcile actual runtime allocation before releasing
resources solely because a heartbeat or lease expired.

## 7. Clock and Network Assumptions

Document the store's expiry semantics and tolerated clock skew. Avoid
independent wall-clock comparisons across machines when a centralized
coordination mechanism can enforce ownership more safely.

## 8. Cleanup

Expired lease records may be cleaned asynchronously, but cleanup must not
delete the only evidence needed to fence stale owners or audit a recovery.

## 9. Observability

Track lease age, renewal latency, expiry count, acquisition conflicts,
abandoned work, and fencing rejections.

## 10. Validation

Test pauses longer than the lease duration, network loss during renewal,
concurrent acquisition, owner restart, and delayed commands from an expired
owner.