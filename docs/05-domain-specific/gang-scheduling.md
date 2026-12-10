# Gang Scheduling

## 1. Purpose

Coordinate allocation and launch of workloads that require multiple resources to be available together, such as distributed training workers or tightly coupled multi-GPU jobs.

## 2. Core guarantee

A gang is admitted only when its required members can be reserved under one consistent allocation decision. Independent successful reservations are not equivalent to an atomic gang allocation.

The platform must define whether its guarantee covers reservation only, simultaneous launch, or continued group availability. These guarantees require different mechanisms.

## 3. Gang specification

A gang request includes:

- Gang and workload identifiers
- Required member count
- Per-member CPU, RAM, GPU, and storage resources
- Required topology and placement constraints
- Start deadline and maximum wait time
- All-or-nothing or explicitly supported partial-start policy
- Retry and recovery policy
- Reservation expiry and cleanup behavior

## 4. Admission workflow

1. Validate the group specification and member requirements.
2. Compute a complete feasible placement.
3. Reserve all members through a durable transaction or coordinated reservation protocol.
4. Persist the gang decision and allocation generation.
5. Dispatch all members.
6. Confirm runtime admission for every required member.
7. Release the barrier and allow coordinated execution.
8. Reconcile failures or cancellations.

Do not start an all-or-nothing gang merely because the first member is ready.

## 5. Coordination and idempotency

Use a durable gang state machine, for example:

`PENDING → RESERVING → RESERVED → STARTING → RUNNING`

Failure states may include `RETRYING`, `ABORTING`, `FAILED`, and `CANCELLED`.

Every state transition should be conditional on the current version and use an idempotency key. Recovery after scheduler restart must reconstruct state from durable records rather than process memory alone.

## 6. Partial failure

If reservation fails, release acquired reservations. If launch fails after reservation, cancel or stop already launched members and release resources according to policy. If a member fails during execution, invoke the workload's distributed recovery policy rather than automatically replacing one member without considering group consistency.

## 7. Timeouts and leases

Reservations should expire if the group does not launch within the allowed period. Cleanup must be idempotent and verify ownership so an expired cleanup operation cannot release a newer allocation.

## 8. Fairness

Gang requests can hold capacity while waiting for a complete feasible set. Apply bounded reservation windows, tenant quotas, queue aging, and explicit starvation controls.

## 9. Observability

Track gang admission latency, time spent reserving, incomplete reservation cleanup, launch-barrier duration, gang failure rate, and capacity held by pending gangs.

## 10. Limitations

True atomic allocation across independent providers or regions is difficult and may require a distributed reservation protocol with compensating actions. Document the actual consistency guarantee and failure behavior rather than claiming global atomicity by default.