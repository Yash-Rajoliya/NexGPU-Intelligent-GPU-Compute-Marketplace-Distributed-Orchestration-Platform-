
# ADR-004: Kubernetes for Service Orchestration

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Platform Engineering

## Context

DGCM includes multiple backend services, supporting infrastructure, provider integrations, and operational components. These workloads require deployment management, health checks, resource controls, service discovery, and controlled updates.

## Decision

Use Kubernetes as the target orchestration platform for containerized DGCM services where the deployment environment supports it. Use declarative manifests or Helm charts with environment-specific configuration and controlled promotion.

GPU workloads require compatible device plugins, drivers, node configuration, scheduling constraints, and isolation controls.

## Rationale

Kubernetes provides declarative workload management, service discovery, deployment strategies, health probes, resource requests and limits, and an ecosystem for GPU scheduling and operations.

## Alternatives Considered

- **Virtual machines and system services:** viable for simpler deployments but require more custom orchestration.
- **Managed container platform:** may reduce operations but can constrain runtime and networking behavior.
- **Serverless services:** suitable for some event-driven tasks but not a universal fit for persistent control-plane and GPU workloads.

## Consequences

Positive:
- Consistent deployment patterns and service lifecycle management.
- Integration with observability and rollout tools.
- Declarative infrastructure and workload configuration.

Trade-offs:
- Cluster operation and upgrade complexity.
- GPU driver/device-plugin compatibility requirements.
- Networking and policy misconfiguration can affect service connectivity.
- Kubernetes health does not prove application-level correctness.

## Operational Requirements

- Use least-privilege service accounts and network policies.
- Define resource requests, limits, probes, disruption budgets, and autoscaling policies as appropriate.
- Pin and verify container images.
- Test upgrades, rollback, node drain, and recovery.
- Keep secrets out of image layers and source control.
- Validate GPU isolation and workload security separately.

## Revisit When

Revisit for workloads that are better served by managed runtimes, alternative orchestration, or specialized scheduling systems.
