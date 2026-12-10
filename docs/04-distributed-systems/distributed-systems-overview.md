# Distributed Systems Overview

## 1. Purpose

Describe the distributed execution model and resilience requirements for
the Dynamic GPU Cluster & AI Compute Marketplace.

The platform coordinates independent services, provider agents, GPU clusters,
event streams, and storage systems. No single process can assume that every
other component is available, current, or able to complete an operation.

## 2. Distributed Components

| Component | Responsibility |
|---|---|
| API gateway | Request authentication, routing, rate limiting |
| Identity service | Tenant identity, users, provider memberships |
| Workload service | Workload admission and lifecycle |
| Marketplace service | Listings, bids, offers, and price decisions |
| Capacity service | Cluster, node, GPU, health, and capacity observations |
| Scheduler service | Candidate selection, placement, reservation coordination |
| Checkpoint service | Checkpoint metadata and artifact lifecycle |
| Billing service | Usage, ledger, invoices, reconciliation |
| Prediction service | Demand, capacity, and price forecasts |
| Provider agent | Reports infrastructure state and executes authorized commands |
| Kubernetes/Ray integrations | Runtime placement and execution integration |
| PostgreSQL | Authoritative transactional records within domain boundaries |
| Kafka | Durable asynchronous event transport within configured retention |
| Redis | Cache and explicitly designed ephemeral coordination |
| Object storage | Checkpoint and other large artifacts |

## 3. Failure Assumptions

Every network call can:
- Fail before reaching the receiver.
- Reach the receiver while its response is lost.
- Complete after the caller times out.
- Be processed more than once.
- Observe stale data.
- Be delayed or reordered relative to another operation.
- Fail because a dependency is overloaded rather than unavailable.

A timeout therefore does not prove that the remote operation failed.

## 4. Consistency Boundaries

Strong local consistency is required for critical invariants such as:
- A reservation cannot exceed the capacity protected by its allocation mechanism.
- A ledger posting cannot be applied twice for one logical transaction.
- A workload submission idempotency key cannot create duplicate workloads.
- A checkpoint cannot be advertised as restorable before its artifacts are verified.

Cross-service workflows generally use eventual consistency, durable events,
explicit state machines, idempotent handlers, and reconciliation.

## 5. Failure Containment

Use:
- Bounded timeouts.
- Retry budgets and exponential backoff with jitter.
- Circuit breakers for unhealthy remote dependencies.
- Bulkheads to isolate resource pools.
- Backpressure and load shedding.
- Durable queues for asynchronous work.
- Leases and fencing for time-bounded ownership.
- Dead-letter handling and controlled replay.
- Reconciliation for operations that span multiple services.

## 6. Command and Event Separation

A command requests an operation. An event reports a fact that has occurred.

Commands require validation, authorization, idempotency, and an explicit
result. Events require schema compatibility, event identity, consumer
idempotency, and ordering rules appropriate to the aggregate.

Do not interpret a message being published as proof that the requested
business operation has completed.

## 7. Operational Requirements

Measure request latency, timeout rate, retry volume, consumer lag, queue
depth, circuit-breaker state, reservation conflicts, reconciliation drift,
and recovery duration.

Every distributed workflow should have a correlation ID and sufficient
durable state to determine what happened after a process restart.

## 8. Design Rule

When an operation crosses service boundaries, document:
1. Its authoritative owner.
2. Its consistency requirement.
3. Its idempotency key or duplicate-detection strategy.
4. Its timeout and retry policy.
5. Its failure and compensation behavior.
6. Its recovery and reconciliation procedure.