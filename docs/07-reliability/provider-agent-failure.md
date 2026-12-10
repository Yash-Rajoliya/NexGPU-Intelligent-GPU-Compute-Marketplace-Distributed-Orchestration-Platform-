# Provider Agent Failure

## 1. Purpose

Define the platform response when a provider agent stops reporting telemetry, loses connectivity, crashes, or reports inconsistent state.

## 2. Detection

Monitor heartbeat age, telemetry freshness, connection status, agent version, GPU inventory, reported node health, and acknowledgement of lifecycle commands.

Use configurable thresholds based on network characteristics. Distinguish temporary communication loss from confirmed host failure where possible.

## 3. Capacity handling

When agent health becomes uncertain:

- Mark affected capacity stale or unavailable according to policy.
- Prevent new placements that depend on unverified capacity.
- Preserve existing workload and reservation records.
- Avoid releasing allocations solely because a heartbeat is missing.
- Escalate to node-level or provider-level quarantine when evidence warrants it.

## 4. Running workloads

Agent failure does not prove that a workload has stopped. Determine execution state through independent signals where available. Avoid starting duplicate executions while the original may still be active.

If execution cannot be verified, apply the workload's interruption policy and reconcile after connectivity returns.

## 5. Recovery

1. Restore authenticated agent connectivity.
2. Verify agent identity and software version.
3. Obtain fresh inventory and health reports.
4. Compare reported state with scheduler reservations and cluster observations.
5. Resolve discrepancies.
6. Restore capacity only after required health and trust checks pass.

## 6. Security response

If compromise is suspected, revoke agent credentials and quarantine its capacity. Re-enrollment must follow the approved identity and trust-validation process.

## 7. Validation criteria

Simulate agent crashes, network partitions, stale heartbeats, duplicate reports, and revoked credentials. Confirm that uncertain capacity is not allocated and that recovery does not duplicate workloads or prematurely release resources.