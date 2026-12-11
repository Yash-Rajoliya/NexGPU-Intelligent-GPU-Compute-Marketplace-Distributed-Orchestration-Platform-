
# Provider Onboarding Runbook

## 1. Purpose

Onboard a GPU compute provider without exposing tenants to unverified capacity or insecure infrastructure.

## 2. Preconditions

- Provider identity and required business information are submitted.
- Applicable provider terms and security requirements are accepted.
- A provider owner and operational contact are recorded.
- Required regions, GPU models, network requirements, and service-level expectations are documented.
- Provider verification and approval processes are available.

## 3. Procedure

1. **Register identity:** create the provider record and verify ownership using the approved identity workflow.
2. **Review eligibility:** assess required documentation, policy compliance, location constraints, and any trust checks required by the platform.
3. **Provision access:** issue a dedicated provider identity with minimum permissions. Avoid shared administrator credentials.
4. **Prepare infrastructure:** validate host OS, supported GPU drivers, runtime compatibility, networking, storage, and security controls.
5. **Install provider agent:** use a verified, approved release. Protect its credentials and restrict its permissions.
6. **Register cluster:** submit cluster metadata and region, then verify the registration state.
7. **Discover inventory:** compare reported GPU inventory with the provider's declared hardware and supported capabilities.
8. **Validate health:** check agent connectivity, GPU telemetry, node readiness, resource reporting, and clock/time synchronization.
9. **Run a controlled test:** execute a bounded validation workload without exposing production tenant data.
10. **Verify isolation:** confirm workload boundaries, network restrictions, storage access, and cleanup behavior.
11. **Enable capacity:** publish only verified eligible capacity. Apply approved pricing, quotas, and placement policies.
12. **Record approval:** store test results, owner, agent version, cluster identifiers, and any accepted exceptions.

## 4. Stop Conditions

Do not publish capacity if provider identity is unverified, inventory is inconsistent, the agent is untrusted, security controls fail, or health reporting is unreliable. Quarantine the provider and escalate unresolved risks.

## 5. Validation

- [ ] Provider identity and approval status are verified.
- [ ] Dedicated provider credentials are active.
- [ ] Cluster and nodes are registered.
- [ ] GPU inventory and health checks pass.
- [ ] Security/isolation checks pass.
- [ ] Test workload completes and is cleaned up.
- [ ] Capacity and pricing are accurate.
- [ ] Monitoring, support contacts, and escalation paths are recorded.

## 6. Rollback

Disable marketplace visibility, prevent new placements, revoke onboarding credentials if needed, and remove or quarantine untrusted inventory. Do not delete audit evidence or workload/billing records required for reconciliation.
