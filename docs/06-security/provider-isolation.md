# Provider Isolation

## 1. Purpose

Prevent one provider from controlling, observing, or modifying another provider's registered infrastructure, inventory, credentials, workloads, and commercial records.

## 2. Provider-scoped resources

Provider ownership applies to:
- Provider accounts and verification records
- Clusters, nodes, and GPU inventory
- Agent identities and credentials
- Health and telemetry reports
- Capacity offers and availability windows
- Provider-specific reservations and allocations
- Earnings, usage statements, and settlement records
- Incident records and administrative actions

## 3. Identity and ownership

Every provider-scoped operation must resolve the authenticated provider identity and verify ownership of the target resource.

Do not trust `provider_id`, `cluster_id`, or `node_id` supplied in a request without checking their relationship to the authenticated principal.

## 4. Agent isolation

Enroll agents to a specific provider and cluster. Use unique credentials with restricted permissions, revocation, and rotation.

Agents should report only authorized infrastructure and must not be able to:
- Publish inventory for another provider
- Modify unrelated provider listings
- Access other providers' agent credentials
- Read tenant data outside authorized runtime operations
- Change their own trust level or approval status

## 5. Service and data boundaries

The capacity service validates provider ownership and inventory generations. The marketplace service owns commercial listings and offer state. Provider-facing APIs must not allow direct mutation of another provider's records.

Use explicit authorization between services and preserve the source provider identity in authenticated events.

## 6. Marketplace confidentiality

Public listings may expose approved hardware and offer attributes. Private information—such as node addresses, credentials, detailed security evidence, and internal operating costs—must remain restricted.

Do not expose one provider's confidential bid, contract, or settlement details to another provider.

## 7. Capacity integrity

Reconcile provider-reported capacity with platform allocation records and available independent observations. Detect duplicate device identities, conflicting ownership claims, and impossible resource quantities.

A provider must not be able to make already allocated resources available to a second tenant simply by submitting a modified inventory report.

## 8. Suspension and revocation

When a provider is suspended, prevent new capacity publication or allocations according to policy. Revoke affected agent credentials when required and determine the disposition of existing workloads and reservations.

Preserve audit and financial records needed for legitimate reconciliation.

## 9. Auditing

Record provider registration, agent enrollment, inventory updates, capacity publication, credential changes, suspension, reactivation, and administrative overrides.

## 10. Testing

Test cross-provider identifier substitution, forged inventory updates, credential reuse, agent impersonation, unauthorized listing changes, and access to other providers' financial records.

## 11. Acceptance criteria

Provider isolation requires verified identity binding, resource ownership checks, scoped agent permissions, and negative tests demonstrating that one provider cannot access or mutate another provider's private resources.