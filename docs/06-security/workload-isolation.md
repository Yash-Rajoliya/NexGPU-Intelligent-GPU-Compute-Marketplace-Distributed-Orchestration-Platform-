# Workload Isolation

## 1. Purpose

Define controls for safely executing tenant-supplied workloads on GPU infrastructure, including infrastructure operated by third parties.

## 2. Threat model

A workload may contain malicious code, compromised dependencies, unsafe plugins, or accidental misconfiguration. It may attempt to access host files, credentials, other workloads, device interfaces, cloud metadata services, or unauthorized network destinations.

The platform must also account for a compromised host or provider when workloads require confidentiality from infrastructure operators.

## 3. Image and artifact validation

- Require approved image registries or documented image policies.
- Prefer immutable image digests over mutable tags.
- Scan images and dependencies according to risk.
- Verify artifact provenance or signatures where supported.
- Restrict privileged entrypoints and dangerous runtime options.
- Record the image digest used for each execution.

Scanning reduces risk but does not prove an image is safe.

## 4. Runtime restrictions

Use least-privilege containers or supported sandboxed runtimes. Avoid privileged containers, unrestricted Linux capabilities, host PID or network namespaces, arbitrary host mounts, and container-runtime socket access unless a reviewed exception requires them.

Apply CPU, memory, storage, process, and GPU resource limits.

## 5. GPU device access

Expose only the GPU devices or supported partitions assigned to the workload. Enforce allocation ownership and validate that the runtime device mapping matches the scheduler's decision.

GPU sharing must use a supported configuration with documented isolation characteristics. Do not assume that device visibility or memory quotas alone provide complete hardware isolation.

## 6. Network restrictions

Use default-deny network policies where supported. Allow only necessary service access and data destinations.

Restrict access to cloud metadata endpoints, internal administration APIs, provider-agent interfaces, and unrelated tenant networks. Apply explicit egress policy to reduce data exfiltration risk.

## 7. Secrets and identity

Inject only workload-specific credentials with narrow permissions and limited lifetimes. Avoid embedding secrets in images, source repositories, command-line arguments, or broadly accessible environment dumps.

Revoke temporary credentials when the workload ends or its execution identity is compromised.

## 8. Storage isolation

Use scoped mounts and object-storage permissions. Separate temporary storage between workloads, enforce access controls on checkpoints and outputs, and apply retention and deletion policies.

Do not assume that deleting a container automatically erases every host-level copy or external artifact.

## 9. Resource and abuse controls

Apply quotas, rate limits, process limits, and spending controls. Detect attempts to evade resource accounting or interfere with other workloads.

## 10. Runtime monitoring

Monitor suspicious process behavior, unexpected network connections, privilege violations, resource abuse, and runtime configuration changes. Collect security evidence without unnecessarily capturing confidential application data.

## 11. Teardown

Stop execution, revoke credentials, release GPU allocations, detach temporary resources, and clean up ephemeral artifacts. Confirm the old allocation has relinquished ownership before assigning resources to another workload.

## 12. Stronger isolation requirements

Workloads requiring protection from a malicious host may need confidential computing, dedicated hardware, verified attestation, or other specifically supported mechanisms. If the platform cannot meet the requirement, reject the workload or require an explicitly approved alternative.

## 13. Testing

Test escape paths, unauthorized device access, host-mount attempts, metadata access, network isolation, secret exposure, cross-workload access, and cleanup after abnormal termination.