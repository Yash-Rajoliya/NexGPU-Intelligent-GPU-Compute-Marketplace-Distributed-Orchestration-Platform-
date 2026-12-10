
# Compliance Requirements

## 1. Objective

Establish a process for identifying applicable legal, contractual, security, privacy, financial, and operational obligations and translating them into verifiable platform controls.

This document does not assert that the platform is certified, audited, or compliant with any particular regulatory framework.

## 2. Compliance Governance

- **CMP-001 (P0):** Identify applicable jurisdictions, customer commitments, data types, and service obligations before production launch.
- **CMP-002 (P0):** Assign an owner to each applicable obligation and control.
- **CMP-003 (P0):** Maintain evidence showing how each required control is implemented and verified.
- **CMP-004 (P0):** Track exceptions, remediation owners, approval status, and expiration dates.
- **CMP-005 (P1):** Review compliance scope when new regions, providers, data categories, or commercial models are introduced.

## 3. Areas for Assessment

### Privacy and personal data

Assess applicable privacy laws, data-processing roles, lawful purposes, retention, data-subject rights, international transfers, and incident-notification duties.

### Information security

Assess requirements for access control, secure configuration, vulnerability management, encryption, audit logging, incident handling, and supplier risk.

### Financial records

Assess invoice retention, usage evidence, pricing transparency, tax handling, refunds, dispute management, and provider settlement obligations.

### Cloud and infrastructure

Assess customer contracts, data residency, provider responsibilities, infrastructure security, backup requirements, and third-party service terms.

### Software supply chain

Assess source-code protection, dependency management, build integrity, artifact provenance, image scanning, and vulnerability remediation.

## 4. Evidence Requirements

Depending on applicable obligations, evidence may include:
- Approved policies and procedures.
- Architecture and data-flow diagrams.
- Access reviews and permission records.
- Vulnerability and dependency scan results.
- Change approvals and deployment records.
- Backup and restore exercise reports.
- Incident reports and remediation evidence.
- Data retention and deletion records.
- Supplier assessments and contractual records.
- Test results for isolation and authorization controls.

Evidence must be authentic, access-controlled, appropriately retained, and attributable to the control and period being assessed.

## 5. Control Mapping

Maintain a control register containing:

| Field | Description |
|---|---|
| Control ID | Stable internal identifier |
| Obligation | Law, contract, policy, or standard reference |
| Scope | Systems, regions, data, and users covered |
| Owner | Accountable role |
| Implementation | Technical or procedural control |
| Evidence | Test, record, configuration, or report |
| Status | Planned, implemented, verified, exception, or not applicable |
| Review date | Next required review |
| Exception | Rationale, approver, and expiration where applicable |

## 6. Shared Responsibility

Responsibilities may be distributed among the platform operator, cloud or infrastructure providers, GPU providers, tenants, and subprocessors. The allocation must be documented contractually and operationally.

Using a cloud provider or managed service does not automatically satisfy the platform's own obligations.

## 7. Verification and Claims

Controls must be tested and reviewed by appropriate owners. External compliance claims require the relevant evidence, approvals, and assessment process. Documentation alone does not establish legal compliance or certification.
