# GPU Failure Detection

## 1. Purpose

Detect GPU and host failures early enough to prevent unsafe placement, limit workload disruption, and initiate recovery.

## 2. Failure categories

- **Device failure:** GPU disappears, becomes inaccessible, or reports hardware errors.
- **Driver/runtime failure:** Driver resets, runtime incompatibility, or device initialization errors.
- **Node failure:** Host crash, kernel fault, or loss of power.
- **Network failure:** Node or interconnect connectivity degrades beyond workload requirements.
- **Agent failure:** Provider agent stops reporting or returns invalid telemetry.
- **Application failure:** Workload process exits, hangs, or fails health checks.
- **Capacity inconsistency:** Reported inventory conflicts with observed allocations.
- **Suspected compromise:** Unexpected behavior indicates a security risk.

Different categories require different remediation and should not be collapsed into a single generic “GPU down” condition.

## 3. Detection methods

Use complementary mechanisms:

- Periodic heartbeats and health probes
- GPU vendor telemetry and hardware error indicators
- Runtime and container exit events
- Node and orchestration events
- Workload-level progress checks
- Inventory-to-allocation reconciliation
- Independent control-plane reachability checks

A missed heartbeat is evidence of lost visibility, not proof of a specific hardware failure.

## 4. Detection pipeline

1. Collect and authenticate observations.
2. Validate timestamps, sequence numbers, and resource identity.
3. Correlate multiple signals over a defined time window.
4. Evaluate detection rules and severity.
5. Change health state using a versioned transition.
6. Prevent new placement when eligibility cannot be established.
7. Reconcile affected allocations and open an incident when warranted.
8. Trigger recovery policy and observe the result.

## 5. Detection confidence

Represent severity and confidence separately. For example, repeated missing heartbeats may produce high operational severity but low confidence about the root cause.

Use configurable thresholds, hysteresis, and consecutive-failure requirements to reduce alert flapping. Critical hardware errors may require immediate action without waiting for repeated samples.

## 6. Failure state transitions

A typical transition is:

`HEALTHY → SUSPECT → UNHEALTHY → QUARANTINED`

Recovery requires explicit evidence such as successful device enumeration, passing health checks, reconciled inventory, and operator approval when policy requires it. A single successful heartbeat should not automatically clear a severe fault.

## 7. Impact assessment

For each failure, identify:
- Running workloads and allocations
- Reservation commitments
- Checkpoint availability and age
- Data-locality dependencies
- Estimated interruption and recovery time
- Billing consequences and service-level impact

## 8. Recovery actions

Depending on failure class and workload policy:

- Stop new allocations.
- Retry transient probes.
- Restart a managed workload only when safe.
- Checkpoint and reschedule if supported.
- Migrate to another compatible node or region when feasible.
- Quarantine a device or node.
- Escalate to provider or platform operators.

Recovery attempts must be bounded and idempotent. Repeated restarts must not create duplicate workloads or duplicate billing records.

## 9. Incident and audit records

Record first detection time, last known healthy time, signals, affected resources, confidence, actions, actor, policy version, and recovery outcome. Preserve enough evidence to distinguish hardware faults from software, network, and reporting failures.

## 10. Validation

Test detection with simulated heartbeat loss, device removal, runtime failure, stale telemetry, reordered events, agent restart, and partial network partitions. Document false-positive and detection-delay objectives for each deployment profile.