
# Environment Management

## 1. Purpose

Define how DGCM development, staging, and production environments are provisioned, accessed, and kept separate.

## 2. Environment Responsibilities

| Environment | Intended use | Data and access rules |
|---|---|---|
| Development | Local development and rapid iteration | Synthetic data; restricted developer access |
| Test/CI | Automated tests and ephemeral validation | Disposable data and credentials |
| Staging | Production-like integration and release validation | Non-production credentials; controlled test workloads |
| Production | Live tenant and provider workloads | Least privilege, approved changes, audited access |

Environment names and the number of environments may differ by deployment.

## 3. Isolation Requirements

- Separate production and non-production accounts, projects, clusters, or equivalent trust boundaries where practical.
- Do not copy production secrets into lower environments.
- Use synthetic or explicitly approved sanitized datasets for testing.
- Keep network access, service identities, storage, and encryption keys environment-specific.
- Restrict production access to authorized operational roles.
- Prevent CI jobs from receiving production credentials unless explicitly required and approved.

## 4. Provisioning

1. Define infrastructure through version-controlled IaC.
2. Review infrastructure changes before application.
3. Apply changes through an approved pipeline or controlled operator workflow.
4. Verify cluster, network, database, messaging, and storage readiness.
5. Deploy platform dependencies and required policies.
6. Run smoke tests and access-control checks.
7. Record environment version, configuration revision, and provisioning outcome.

## 5. Drift Management

Compare deployed resources with declared configuration. Investigate manual changes, unmanaged resources, policy deviations, and unexpected permission grants. Do not blindly overwrite emergency changes before understanding their purpose and impact.

## 6. Access and Audit

Use individual identities, short-lived credentials where supported, and least-privilege roles. Record privileged operations. Review access periodically and after role changes or offboarding.

## 7. Decommissioning

Before removing an environment, confirm ownership, workload shutdown, required data retention, backups, dependency removal, DNS/network cleanup, and credential revocation. Obtain approval before deleting persistent production data.

## 8. Completion Criteria

An environment is operational when its declared resources are present, security boundaries are verified, observability is active, recovery requirements are documented, and an owner accepts responsibility.
