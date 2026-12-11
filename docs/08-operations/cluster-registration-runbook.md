
# Cluster Registration Runbook

## 1. Purpose

Register a provider cluster and verify that its nodes and GPUs are eligible for controlled marketplace use.

## 2. Required Inputs

- Provider identity and approved provider status.
- Unique cluster identifier and display name.
- Region/zone and supported runtime.
- Cluster endpoint or agent registration information.
- Declared node and GPU inventory.
- Network, storage, and security metadata required by policy.

## 3. Procedure

1. Authenticate the provider using its assigned identity.
2. Validate that the provider is authorized to register the cluster.
3. Check identifier uniqueness and reject conflicting ownership.
4. Validate required metadata and supported runtime versions.
5. Create the cluster in a pending-validation state.
6. Enroll or associate the provider agent using a secure bootstrap process.
7. Verify agent identity, connectivity, version, and heartbeat.
8. Discover nodes and GPUs; compare observed inventory with declared inventory.
9. Check node readiness, GPU health, driver/runtime compatibility, and resource telemetry.
10. Validate security controls, including workload isolation and restricted management access.
11. Run an approved health test or bounded workload.
12. Mark the cluster active only after required checks pass.
13. Publish only the eligible capacity subset to discovery and scheduling.
14. Record validation evidence and any accepted exceptions.

## 4. Failure Handling

- **Unauthorized provider:** reject registration and record the security event.
- **Duplicate or conflicting ID:** stop and resolve ownership; do not overwrite another provider's cluster.
- **Agent unreachable:** keep the cluster pending or quarantined.
- **Inventory mismatch:** block affected nodes/GPUs until reconciled.
- **Security check failure:** quarantine the cluster and escalate.
- **Partial health failure:** activate only explicitly supported healthy capacity, if policy permits.

## 5. Post-Registration Checks

- [ ] Cluster ownership is correct.
- [ ] Agent identity and heartbeat are valid.
- [ ] Node and GPU inventory is reconciled.
- [ ] Runtime and driver compatibility is verified.
- [ ] Telemetry and alerts are active.
- [ ] Only eligible capacity is advertised.
- [ ] Registration audit record is complete.

## 6. Change Management

Changes to cluster ownership, region, runtime, network boundaries, or GPU inventory require revalidation appropriate to the risk. Do not silently treat a newly discovered GPU as production-eligible.
