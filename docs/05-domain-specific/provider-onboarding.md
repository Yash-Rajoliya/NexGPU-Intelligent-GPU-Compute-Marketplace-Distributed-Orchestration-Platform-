# Provider Onboarding

## 1. Purpose

Define the process by which a compute provider becomes eligible to supply GPU capacity through the marketplace.

## 2. Onboarding stages

1. **Account creation:** Create a provider identity and bind it to an authenticated owner.
2. **Organization verification:** Collect and validate required organization and payment information according to the platform's operating model.
3. **Terms acceptance:** Record acceptance of provider, acceptable-use, security, billing, and service-level terms.
4. **Trust review:** Perform the applicable identity, infrastructure, and compliance checks.
5. **Cluster registration:** Register regions, clusters, nodes, network configuration, and operational contacts.
6. **Agent enrollment:** Establish authenticated communication between provider infrastructure and the control plane.
7. **Inventory discovery:** Collect GPU, CPU, memory, storage, network, driver, and runtime information.
8. **Health validation:** Confirm required health checks and telemetry are functioning.
9. **Capacity validation:** Verify that reported resources are owned, allocatable, and not double-advertised.
10. **Offer configuration:** Set supported resource types, pricing, availability windows, and interruption policies.
11. **Limited activation:** Begin with a controlled capacity limit or staged rollout.
12. **Production activation:** Enable broader marketplace visibility after policy requirements pass.

The exact verification evidence and activation thresholds depend on the platform's legal, financial, and operational requirements.

## 3. Provider states

| State | Meaning |
|---|---|
| `PENDING` | Registration received but not yet reviewed |
| `VERIFICATION_REQUIRED` | Additional evidence is required |
| `UNDER_REVIEW` | Trust checks are in progress |
| `APPROVED` | Trust checks passed; infrastructure may still be unready |
| `ACTIVE` | Provider may advertise eligible capacity |
| `SUSPENDED` | New offers or allocations are restricted by policy |
| `REJECTED` | Application did not satisfy required criteria |
| `OFFBOARDING` | Provider is exiting and existing commitments are being resolved |
| `CLOSED` | Provider account is closed after required cleanup |

Provider approval alone must not activate unverified nodes. Provider and resource eligibility are separate decisions.

## 4. Agent enrollment

Agent enrollment must use a strong, provider-scoped identity. Credentials should be uniquely associated with an agent or cluster, rotated, revocable, and restricted to necessary operations.

Enrollment must verify:

- Provider and cluster association
- Agent software version and supported protocol
- Authenticated transport
- Credential validity and revocation status
- Required security configuration
- Health and inventory reporting

A provider agent must not be able to claim ownership of another provider's resources by changing request fields.

## 5. Capacity activation

Before capacity becomes publicly discoverable, verify inventory consistency, freshness, health, scheduling compatibility, and applicable policy checks. Begin with a small or capped allocation volume when the provider is new or the evidence is incomplete.

Listings should automatically become ineligible when required health or capacity information exceeds its freshness threshold.

## 6. Revalidation

Revalidate providers when risk signals or material changes occur, including:

- Ownership or payment changes
- New regions or clusters
- Significant changes in hardware inventory
- Repeated failures or service-level violations
- Security incidents or suspicious telemetry
- Long periods of inactivity

Revalidation requirements should be proportionate to the risk and documented in policy.

## 7. Suspension and offboarding

Suspension should stop new commitments where necessary, prevent unsafe placement, and preserve evidence. Existing workloads require an explicit disposition: continue under restricted operation, migrate, checkpoint and stop, or terminate according to contractual and safety requirements.

Offboarding must reconcile reservations, allocations, usage, outstanding invoices, stored artifacts, credentials, and audit records. Revoking credentials must not delete billing or incident evidence required for legitimate retention.

## 8. Audit events

Record provider registration, evidence submission, review decisions, agent enrollment, capacity activation, suspension, reactivation, and offboarding. Include actor, timestamp, reason code, policy version, and correlation identifier.

## 9. Operational metrics

Track onboarding completion time, rejection reasons, agent enrollment failures, inventory validation failures, time to first eligible capacity, and provider suspension rate.