# Failure Detection

## 1. Purpose

Define how services identify failed, unhealthy, disconnected, or stale
components without mistaking temporary delays for confirmed failure.

## 2. Failure Signals

Use multiple signals where appropriate:
- Heartbeat age.
- Request timeout rate.
- Health-check result.
- Consecutive connection failures.
- Kafka consumer lag.
- Node and GPU health reports.
- Runtime reconciliation results.
- Missing progress beyond an operation deadline.

A single failed request is not always sufficient evidence that a component
has permanently failed.

## 3. Heartbeats

A heartbeat should include:
- Component identity.
- Observation timestamp.
- Sequence or generation where supported.
- Component version.
- Health summary.
- Optional capacity summary.

Validate the sender's identity. Reject stale reports when sequence or
generation checks are available.

## 4. Failure States

Distinguish:
- Healthy.
- Degraded.
- Suspected failure.
- Unavailable.
- Recovering.
- Permanently removed.

Use explicit transition rules and thresholds. Define whether a component is
eligible for new workloads while degraded or suspected.

## 5. Provider and Node Detection

When a provider agent stops reporting:
1. Mark its observations stale after the configured threshold.
2. Prevent stale capacity from being newly allocated.
3. Query the runtime or provider where possible.
4. Reconcile running workloads and reservations.
5. Apply checkpoint, retry, or termination policy.
6. Restore eligibility only after health and capacity are revalidated.

## 6. False Positives

Use hysteresis, consecutive observations, or recovery confirmation to avoid
rapid state flapping. Do not extend lease validity merely because a heartbeat
arrived if the sender's authority or generation is invalid.

## 7. Failure Detection vs. Recovery

Detection identifies a suspected or confirmed condition. Recovery is a
separate workflow that determines what action is safe.

Do not automatically release a reservation solely because a heartbeat is
missing if the runtime may still be executing the workload.

## 8. Observability

Track heartbeat age, failure-detection delay, state flapping, false-positive
rate where measurable, and time from detection to recovery.

## 9. Testing

Simulate network partitions, delayed heartbeats, agent restarts, clock skew,
partial node failures, and recovered components sending stale reports.