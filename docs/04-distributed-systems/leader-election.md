# Leader Election

## 1. Purpose

Describe how a distributed component can select one active coordinator
without assuming that only one process is running.

## 2. Appropriate Use Cases

Potential uses include:
- Coordinating scheduler control loops.
- Running one periodic reconciliation coordinator per shard.
- Managing exclusive maintenance workflows.
- Electing a controller for a bounded operational task.

Leader election is not required for every stateless API service.

## 3. Authority

Use a coordination mechanism with documented ownership and failure semantics.
Depending on the deployment, this may be a Kubernetes Lease, a database-backed
lease, or another supported coordination service.

A local Boolean such as `isLeader` is only an observation and is not proof
of exclusive authority.

## 4. Lease-Based Election

A leader periodically renews a lease. Other instances may attempt acquisition
when the lease expires according to the coordination mechanism.

Define:
- Lease duration.
- Renewal interval.
- Acquisition timeout.
- Identity of the holder.
- Behavior after renewal failure.
- Fencing strategy for protected writes.

## 5. Fencing and Split Brain

Network pauses can leave an old leader running after another instance has
taken over. Use a monotonic fencing generation or a protected resource that
rejects stale-owner operations.

Without fencing, two processes may both believe they have authority during
a partition or delayed renewal.

## 6. Scheduler Safety

Leadership can coordinate scheduler work distribution, but resource allocation
must still use atomic reservation and idempotency. A new leader must reconcile
in-flight operations before initiating conflicting work.

## 7. Failure Behavior

When lease renewal fails:
1. Stop initiating operations that require leadership.
2. Cancel or fence in-flight work where supported.
3. Avoid committing state with a stale generation.
4. Reacquire leadership only through the defined protocol.
5. Reconcile state after acquisition.

## 8. Observability

Track leader identity, lease renewal failures, election duration, leadership
changes, stale-owner rejections, and time spent without an active coordinator.

## 9. Testing

Test process crashes, delayed renewals, network partitions, simultaneous
candidates, and stale leaders attempting writes.