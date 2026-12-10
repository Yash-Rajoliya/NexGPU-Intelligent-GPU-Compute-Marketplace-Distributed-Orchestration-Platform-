
# Scheduler Architecture

## 1. Purpose

Define the architecture of the scheduling service responsible for matching workload requirements to eligible GPU resources while preserving allocation correctness, fairness, and operational safety.

## 2. Responsibilities

The scheduler:
- Receives scheduling requests from authorized platform workflows.
- Evaluates resource, runtime, topology, and policy constraints.
- Obtains sufficiently fresh capacity information.
- Ranks eligible candidates according to configured policy.
- Coordinates concurrency-safe resource reservations.
- Records scheduling decisions and outcomes.
- Coordinates allocation release and recovery.
- Exposes diagnostics and metrics for scheduling behavior.

The scheduler does not own provider identity, marketplace pricing policy, or financial ledger state. It consumes authoritative information through documented contracts.

## 3. Scheduling Inputs

A scheduling request may include:
- Workload and tenant identifiers.
- Required GPU model or capability.
- GPU count, memory, CPU, RAM, and storage requirements.
- Runtime compatibility requirements.
- Network and topology constraints.
- Region and locality preferences.
- Deadline, priority, and interruption tolerance.
- Quota and fairness context.
- Commercial reservation or pricing references.

Inputs must be validated. Tenant-provided values must not override trusted identity or authorization context.

## 4. Scheduling Pipeline

1. **Admission check:** validate workload state, authorization, quota, and policy.
2. **Requirement normalization:** convert workload constraints into a canonical resource request.
3. **Candidate discovery:** obtain capacity candidates and relevant inventory metadata.
4. **Freshness validation:** reject or revalidate stale or uncertain capacity.
5. **Hard-constraint filtering:** remove incompatible or unauthorized candidates.
6. **Candidate scoring:** rank eligible resources by the configured optimization policy.
7. **Reservation:** atomically claim or lease resources under the allocation protocol.
8. **Commit:** persist the scheduling decision and allocation reference.
9. **Dispatch:** request execution through the selected runtime integration.
10. **Observation:** reconcile runtime status with durable workload and allocation state.

A failed reservation requires retrying candidate selection or returning a defined no-capacity outcome. Candidate scoring alone does not reserve resources.

## 5. Placement Constraints

### Hard constraints

Examples include:
- GPU model or required device capability.
- GPU memory and device count.
- Provider and tenant security policy.
- Runtime compatibility.
- Resource availability.
- Quota and commercial eligibility.
- Required isolation or attestation capabilities.

### Soft constraints

Examples include:
- Lower cost.
- Better locality.
- Lower predicted queue time.
- Reduced fragmentation.
- Preferred provider or region.
- Improved expected utilization.

Soft optimization must never override hard constraints.

## 6. Concurrency and Durable State

Multiple scheduler replicas may process requests concurrently. The allocation protocol must use transactional reservations, compare-and-set state transitions, leases, or another reviewed coordination mechanism.

In-memory candidate caches may improve performance but cannot be the sole authority for exclusive GPU allocation.

Reservation state should record ownership, resource identity, status, expiration where applicable, and the operation that created it.

## 7. Fairness and Priority

The scheduler may use weighted fair sharing, quotas, priority classes, or reserved capacity. The selected policy must define starvation handling, preemption eligibility, and the interaction between fairness and commercial commitments.

## 8. Gang Scheduling

Gang workloads require a documented all-or-nothing or coordinated reservation protocol. Independent placement of individual members is not sufficient if partial allocation can leave the workload unusable or consume capacity indefinitely.

## 9. Preemption and Recovery

Preemption requires an explicit workload policy, interruption budget, checkpoint capability, and release protocol. A workload must not be marked safely recoverable unless its checkpoint is durable and compatible with the destination runtime.

## 10. Failure Handling

- Bound candidate-search duration and retry counts.
- Revalidate capacity before committing allocation.
- Handle scheduler restarts by recovering durable state.
- Reconcile allocations with runtime observations.
- Quarantine uncertain resources rather than treating them as free.
- Record rejected candidates and actionable reasons without exposing sensitive cross-tenant information.

## 11. Observability

Measure scheduling latency, candidate count, filtering reasons, reservation conflicts, placement success, allocation duration, queue wait time, resource fragmentation, and recovery outcomes.

## 12. Validation

Test concurrent scheduling, stale capacity, partial reservation failure, scheduler restart, duplicate commands, gang scheduling, lease expiry, and reconciliation with runtime state.
