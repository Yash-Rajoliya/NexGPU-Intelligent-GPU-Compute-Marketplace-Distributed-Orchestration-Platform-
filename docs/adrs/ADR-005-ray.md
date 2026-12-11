
# ADR-005: Ray Integration for Distributed AI Workloads

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** AI Runtime and Platform Architecture

## Context

Some DGCM workloads require distributed execution across multiple GPU workers, including distributed training, data processing, and parallel inference. A general-purpose marketplace scheduler must integrate with workload runtimes without implementing every distributed execution primitive itself.

## Decision

Provide an optional Ray integration for compatible distributed AI workloads. DGCM remains responsible for marketplace admission, provider trust, capacity eligibility, tenant policy, and allocation lifecycle. Ray handles supported distributed execution within the admitted workload boundary.

## Rationale

Ray provides abstractions for distributed tasks, actors, and AI-oriented execution patterns. Integration can support multi-node workloads while separating marketplace policy from framework-specific execution.

## Alternatives Considered

- **Custom distributed runtime:** offers control but increases implementation and maintenance scope.
- **Kubernetes Jobs only:** suitable for many batch tasks but may require additional machinery for distributed task and actor semantics.
- **Framework-specific execution:** can optimize a workload family but reduces generality.

## Consequences

Positive:
- Reuse of established distributed execution abstractions.
- Potentially simpler support for compatible multi-node workloads.
- Separation between marketplace scheduling and runtime execution.

Trade-offs:
- Additional runtime, compatibility, and operational complexity.
- Ray's resource view must remain consistent with DGCM allocations.
- Failure recovery and checkpoint semantics vary by workload.
- Integration must prevent runtime actions from exceeding allocated resources.

## Operational Requirements

- Pin and validate supported Ray versions.
- Define supported workload types and GPU resource declarations.
- Integrate runtime status with DGCM workload state.
- Enforce resource boundaries and provider trust requirements.
- Test worker loss, driver failure, retry behavior, and cleanup.
- Document checkpoint compatibility and limitations.

## Revisit When

Revisit based on actual workload demand, runtime reliability, compatibility burden, and performance measurements.
