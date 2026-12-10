# Data Encryption

## 1. Purpose

Define encryption requirements for tenant data, platform records, workload artifacts, telemetry, checkpoints, and communications throughout their lifecycle.

## 2. Data classification

At minimum, classify data as:

- **Public:** approved for public release.
- **Internal:** operational information not intended for public access.
- **Confidential:** tenant workload metadata, usage records, billing details, and non-public provider information.
- **Restricted:** credentials, cryptographic key material, sensitive checkpoint contents, and high-impact security records.

Apply controls according to the highest applicable classification.

## 3. Encryption in transit

- Use TLS for public APIs and administrative interfaces.
- Use TLS or mutually authenticated TLS for service-to-service communication where supported by the trust model.
- Protect Kafka, database, cache, object-storage, and telemetry connections using their supported secure transport modes.
- Verify certificates and hostnames; do not disable certificate validation in production.
- Define certificate issuance, renewal, revocation, and expiration alerting.
- Use short-lived service credentials and identities where practical.

Internal network placement alone is not sufficient evidence that a connection is trusted.

## 4. Encryption at rest

Encrypt supported storage systems, including:

- PostgreSQL volumes and backups.
- Object storage containing checkpoints and artifacts.
- Persistent volumes used by platform services.
- Kafka storage and retained event data where supported.
- Redis persistence and backups, if enabled.
- Log and telemetry storage.
- Provider-side disks holding tenant data.

Use managed encryption facilities where appropriate. Document which layer performs encryption and who controls the relevant keys.

## 5. Application-level encryption

Consider envelope encryption for highly sensitive objects or fields. Application-level encryption may be necessary when database administrators or storage operators must not be able to read particular content.

The application must authenticate ciphertext and bind encrypted objects to their tenant, object type, and version where feasible. Encryption must not replace authorization checks.

## 6. Checkpoints and temporary data

Checkpoint objects may contain model weights, optimizer state, input data, or memory-derived information. Treat them as tenant-confidential by default.

- Encrypt checkpoints before durable storage.
- Authorize checkpoint reads and restores against tenant ownership and workload permissions.
- Use short-lived, narrowly scoped upload/download access.
- Encrypt temporary staging data where the storage environment supports it.
- Remove temporary files after success, failure, or expiration.
- Ensure backups and replicas inherit the required protections.

## 7. Key separation

Use distinct key scopes for different environments and, where justified, different tenants or data classes. Separate key administration from routine workload execution.

Never place encryption keys in source code, container images, repository configuration, logs, or ordinary workload environment variables unless the environment is a controlled short-lived delivery mechanism backed by an approved secret system.

## 8. Limitations

Encryption at rest does not protect data from an authorized process that can decrypt it, a compromised host with access to plaintext, or a malicious provider controlling the execution environment. Stronger threat models may require confidential computing, customer-managed keys, client-side encryption, or not running sensitive workloads on untrusted providers.

## 9. Validation criteria

- Production storage encryption is configured and verified.
- Transport connections validate certificates.
- Checkpoint access is tenant-authorized.
- Keys are not exposed in logs or build artifacts.
- Backup restoration preserves encryption and access controls.
- Key rotation and revocation procedures are tested.