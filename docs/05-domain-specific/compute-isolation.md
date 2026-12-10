# Compute Isolation

## 1. Purpose

Define controls that prevent one tenant's workload from accessing another tenant's data, processes, credentials, or allocated compute resources.

Compute isolation is a layered security property. A namespace or scheduler label alone is not a sufficient isolation boundary for untrusted workloads.

## 2. Isolation layers

- **Identity:** Tenant-scoped identities and short-lived workload credentials.
- **Scheduling:** Enforced ownership and non-conflicting resource allocations.
- **Container runtime:** Restricted capabilities and validated runtime configuration.
- **Operating system:** Process, filesystem, and privilege separation.
- **GPU access:** Controlled device assignment and supported isolation features.
- **Network:** Tenant-scoped connectivity and restricted egress.
- **Storage:** Scoped object access, encryption, and access-control enforcement.
- **Secrets:** Per-workload secret injection and limited credential lifetime.
- **Observability:** Tenant-scoped logs, metrics, and workload metadata access.

## 3. Isolation profiles

The platform may offer different profiles, such as standard container isolation, stronger sandboxing, or dedicated compute. Each profile must state its threat assumptions and supported workload types.

Dedicated devices do not by themselves prevent host-level or network-level attacks.

## 4. GPU isolation

Use device plugins, supported GPU partitioning, or exclusive device assignment according to the platform's validated hardware configuration.

Where devices are shared, document the sharing model, enforceable resource limits, and residual risks. GPU memory accounting is not equivalent to hardware-enforced isolation.

## 5. Workload admission controls

Before execution, validate:
- Approved image and immutable image digest
- Resource requests and limits
- Permitted runtime class
- Privilege and capability restrictions
- Host path and device access
- Network policy
- Secret and service-account permissions
- Tenant and provider eligibility
- Required isolation profile

Reject workloads that request prohibited privileges or unsupported isolation guarantees.

## 6. Runtime lifecycle

Create an isolated execution environment, attach only authorized resources, inject scoped credentials, monitor execution, and revoke access after completion. Cleanup must remove temporary credentials and ephemeral data according to retention policy.

## 7. Side channels and shared hardware

Shared GPUs, CPUs, caches, memory buses, and network devices can expose residual side-channel risks. Higher-assurance workloads may require dedicated hardware or approved confidential-computing capabilities where available.

Do not claim resistance to all side-channel attacks without supporting evidence.

## 8. Isolation verification

Test cross-tenant filesystem access, network reachability, secret access, GPU device visibility, privilege escalation paths, and cleanup after termination. Re-test when runtime, kernel, driver, or device-plugin versions change.

## 9. Incident handling

On suspected isolation failure, restrict new placements, isolate affected resources, preserve evidence, assess possible data exposure, revoke compromised credentials, and follow the security incident process.

## 10. Audit and observability

Record the isolation profile, image digest, runtime configuration, assigned resources, policy version, and relevant security events. Avoid collecting sensitive tenant workload contents unless explicitly required and authorized.