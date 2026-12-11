
# Secrets Operations

## 1. Purpose

Protect credentials used by DGCM services, operators, provider agents, databases, brokers, and external integrations.

## 2. Secret Handling Rules

- Store secrets in an approved secrets manager or controlled secret store.
- Never commit secrets to Git, container images, logs, issue trackers, or build artifacts.
- Use separate credentials per environment and service identity.
- Grant the minimum access needed for each secret.
- Prefer short-lived credentials and workload identity where supported.
- Do not share personal credentials between operators.
- Mask secret values in command output and diagnostic reports.

## 3. Secret Lifecycle

1. Request a secret with a documented owner and purpose.
2. Approve access according to the sensitivity of the secret.
3. Generate it through an approved mechanism.
4. Store it securely and grant access to authorized workloads.
5. Verify successful retrieval without exposing the value.
6. Monitor usage and access failures.
7. Rotate it on schedule and after suspected exposure or role changes.
8. Revoke obsolete credentials and confirm dependent services no longer use them.

## 4. Rotation Procedure

- Identify all consumers and the expected rotation method.
- Prefer overlapping old and new credentials where the dependency supports safe rotation.
- Update the secret store.
- Roll or refresh consumers according to the platform's supported mechanism.
- Validate authentication and normal service behavior.
- Revoke the old credential only after successful migration.
- Record the rotation result without recording the secret itself.

## 5. Suspected Exposure

Treat a suspected leak as a security incident. Restrict access, revoke or rotate affected credentials, assess audit records, identify dependent systems, and escalate to the security owner. Preserve relevant evidence without copying the exposed secret into incident notes.

## 6. Kubernetes Considerations

Kubernetes Secret objects are not automatically safe merely because they are called secrets. Restrict API access, enable appropriate encryption at rest, use controlled secret synchronization, and prevent secret values from appearing in manifests, Helm values committed to Git, or rendered deployment logs.

## 7. Verification Checklist

- [ ] Secret has a named owner and purpose.
- [ ] Access is limited to required identities.
- [ ] Secret is absent from source control and images.
- [ ] Rotation and revocation procedures are known.
- [ ] Audit events are available.
- [ ] Dependent services have been tested after rotation.
