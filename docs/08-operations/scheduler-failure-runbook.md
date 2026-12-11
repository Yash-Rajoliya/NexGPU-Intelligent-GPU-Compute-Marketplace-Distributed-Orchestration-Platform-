
# Scheduler Failure Runbook

## 1. Purpose

Restore safe workload placement when the DGCM scheduler is unavailable, delayed, or producing invalid placement decisions.

## 2. Symptoms

- Workloads remain queued beyond their expected scheduling window.
- Placement latency or scheduling error rates rise.
- Duplicate placements or conflicting assignments are observed.
- Scheduler replicas disagree on workload or capacity state.
- Eligible capacity appears available but is not selected.
- Scheduling retries, queue depth, or Kafka consumer lag increase.

## 3. Immediate Response

1. Record the incident start time and identify affected regions and workload classes.
2. Check scheduler health, recent deployments, dependency health, and error rates.
3. Determine whether placement is unavailable, delayed, or unsafe.
4. If assignments are unsafe or duplicated, disable new placement through the approved control mechanism.
5. Preserve current placement records, scheduler logs, correlation IDs, and relevant events.
6. Identify whether the incident is isolated to the scheduler or caused by PostgreSQL, Kafka, Redis, capacity reporting, or the API gateway.

## 4. Diagnosis

Check:

- Scheduler replicas, readiness, resource pressure, and restart counts.
- Database connectivity, transaction failures, lock contention, and stale records.
- Kafka consumer lag, rebalance activity, failed consumers, and dead-letter volume.
- Capacity freshness and provider-agent heartbeats.
- Quota, fairness, topology, gang-scheduling, and placement constraints.
- Recent configuration or deployment changes.
- Lease ownership, fencing, idempotency, and concurrent scheduling behavior.

## 5. Recovery

1. Stabilize dependencies before restarting scheduler instances repeatedly.
2. Roll back a confirmed faulty release when the rollback procedure is safe.
3. Restore the required durable state and coordination dependencies.
4. Restart or scale scheduler workers only when shared-state and concurrency semantics support it.
5. Reconcile queued workloads against durable assignment records and current capacity.
6. Identify and resolve ambiguous or duplicate assignments before rescheduling.
7. Resume placement gradually and monitor queue age, placement latency, failures, and workload health.

## 6. Validation

- New workloads can be admitted and scheduled.
- Existing assignments remain consistent.
- No workload has multiple active executions unless explicitly supported.
- Capacity and quota accounting converge.
- Event processing and queue lag recover.
- Workloads launch successfully on eligible resources.

## 7. Escalation and Closure

Escalate to the data/platform owner if durable state is inconsistent, to the security owner if placement boundaries were bypassed, and to the compute owner if recovery is blocked by unavailable capacity.

Document impact, root cause, mitigation, recovery duration, and corrective actions.
