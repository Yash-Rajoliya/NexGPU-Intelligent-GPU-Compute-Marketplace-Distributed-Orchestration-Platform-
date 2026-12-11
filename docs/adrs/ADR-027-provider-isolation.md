# ADR-027: Provider Isolation

- **Status:** Proposed
- **Decision owners:** Provider Platform and Security
- **Date:** 2026-10-13

## Context

The marketplace integrates GPU capacity from multiple independent providers. Provider infrastructure, agent credentials, network paths, software versions, and operational practices may differ. A compromised provider agent or malicious provider must not gain unrestricted access to platform control-plane resources or other providers' assets.

## Decision

Enforce **provider-scoped identity, authorization, and network isolation**.

Each provider must have a distinct identity and explicit association with registered clusters, nodes, GPUs, and capacity offers. Provider agents receive narrowly scoped credentials that can be revoked and rotated.

Provider agents may report authorized telemetry and perform approved node operations. They must not be trusted to set tenant identity, alter billing records, approve their own trust status, or directly modify another provider's resources.

Platform services must validate provider ownership on every state-changing operation.

## Control requirements

- Authenticate provider-agent connections using approved service credentials and, where supported, mutual TLS.
- Bind credentials to provider and cluster identities.
- Restrict agent egress and inbound access.
- Validate reported inventory against permitted schemas and sanity bounds.
- Rate-limit and audit sensitive agent operations.
- Revoke credentials and quarantine provider capacity when compromise is suspected.
- Keep provider secrets separate from tenant workload secrets.
- Use independent trust and health signals before advertising capacity.

## Alternatives considered

1. **Shared global agent credential:** Rejected because compromise could affect many providers.
2. **Provider self-attestation only:** Insufficient as the sole trust mechanism.
3. **Provider-scoped credentials and policy enforcement:** Chosen for bounded authority and auditability.

## Consequences

### Positive
- Compromise can be limited to a provider or cluster.
- Resource ownership is explicit.
- Credential revocation and provider quarantine have clear targets.

### Negative
- Credential lifecycle and provider onboarding become more complex.
- Provider-reported data still requires validation and cannot prove all hardware claims.
- Quarantine and recovery workflows must be operationally supported.

## Validation criteria

- A provider cannot access another provider's resources.
- Revoked agent credentials are rejected.
- Invalid or implausible inventory reports are quarantined or flagged.
- Provider actions and security exceptions are auditable.
- Agent compromise exercises validate containment and recovery procedures.