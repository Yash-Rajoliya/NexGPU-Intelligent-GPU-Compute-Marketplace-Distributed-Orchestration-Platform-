# Secrets Management

## 1. Purpose

Establish a lifecycle for credentials and sensitive configuration used by platform services, provider agents, deployment pipelines, and tenant workloads.

## 2. Secret categories

Examples include:

- Database usernames and passwords.
- Kafka and Redis credentials.
- API signing and integration tokens.
- Object-storage credentials.
- TLS private keys and certificates.
- CI/CD deployment credentials.
- Provider registration and agent enrollment tokens.
- Tenant-provided credentials required by a workload.

Secrets must be classified by owner, scope, privilege, expiration, and impact if compromised.

## 3. Approved storage and delivery

- Store production secrets in an approved secrets manager or managed secret store.
- Use workload identity or short-lived credentials where available.
- Reference secrets by identifier rather than embedding secret values in deployment manifests.
- Restrict secret retrieval to the intended service identity.
- Mount secrets as files or deliver them through a supported secure mechanism when practical.
- Prevent secrets from entering application logs, traces, error messages, crash dumps, and support bundles.
- Keep local development credentials separate from production credentials.

Kubernetes Secret objects are not, by themselves, a complete secrets-management strategy; access control, encryption at rest, auditability, and rotation must also be configured.

## 4. Least privilege

Each service receives only the credentials required for its responsibilities. For example, a billing service should not automatically receive GPU-node administration credentials, and a provider agent should not receive platform-wide database administrator access.

Tenant workloads must never inherit platform service credentials. A workload's ability to retrieve its own authorized secret must not imply access to other tenants' secrets.

## 5. Lifecycle

1. Create a secret through an approved identity and workflow.
2. Record its owner, intended consumers, permissions, and rotation policy.
3. Deliver it only to authorized consumers.
4. Monitor access and detect unusual retrieval.
5. Rotate it before expiry or after a defined security trigger.
6. Revoke it when its consumer, owner, or purpose is removed.
7. Verify that dependent services have stopped using the old credential.

## 6. CI/CD controls

- Prefer federated identity over long-lived cloud access keys.
- Scope pipeline tokens to the required repository, environment, and operation.
- Require approval for production secret access where appropriate.
- Mask secret values in pipeline output.
- Prevent untrusted pull requests from accessing deployment secrets.
- Rotate credentials after suspected runner compromise.

## 7. Emergency response

For a suspected leak, identify the secret's scope, revoke or rotate it, inspect access logs, assess data exposure, and update dependent workloads. Removing a secret from the current source tree does not remove it from historical commits, build logs, image layers, or cached artifacts.

## 8. Validation criteria

- Repository and image scans detect accidental secret exposure.
- Service identities cannot read unrelated secrets.
- Secret access produces attributable audit events.
- Rotation is tested without uncontrolled downtime.
- Revocation prevents further use.
- Incident runbooks cover secrets leaked through logs, CI, images, and tenant workloads.