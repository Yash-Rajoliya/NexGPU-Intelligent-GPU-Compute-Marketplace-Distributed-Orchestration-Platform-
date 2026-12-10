# Failure Matrix

## 1. Purpose

Provide a common reference for expected behavior when DGCM components fail.

The matrix is a design baseline. Service owners must confirm actual behavior against implementation, configuration, and failure-test results.

## 2. Component failure matrix

| Component | Detection signal | Immediate safe behavior | Recovery action |
|---|---|---|---|
| API gateway | Error rate, latency, health checks | Route away from unhealthy instances | Restore instances and validate routing |
| Identity service | Authentication failures, dependency health | Reject requests that cannot be authenticated | Restore identity dependencies and verify token handling |
| Workload service | API failures, queue or database errors | Preserve durable acceptance semantics | Reconcile submissions and lifecycle state |
| Marketplace service | Failed bid operations, delayed auctions | Preserve transaction state; pause affected auctions if necessary | Replay idempotently and reconcile outcomes |
| Capacity service | Stale inventory, telemetry gaps | Mark uncertain capacity unavailable | Reconcile provider and cluster state |
| Scheduler | Failed placements, lease loss, queue growth | Stop unsafe placements | Recover durable state and reconcile reservations |
| Provider agent | Stale heartbeat, invalid telemetry | Stop new placement against uncertain capacity | Reauthenticate and reconcile inventory |
| GPU device | Driver error, device disappearance | Quarantine device | Diagnose, reset, and validate health |
| PostgreSQL | Connection errors, failover alerts | Fail safely for operations requiring authoritative state | Fail over or restore and reconcile |
| Kafka | Broker alerts, consumer lag | Pause affected processing or use approved durable buffering | Resume consumers and reconcile events |
| Redis | Connection errors, latency, eviction | Bypass only safe caches; protect coordination semantics | Restore cache and validate coordination |
| Object storage | Failed reads/writes, integrity errors | Reject incomplete or unauthorized artifact operations | Restore access and verify artifacts |
| Checkpoint service | Upload/restore failures | Retain prior valid checkpoints | Reconcile metadata and objects |
| Billing service | Metering lag, reconciliation discrepancies | Preserve usage evidence; hold uncertain settlement | Replay and reconcile financial records |
| Prediction service | Model or inference errors | Use an approved fallback or mark predictions unavailable | Restore model service and validate outputs |
| Regional infrastructure | Multiple independent health signals | Fence unsafe writes and restrict affected placement | Execute approved regional recovery |

## 3. Severity dimensions

Assess each failure using:

- Number of affected tenants and workloads.
- Confidentiality or integrity risk.
- Availability impact.
- Financial and marketplace impact.
- Duration and recoverability.
- Potential for cascading failure.
- Confidence in the observed failure.

## 4. Required owner information

For every row, maintain the accountable team, alert, runbook, escalation route, fallback policy, dependencies, and last successful recovery test.

## 5. State correctness checks

After a failure, validate at least:

- No conflicting exclusive GPU allocations.
- No unauthorized cross-tenant access.
- No lost accepted workload submissions.
- No duplicated billing or settlement effects.
- No incomplete checkpoint marked available.
- No stale provider or node capacity marked healthy without verification.

## 6. Review

Review the matrix after architecture changes, incidents, new provider integrations, and changes to recovery procedures. A documented fallback must not be assumed implemented until verified.