# ADR-021: Multi-Region Architecture

- **Status:** Proposed
- **Decision owners:** Platform Architecture and SRE
- **Date:** 2026-10-13

## Context

The Dynamic GPU Cluster & AI Compute Marketplace must support geographically distributed GPU providers and tenants. Regional deployments can improve workload locality, reduce cross-region data transfer, limit the impact of regional failures, and support regional capacity markets.

A single global control plane would simplify coordination but create a large failure domain and introduce cross-region latency for scheduling and capacity operations. Independent regional deployments improve isolation but require explicit handling of global identity, marketplace visibility, capacity ownership, and failover.

## Decision

Adopt a **regional-cell architecture** with a defined control plane and data plane in each supported region.

Each regional cell owns its local:
- Workload execution and lifecycle state.
- GPU capacity inventory and provider health.
- Scheduling and capacity reservation operations.
- Regional checkpoint metadata and workload telemetry.
- Regional event processing and operational dashboards.

Global services may provide identity federation, marketplace discovery, policy distribution, aggregated analytics, and cross-region routing. Global services must not become synchronous dependencies for every workload scheduling decision.

Each resource has one authoritative home region. Cross-region operations must use explicit APIs and asynchronous events rather than directly modifying another region's authoritative database.

## Alternatives considered

1. **Single centralized control plane:** Simpler initial implementation, but increases latency and expands the failure domain.
2. **Fully independent regional deployments:** Strong isolation, but duplicates global marketplace and identity capabilities.
3. **Regional cells with limited global coordination:** Chosen for the balance of autonomy, scalability, and controlled cross-region coordination.

## Consequences

### Positive
- Regional failures can be contained.
- Scheduling can prefer local data and compute.
- Regional capacity and workload operations can continue during some global-service outages.
- Capacity can be expanded region by region.

### Negative
- Global views may be eventually consistent.
- Cross-region scheduling and migration require explicit workflows.
- Deployment, observability, and schema compatibility become more complex.

## Consistency and failover

- Regional workload and reservation ownership is authoritative within the home region.
- Global marketplace projections may be eventually consistent.
- A failover must not create two active owners for the same workload or reservation.
- Recovery must reconcile leases, workload execution status, checkpoint availability, and billing records before resuming affected work.
- Cross-region failover must be policy-driven; it must not assume GPU types, quotas, data residency, or pricing are equivalent.

## Security

Authenticate service-to-service requests across regions. Authorize each operation against tenant, resource, and regional ownership. Encrypt inter-region traffic and restrict data replication according to tenant policy and applicable residency requirements.

## Validation criteria

- Regional failure scenarios are tested with documented recovery objectives.
- Resource ownership remains unambiguous during network partitions.
- Cross-region operations are idempotent and auditable.
- Regional operation does not depend on synchronous access to a global database for every scheduling request.
- Recovery verifies billing and execution state before final settlement.