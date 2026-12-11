
# Provider Offboarding Runbook

## 1. Purpose

Remove a provider from DGCM safely while preserving tenant workloads, financial records, and auditability.

## 2. Initiation

Record the offboarding reason, requested effective time, provider identity, affected clusters, contract obligations, and approving owner. Treat security-driven offboarding as a potential incident.

## 3. Procedure

1. Verify the requester and authority to initiate offboarding.
2. Stop new marketplace listings or mark the provider unavailable for new placements.
3. Identify running, queued, reserved, and checkpointed workloads on the provider.
4. Notify affected tenants according to policy and contractual requirements.
5. Migrate, checkpoint, complete, or terminate workloads according to each workload's recovery and termination policy.
6. Confirm no workload remains active before disabling execution access.
7. Reconcile usage, pending charges, credits, bids, reservations, and settlements.
8. Export or retain required operational and audit evidence.
9. Revoke provider agent credentials, API tokens, certificates, and access grants.
10. Remove provider capacity from discovery and scheduling.
11. Remove cluster integrations and network permissions when safe.
12. Retain records according to the applicable retention policy and close the offboarding record.

## 4. Security-Driven Offboarding

If malicious behavior or compromise is suspected, immediately restrict new placements and isolate affected infrastructure. Coordinate with security and incident response. Do not wait for ordinary workload migration if continued execution creates unacceptable risk. Preserve evidence and assess tenant data exposure.

## 5. Data and Billing Controls

Do not delete billing ledger entries or audit records as part of ordinary offboarding. Reconcile final usage and make outstanding financial state explicit. Tenant data stored on provider-controlled systems must be handled according to the platform's deletion and retention policies.

## 6. Completion Checklist

- [ ] New placements are disabled.
- [ ] All affected workloads have a recorded disposition.
- [ ] Billing and settlement are reconciled or assigned follow-up owners.
- [ ] Credentials and access grants are revoked.
- [ ] Capacity is no longer discoverable or schedulable.
- [ ] Required evidence and records are retained.
- [ ] Provider status and reason are recorded.
- [ ] Stakeholders are notified.
