
# Privacy Requirements

## 1. Objective

Define how the platform collects, uses, stores, accesses, shares, retains, and deletes personal or otherwise sensitive information.

Applicable legal obligations must be determined based on operating jurisdictions, user locations, contractual commitments, and the actual data processed.

## 2. Data Categories

The platform may process:
- Account identifiers and contact information.
- Authentication and access records.
- Tenant, provider, and organization metadata.
- Workload names, configurations, logs, and execution metadata.
- Usage, billing, invoice, and settlement records.
- IP addresses and request metadata.
- Security events and audit records.
- Artifacts or checkpoint data that may contain customer information.

Workload artifacts and logs must not be assumed to contain only non-sensitive technical data.

## 3. Requirements

- **PRI-001 (P0):** Document the purpose and ownership of each category of personal or sensitive data.
- **PRI-002 (P0):** Collect only data needed for a documented platform or legal purpose.
- **PRI-003 (P0):** Restrict data access to authorized identities and necessary operational roles.
- **PRI-004 (P0):** Prevent unauthorized disclosure of tenant data through APIs, logs, traces, analytics, and support tools.
- **PRI-005 (P0):** Define retention and deletion behavior for each data category.
- **PRI-006 (P0):** Protect personal data in transit and at rest according to its classification.
- **PRI-007 (P1):** Support approved data-access, correction, export, or deletion workflows where applicable.
- **PRI-008 (P1):** Document subprocessors and external services that may receive personal data.
- **PRI-009 (P1):** Review telemetry and diagnostic payloads for unnecessary sensitive information.
- **PRI-010 (P1):** Record and investigate suspected privacy incidents.

## 4. Logs and Observability

- Do not log passwords, access tokens, private keys, or secret values.
- Avoid recording full workload payloads when identifiers or redacted metadata are sufficient.
- Use controlled access and retention for logs that may contain user identifiers.
- Ensure trace attributes and metric labels do not expose sensitive data or create unbounded cardinality.
- Document any support workflow that permits access to customer workload data.

## 5. Retention and Deletion

Each data category must specify:
- Retention period or retention policy.
- Legal or contractual exceptions.
- Deletion trigger and responsible service.
- Backup and replica deletion behavior.
- Treatment of audit and financial records that must be retained.
- Evidence that deletion or anonymization occurred where required.

Deleting a database row does not necessarily delete replicas, object-store versions, logs, or backups. Those systems must be included in the policy.

## 6. Data Residency and Transfers

The architecture must identify where personal data, workload artifacts, checkpoints, logs, and backups are stored or processed. Cross-region replication and provider access require explicit review.

## 7. Verification

Verify privacy controls through data inventories, access reviews, retention tests, deletion tests, log inspection, and incident exercises. Legal applicability and required retention periods must be confirmed with qualified stakeholders rather than inferred from this document.
