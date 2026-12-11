# ADR-026: Workload Isolation

- **Status:** Proposed
- **Decision owners:** Compute Platform and Security
- **Date:** 2026-10-13

## Context

The marketplace executes workloads submitted by different tenants, potentially on infrastructure operated by independent providers. Workloads may contain arbitrary code, dependencies, model files, and data. A shared GPU host introduces risks involving kernel access, process boundaries, resource exhaustion, data exposure, and escape from the execution environment.

## Decision

Use a **defense-in-depth workload isolation model**. Treat tenant workload code and images as untrusted unless explicitly assessed under a separate trusted-workload policy.

The isolation profile must match the risk level and hardware capabilities. It may combine:
- Dedicated workload identities and scoped credentials.
- Container or pod security restrictions.
- Namespaces, cgroups, seccomp, and Linux security controls.
- Network policies and restricted egress.
- Read-only or ephemeral filesystems where feasible.
- Resource quotas and runtime limits.
- GPU device access controls supported by the chosen hardware and runtime.
- Sandboxed or virtualized execution for workloads requiring a stronger boundary.

A container alone must not be represented as a complete security boundary for hostile multi-tenant code.

## Admission controls

Before execution, validate workload resources, image references, requested privileges, network policy, data access, runtime compatibility, and tenant quota. Reject unsupported privileged modes and unsafe host mounts.

## Alternatives considered

1. **Shared unrestricted containers:** Rejected due to weak controls against hostile workloads.
2. **Dedicated physical GPU host per tenant:** Stronger separation but expensive and less flexible.
3. **Risk-based layered isolation:** Chosen to balance security, utilization, and workload requirements.

## Consequences

### Positive
- Explicit isolation profiles support different workload risk levels.
- Resource and network controls reduce cross-tenant exposure.
- Stronger execution environments can be reserved for sensitive workloads.

### Negative
- Isolation configuration and runtime support require ongoing validation.
- Some workloads may be incompatible with restricted execution.
- Stronger isolation may reduce utilization or increase startup time.

## Security limitations

Hardware sharing does not automatically guarantee isolation of GPU memory, device state, caches, or side channels. The platform must document hardware-specific limitations and avoid advertising guarantees not supported by testing and vendor capabilities.

## Validation criteria

- Security tests attempt unauthorized host, network, filesystem, and cross-tenant access.
- Privileged workload requests are rejected unless explicitly approved.
- Resource limits are enforced under contention.
- GPU isolation claims are validated for supported hardware and drivers.
- Isolation profiles and exceptions are auditable.