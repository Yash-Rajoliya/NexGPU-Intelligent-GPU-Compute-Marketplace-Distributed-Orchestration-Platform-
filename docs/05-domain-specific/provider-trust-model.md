# Provider Trust Model

## 1. Purpose

Establish how provider identity, infrastructure posture, operational behavior, and risk affect marketplace eligibility.

Trust is an evidence-based and continuously evaluated property, not a permanent label granted at registration.

## 2. Trust dimensions

- **Identity trust:** Confidence that the provider is the registered party.
- **Infrastructure trust:** Confidence in node identity, configuration, and resource ownership.
- **Operational trust:** Reliability of health reporting, uptime, and incident response.
- **Isolation trust:** Evidence that tenant workloads are appropriately isolated.
- **Commercial trust:** Compliance with pricing, billing, and contractual obligations.
- **Data-handling trust:** Compliance with workload data, checkpoint, and deletion requirements.
- **Attestation trust:** Where supported, validation of hardware or software attestation evidence.

Not every provider or hardware platform can offer the same assurance. The marketplace must state which checks were performed rather than imply universal hardware attestation.

## 3. Trust levels

A configurable policy may define levels such as:

| Level | Example eligibility |
|---|---|
| `UNVERIFIED` | No production listings |
| `BASIC_VERIFIED` | Restricted capacity and eligible workload classes |
| `VERIFIED` | Standard marketplace eligibility |
| `ENHANCED_ASSURANCE` | Workloads requiring additional documented controls |

These are policy categories, not proof that a provider is inherently safe. Eligibility must be determined against each workload's requirements.

## 4. Trust evidence

Evidence may include organization verification, agent authentication, inventory consistency, software version checks, security configuration, historical reliability, incident history, and platform-specific attestation.

Each evidence record should include:

- Evidence type and subject
- Issuer or collection mechanism
- Observation time and expiration
- Verification result and reason
- Applicable policy version
- Integrity-protected reference to supporting evidence

Sensitive evidence must be access-controlled and retained only as long as justified by security, contractual, and legal requirements.

## 5. Trust evaluation

For a proposed allocation:

1. Determine the workload's minimum trust requirements.
2. Retrieve current provider and infrastructure evidence.
3. Reject expired, missing, or contradictory mandatory evidence.
4. Apply hard eligibility rules.
5. Evaluate additional risk signals.
6. Record the decision and its policy version.
7. Re-evaluate when evidence expires or risk changes.

A numeric score may assist ranking but must not override a failed mandatory control.

## 6. Risk signals

Examples include unexplained inventory changes, repeated node failures, inconsistent GPU telemetry, suspicious agent behavior, unapproved software changes, unusual usage patterns, and unresolved security incidents.

A risk signal should lead to a defined action: alert, enhanced verification, reduced capacity, quarantine, suspension, or operator review. Avoid automatic irreversible penalties based on one unreliable signal.

## 7. Trust and placement

Trust is a hard constraint when required by the workload or policy. After all mandatory constraints pass, trust evidence may be used as a tie-breaker or ranking factor alongside cost, latency, performance, and reliability.

## 8. Compromise response

When a provider or agent is suspected of compromise:

- Restrict new allocations as appropriate.
- Revoke affected credentials.
- Quarantine implicated resources.
- Preserve audit and incident evidence.
- Assess running workloads and exposed data.
- Notify affected parties according to policy.
- Restore eligibility only after documented remediation and review.

## 9. Limitations

Provider trust does not automatically establish tenant workload safety, hardware confidentiality, or isolation correctness. Workload sandboxing, network controls, secrets management, image validation, and runtime enforcement remain independent requirements.