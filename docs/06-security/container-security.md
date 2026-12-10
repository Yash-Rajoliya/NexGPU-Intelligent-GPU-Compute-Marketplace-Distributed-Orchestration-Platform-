# Container Security

## 1. Purpose

Define security requirements for container images and runtime workloads used by the Dynamic GPU Cluster & AI Compute Marketplace (DGCM). The platform runs control-plane services, provider agents, schedulers, and tenant workloads with different trust levels; container boundaries must not be treated as sufficient isolation on their own.

## 2. Security objectives

- Prevent container escape and unauthorized host access.
- Minimize privileges granted to platform and tenant containers.
- Ensure images are traceable to reviewed source and build processes.
- Restrict network access and filesystem exposure.
- Detect and respond to runtime anomalies.
- Preserve availability without allowing compromised workloads to affect other tenants.

## 3. Image requirements

1. Use approved base images and pinned versions or immutable digests.
2. Build images in controlled CI environments.
3. Scan operating-system packages and application dependencies before release.
4. Generate an SBOM for release artifacts.
5. Sign production images and verify signatures before deployment.
6. Reject images with prohibited critical vulnerabilities unless a documented, time-limited exception is approved.
7. Avoid embedding credentials, tokens, private keys, internal endpoints, or customer data in image layers.
8. Keep production images minimal and remove shells, compilers, and debugging utilities when they are not required.

## 4. Runtime requirements

- Run as a non-root user wherever feasible.
- Set `allowPrivilegeEscalation: false`.
- Drop Linux capabilities by default; add only explicitly justified capabilities.
- Apply seccomp and, where supported, AppArmor or SELinux profiles.
- Use a read-only root filesystem for services that do not require writes.
- Mount writable directories explicitly and restrict their size.
- Never mount the container runtime socket into an ordinary service or tenant workload.
- Prohibit privileged containers for tenant workloads.
- Prevent host PID, IPC, and network namespace sharing unless a platform-level exception is approved.
- Apply CPU, memory, ephemeral-storage, and GPU resource limits.
- Restrict hostPath mounts and device access to trusted infrastructure components.

## 5. GPU-specific considerations

GPU workloads may require device access and vendor runtime libraries. Device exposure must be mediated by the cluster's device plugin or an equivalent controlled runtime integration. A tenant workload must receive only the devices allocated to its placement record.

GPU access does not imply permission to access host devices, other tenants' processes, provider-agent credentials, or scheduler state. Multi-tenant GPU sharing requires explicit support from the hardware, driver, runtime, and isolation policy; otherwise use exclusive device allocation.

## 6. Admission and deployment

Admission policy should validate:

- Image registry and digest.
- Signature and provenance requirements.
- Security context and Linux capabilities.
- Host namespace and volume usage.
- Resource requests and limits.
- Service account and secret references.
- Required seccomp profile and approved runtime class.
- Tenant-specific placement and isolation requirements.

A failed validation must deny admission and emit a structured audit event. Break-glass overrides must be authenticated, authorized, time-limited, and reviewed.

## 7. Runtime monitoring

Monitor for unexpected process execution, privilege changes, suspicious file access, unauthorized outbound connections, and unexpected GPU device access. Correlate alerts with workload ID, tenant ID, node ID, image digest, and deployment revision.

## 8. Failure handling

If a running workload is suspected of escaping its container boundary:

1. Quarantine the node or workload using a controlled response action.
2. Stop new placements on the affected node.
3. Preserve relevant logs and forensic metadata.
4. Revoke exposed credentials and rotate affected secrets.
5. Reconcile scheduler and capacity state.
6. Rebuild the node from a trusted image when host integrity cannot be established.
7. Record the incident, root cause, and remediation.

## 9. Validation criteria

- Policy tests reject privileged and root tenant containers where prohibited.
- Unsigned or unapproved images fail admission.
- Containers cannot access unrelated host paths or credentials.
- Resource limits and device allocations match the placement record.
- Runtime alerts include sufficient identifiers for investigation.
- Exception workflows produce auditable records.