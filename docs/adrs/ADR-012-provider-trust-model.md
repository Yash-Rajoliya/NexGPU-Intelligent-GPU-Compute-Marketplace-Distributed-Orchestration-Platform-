
# ADR-012: Explicit Provider Trust and Capacity Eligibility

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Security Engineering and Marketplace Architecture

## Context

DGCM can aggregate GPU capacity from independently operated providers. Reported inventory, health, hardware identity, and isolation claims may not all have the same level of assurance.

## Decision

Represent provider trust and capacity eligibility explicitly. A provider must pass required onboarding and policy checks before its capacity is advertised or assigned to workloads.

Trust is not a permanent binary property: it must be revocable, scoped, and informed by ongoing health and security signals.

## Rationale

Explicit trust boundaries allow the marketplace to distinguish declared capacity from validated, eligible supply and to react to provider compromise or unreliable reporting.

## Alternatives Considered

- **Trust all registered providers:** reduces onboarding friction but exposes tenants to unverified infrastructure.
- **Treat all providers identically after approval:** fails to represent differences in hardware assurance, operational maturity, or policy.
- **Require identical high-assurance controls for every workload:** may be too restrictive for different workload sensitivity levels.

## Consequences

Positive:
- Clearer eligibility and quarantine rules.
- Support for workload-specific trust requirements.
- Auditable provider approval and revocation.

Trade-offs:
- Additional verification and operational overhead.
- Trust signals can be incomplete or costly to validate.
- Provider status changes may require workload migration or suspension.

## Operational Requirements

- Define provider onboarding and revalidation criteria.
- Authenticate and authorize all provider-reported changes.
- Record hardware and agent identity evidence where supported.
- Apply workload-specific isolation and placement requirements.
- Quarantine suspicious capacity.
- Provide a revocation and offboarding process.
- Avoid representing self-reported telemetry as independent attestation.

## Revisit When

Revisit based on threat-model updates, provider capabilities, compliance requirements, and evidence from incidents or audits.
