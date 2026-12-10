# Regional Failover

## 1. Purpose

Define how the marketplace responds when a region or its critical dependencies
become unavailable.

## 2. Regional Ownership

Each regional deployment must identify:
- Authoritative databases and their replication model.
- Kafka cluster and event-retention boundaries.
- Regional GPU capacity and runtime endpoints.
- Checkpoint artifact location and replication policy.
- Scheduler ownership and reservation state.
- Billing ingestion and reconciliation responsibility.
- Identity and control-plane dependencies.

Do not assume every domain is active-active merely because multiple regions
exist.

## 3. Failure Classes

- Partial service outage.
- Database primary failure.
- Kafka broker or cluster outage.
- Region-wide network isolation.
- Provider or cluster failure within one region.
- Complete regional loss.
- Control-plane failure while workloads continue running.

Each class requires a distinct detection and recovery procedure.

## 4. Failover Modes

Possible modes include:
- Active-passive service recovery.
- Regional traffic failover.
- Active-active read paths with a single authoritative write owner.
- Explicitly sharded regional ownership.

The selected mode must define write authority, replication lag tolerance,
and conflict resolution.

## 5. Fencing

Before promoting a replacement writer or scheduler owner, ensure the previous
owner cannot continue committing conflicting operations. Use database
promotion controls, leases, fencing generations, or equivalent safeguards.

## 6. Workload Recovery

For each affected workload:
1. Determine whether the original runtime is still active.
2. Reconcile its reservation and attempt state.
3. Verify checkpoint availability and compatibility.
4. Confirm target-region capacity and policy.
5. Resume or retry using a new execution generation.
6. Avoid duplicate execution or duplicate billing.
7. Record the recovery decision and result.

## 7. Data Consistency

Document which records may be lost within the RPO, how events are replayed,
and how billing and reservations are reconciled. Do not blindly replay
cross-region events without deduplication and generation checks.

## 8. Failback

Returning to the primary region is a separate controlled workflow:
- Verify primary health.
- Reconcile data and event offsets.
- Establish write ownership.
- Drain or redirect active traffic.
- Validate reservations and running workloads.
- Restore normal routing gradually.

## 9. Observability

Track region health, replication lag, failover duration, failed operations,
recovery progress, duplicate execution prevention, and reconciliation drift.

## 10. Testing

Conduct controlled regional-failure exercises and verify actual RPO/RTO,
fencing behavior, checkpoint recovery, tenant isolation, and financial
consistency.