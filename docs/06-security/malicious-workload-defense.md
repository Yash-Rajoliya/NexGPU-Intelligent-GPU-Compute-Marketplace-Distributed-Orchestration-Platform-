# Malicious Workload Defense

## 1. Purpose

Define controls for detecting and containing tenant workloads that attempt to compromise the DGCM platform, other tenants, GPU hosts, or external systems.

## 2. Threats

Treat tenant-supplied images, commands, model files, datasets, plugins, and runtime dependencies as untrusted. Threats include container escape, resource exhaustion, unauthorized scanning, cryptomining, credential theft, malware execution, and attempts to reach cloud metadata or internal control-plane endpoints.

## 3. Admission controls

Before scheduling, validate the tenant identity, workload ownership, requested image, command and configuration policy, resource quotas, network profile, secret references, storage permissions, and required isolation class.

Reject workloads that request prohibited privileges, host namespaces, unrestricted host mounts, unauthorized device access, or unsupported runtime features. Admission must be enforced server-side; frontend validation is not an authorization boundary.

## 4. Runtime containment

- Run workloads using least-privilege security contexts.
- Apply CPU, memory, storage, process-count, GPU, and execution-time limits.
- Restrict network ingress and egress by workload policy.
- Block access to control-plane and node-management endpoints unless explicitly required.
- Prevent access to host credentials, container runtime sockets, and unrelated mounted volumes.
- Use runtime threat detection where supported.
- Apply node quarantine when host integrity is uncertain.

## 5. Resource abuse detection

Detect sustained quota violations, abnormal GPU utilization, rapid workload creation, repeated failed admissions, excessive network traffic, and unusual storage growth. Distinguish policy violations from legitimate high-throughput AI workloads through configurable thresholds and contextual analysis.

## 6. Response

For a confirmed or high-confidence threat:

1. Stop or isolate the workload using an authorized response action.
2. Prevent new placements for the affected workload or tenant where justified.
3. Preserve relevant audit, network, runtime, and scheduler events.
4. Revoke workload-scoped credentials.
5. Determine whether other workloads or nodes were affected.
6. Restore capacity only after cleanup and health checks.
7. Document the decision and provide an appeal or review path where policy requires it.

## 7. Validation criteria

- Privileged workload requests are rejected.
- Quotas constrain runaway workloads.
- Network policy blocks prohibited internal endpoints.
- A compromised workload cannot retrieve unrelated tenant secrets.
- Containment actions are authorized, auditable, and idempotent.