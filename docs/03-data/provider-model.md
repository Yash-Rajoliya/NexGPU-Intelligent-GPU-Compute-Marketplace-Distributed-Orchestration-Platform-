# Provider Data Model

## 1. Purpose

Define the provider identity, infrastructure registration, and operational
records required to supply GPU capacity to the marketplace.

## 2. Ownership

`identity-service` owns provider identity, membership, and account-level
authorization. `capacity-service` owns operational cluster, node, GPU
inventory, and capacity observations. `marketplace-service` owns provider
listings and offers. `billing-service` owns financial settlements and
provider-related payable records where supported.

A provider profile must not become a shared writable record across services.

## 3. Provider Profile

Suggested fields:
- `id`
- `tenant_id` or owning organization reference
- `display_name`
- `provider_state`
- `verification_state`
- `default_region`
- `created_at`
- `updated_at`

Do not store credentials, private keys, or sensitive verification documents
in the ordinary profile row. Store protected document references separately
with restricted access and retention rules.

## 4. Provider Membership

Suggested fields:
- `id`
- `provider_id`
- `user_id`
- `role`
- `membership_state`
- `created_at`
- `updated_at`

Only authorized provider members may manage provider-owned clusters, pricing,
and settlement information. Membership revocation must invalidate or expire
relevant sessions and authorization grants.

## 5. Infrastructure Registration

Capacity-service may maintain:
- `clusters`
- `nodes`
- `gpu_devices`
- `agent_registrations`
- `agent_heartbeats`
- `health_reports`

Registration must bind each agent to an authorized provider and cluster.
Agent-supplied identifiers are input, not proof of identity. Authenticate
agents using a managed credential, workload identity, or certificate-based
mechanism appropriate to the deployment.

## 6. Provider Lifecycle

Suggested account states:
`PENDING_VERIFICATION`, `ACTIVE`, `SUSPENDED`, `REJECTED`, `CLOSED`

Suggested infrastructure states are defined separately for clusters, nodes,
and devices. Suspending a provider should stop new allocations according to
policy without silently erasing existing reservations or financial history.

## 7. Operational Observations

Heartbeats and inventory reports should include:
- Provider and cluster references
- Agent identity and version
- Observation timestamp
- Report sequence or version
- Relevant health and capacity information

Reject stale or replayed reports when ordering information is available.
Do not treat an agent's reported GPU count as sufficient evidence that those
resources are unreserved and safe to allocate.

## 8. Provider Financial Attribution

Billing records should reference provider and reservation identifiers used
for a charge or settlement. Preserve the applied rate, unit, contract or price
version, and execution interval required for reconciliation.

## 9. Indexing Candidates

- `(provider_id, membership_state)` for memberships
- `(provider_id, cluster_state)` for clusters
- `(cluster_id, node_state)` for nodes
- `(provider_id, created_at DESC)` for provider operational history

Validate physical indexes against the final schema and query plans.