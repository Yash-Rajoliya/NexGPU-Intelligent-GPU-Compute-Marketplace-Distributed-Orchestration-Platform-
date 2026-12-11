
# ADR-011: Provider Agent for Capacity and Health Reporting

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Provider Platform and Security Engineering

## Context

DGCM needs a reliable way to discover provider GPU inventory, report node health, and communicate capacity changes without requiring the central control plane to directly administer every provider host.

## Decision

Use a provider-side agent as the controlled integration point for inventory discovery, health reporting, and supported lifecycle operations. The agent communicates with authenticated control-plane endpoints using a dedicated provider identity.

The agent must not receive broad marketplace or cross-provider privileges.

## Rationale

A provider agent creates a defined boundary between provider infrastructure and DGCM. It can normalize telemetry and reduce the need for inbound administrative access to provider nodes.

## Alternatives Considered

- **Central polling:** can simplify agent deployment but may require broader network reachability and provider-specific access.
- **Provider-specific custom integrations:** offer flexibility but increase compatibility and support costs.
- **Unauthenticated telemetry endpoints:** unacceptable because reported capacity and health influence allocation decisions.

## Consequences

Positive:
- Clear provider integration boundary.
- Standardized inventory and health reporting.
- Potentially simpler provider-side deployment and operations.

Trade-offs:
- Agent lifecycle and compatibility must be maintained.
- Agent compromise can affect the trustworthiness of reported state.
- Offline agents create stale capacity information.
- Agent commands require strong authorization and auditing.

## Operational Requirements

- Authenticate agents with scoped, revocable identities.
- Sign or otherwise securely distribute agent artifacts.
- Validate provider ownership for all updates.
- Track heartbeat freshness and inventory versions.
- Apply bounded retries and backpressure.
- Avoid executing untrusted tenant payloads with agent privileges.
- Support controlled upgrade, revocation, and offboarding.

## Revisit When

Revisit if provider scale, security posture, or runtime integration needs justify a different collection architecture.
