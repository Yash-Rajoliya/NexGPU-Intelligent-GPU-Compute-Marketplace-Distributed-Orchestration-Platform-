# Key Management

## 1. Purpose

Define governance for cryptographic keys used for encryption, signing, authentication, and artifact verification.

## 2. Key classes

Manage the following key classes separately where applicable:

- Data-encryption keys (DEKs).
- Key-encryption keys (KEKs).
- API token-signing keys.
- TLS private keys.
- Artifact and container-signing keys.
- Workload or agent identity keys.
- Backup-encryption keys.

A key's purpose must be explicit. Do not reuse a signing key for data encryption or use one key across unrelated environments without a documented risk decision.

## 3. Key custody

- Prefer a managed KMS or HSM-backed service for high-impact keys.
- Restrict key administration to designated identities.
- Separate key administrators from routine application operators where feasible.
- Require strong authentication and auditable approval for sensitive key operations.
- Never export private key material unless an approved design explicitly requires it.
- Restrict production key access from developer workstations and untrusted CI jobs.

## 4. Envelope encryption

For data requiring application-managed encryption, generate a DEK for the data object or defined data scope and protect it with a KEK. Store the encrypted DEK alongside the ciphertext, not the plaintext DEK.

Record key identifiers and encryption metadata required for decryption. Do not log keys, plaintext DEKs, or sensitive plaintext while performing encryption operations.

## 5. Rotation

Define rotation intervals according to key purpose, exposure risk, regulatory requirements, and KMS capabilities. Rotation procedures must specify:

- How a new key version is created.
- How new data begins using the new version.
- Whether existing ciphertext must be re-encrypted.
- How old versions remain available for authorized decryption.
- How rollback works.
- When the old key can be disabled or destroyed.

Signing-key rotation must include a controlled overlap or key-discovery mechanism so legitimate tokens or artifacts are not rejected unexpectedly.

## 6. Revocation and compromise

Treat suspected compromise as an incident. Immediately restrict use of the affected key, assess impacted data and signatures, rotate dependent credentials, and investigate access logs.

Destroying an encryption key may make data unrecoverable. Key destruction must follow retention and legal-hold requirements and require explicit authorization.

## 7. Recovery and availability

Document KMS regional dependencies, recovery paths, quotas, and failure behavior. Applications must fail closed for security-sensitive operations when key validity cannot be established. Availability-sensitive systems may use approved cached key material only with explicit expiry and compromise-handling rules.

## 8. Audit

Record key creation, rotation, policy changes, decryption authorization failures, export attempts, disablement, and destruction. Audit events must identify the actor, key identifier, operation, timestamp, and result without disclosing secret material.

## 9. Validation criteria

- Key roles and permissions are reviewed.
- Rotation and revocation are tested.
- Backups can be restored with approved key access.
- Signing-key rollover is tested.
- Key destruction is protected against accidental execution.
- Logs contain key identifiers but never raw key material.