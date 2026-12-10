# Untrusted Provider Security

## 1. Purpose

Define security controls for executing tenant workloads on infrastructure operated by third-party or otherwise untrusted providers.

The platform must assume that a provider may be misconfigured, compromised, or capable of observing host-level activity. The appropriate controls depend on the workload's confidentiality and integrity requirements.

## 2. Threat assumptions

Potential risks include:
- Provider access to host memory or storage
- Tampered GPU inventory or health reports
- Compromised provider agents
- Malicious or altered runtime images
- Access to workload data, logs, checkpoints, or secrets
- Traffic interception or metadata disclosure
- Resource theft or unauthorized co-tenancy
- False usage reports or manipulated performance metrics
- Deliberate workload interruption

## 3. Provider eligibility

Verify provider identity, agent enrollment, infrastructure configuration, and required evidence before publishing capacity. Reassess eligibility as evidence expires or new risk signals appear.

Attestation may strengthen assurance where supported, but must not be claimed if the hardware and software stack do not provide verifiable evidence.

## 4. Credential protection

Use unique, revocable, provider-scoped credentials. Separate provider-agent credentials from tenant workload credentials and platform administration credentials.

Avoid long-lived credentials embedded in images or stored in plain text. Rotate compromised credentials and audit sensitive operations.

## 5. Workload isolation

Apply least privilege, image validation, restricted host access, network segmentation, scoped storage permissions, and runtime sandboxing. For high-confidentiality workloads, require an explicitly supported stronger isolation profile or prohibit execution on providers that cannot meet the requirement.

## 6. Data protection

Encrypt data in transit and at rest. Use short-lived object-access grants, tenant-specific authorization, and restricted checkpoint access. Encryption at rest does not prevent a provider with access to plaintext during execution from observing workload data.

## 7. Integrity controls

Use immutable image digests, authenticated telemetry, inventory reconciliation, signed artifacts where supported, and integrity verification for checkpoints and outputs.

Treat provider-reported metrics as observations that may require corroboration, not as unquestionable proof.

## 8. Usage verification

Reconcile provider usage reports with scheduler allocations and runtime evidence. Define a dispute process for missing or inconsistent usage data. Avoid financial penalties based solely on an unvalidated anomaly.

## 9. Network controls

Restrict workload egress, block access to cloud metadata services unless explicitly needed, and prevent access to control-plane administration endpoints. Use authenticated and encrypted communication for provider-agent traffic.

## 10. Detection and response

Monitor agent anomalies, unexpected resource changes, suspicious network traffic, repeated inventory conflicts, and security-policy violations.

When compromise is suspected, restrict new allocations, quarantine affected capacity, revoke credentials, preserve evidence, and assess running workloads and exposed data.

## 11. Tenant transparency

Expose the provider's applicable trust level, supported isolation profile, and material limitations. Do not imply that ordinary containers or provider verification guarantee protection from a malicious host.

## 12. Governance

Maintain documented risk acceptance, provider suspension, appeal, and reinstatement processes. High-risk exceptions require explicit authorization and an auditable justification.