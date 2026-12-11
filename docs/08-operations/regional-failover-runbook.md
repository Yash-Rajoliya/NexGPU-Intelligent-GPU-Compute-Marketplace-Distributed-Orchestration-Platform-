
# Regional Failover Runbook

## 1. Purpose

Recover DGCM service in an alternate region after a regional outage or severe degradation.

## 2. Preconditions

Maintain a current regional dependency map, tested recovery procedures, known replication behavior, approved recovery objectives, and documented traffic-switching controls. The existence of a standby region does not guarantee that every workload or data store can fail over without loss.

## 3. Declare and Scope the Incident

1. Confirm regional health using independent signals where available.
2. Identify affected services, tenants, providers, workloads, databases, brokers, and storage.
3. Declare the incident according to the incident-management policy.
4. Assign an incident lead and recovery owners.
5. Record the decision to fail over and the expected risks.

## 4. Fence and Assess

- Prevent unsafe writes or duplicate control-plane actions in the failed region.
- Determine which state is synchronously replicated, asynchronously replicated, or region-local.
- Measure replication lag and identify the newest consistent recovery point.
- Assess whether the standby region has sufficient GPU capacity and service headroom.
- Confirm that identity, keys, secrets, network routes, and required dependencies are available.

Do not promote a standby database or reactivate workloads until split-brain risks are understood and the approved fencing procedure has been followed.

## 5. Failover Procedure

1. Obtain required authorization.
2. Fence the failed region or affected writers.
3. Recover state to the approved recovery point.
4. Promote eligible data services using their documented procedures.
5. Start and validate critical dependencies.
6. Enable control-plane services in dependency order.
7. Reconcile workload attempts, queues, reservations, checkpoints, and billing state.
8. Enable only capacity that has passed health and trust checks.
9. Redirect traffic using the approved routing mechanism.
10. Increase traffic gradually where supported.
11. Validate authentication, API behavior, scheduling, execution, and metering.

## 6. Post-Failover Monitoring

Watch error rates, latency, queue lag, database replication/health, available GPU capacity, failed workloads, pricing consistency, and billing reconciliation.

## 7. Failback

Do not fail back automatically when the original region recovers. Re-establish replication, reconcile divergent state, verify capacity, obtain approval, and execute a separate controlled failback plan.

## 8. Closure

Record the recovery point, estimated data-loss window, time to restore critical services, unresolved gaps, and follow-up actions for improving regional resilience.
