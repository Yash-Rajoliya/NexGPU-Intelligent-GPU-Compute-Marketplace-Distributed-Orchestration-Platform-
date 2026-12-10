# Malicious Provider Defense

## 1. Purpose

Define defenses against providers that intentionally misreport capacity, interfere with workloads, inspect tenant data, manipulate telemetry, or fail to deliver contracted compute resources.

## 2. Threat scenarios

Potential threats include:

- Advertising nonexistent or unavailable GPUs.
- Claiming exclusive allocation while running undisclosed workloads.
- Reporting fabricated utilization, health, or performance metrics.
- Modifying or inspecting tenant data on provider-controlled storage.
- Capturing credentials from poorly isolated workloads.
- Replaying stale agent messages.
- Deliberately interrupting workloads to manipulate billing or marketplace prices.
- Providing compromised drivers, runtimes, or images.
- Falsifying checkpoint or completion status.

## 3. Trust tiers

Classify providers based on evidence and policy, not solely on self-reported reputation. Signals may include identity verification, historical SLA performance, successful health checks, independent telemetry, hardware evidence where available, incident history, and contractual obligations.

A trust tier changes eligible workloads and required controls; it must not bypass authorization or tenant isolation.

## 4. Admission and placement

Before placement, evaluate:

- Provider and node status.
- Hardware and driver compatibility.
- Capacity freshness and consistency.
- Workload sensitivity and isolation requirements.
- Region and data residency constraints.
- Provider eligibility and policy restrictions.
- Expected interruption and recovery behavior.

Sensitive workloads should use only providers and execution modes meeting their required assurance level. If no suitable provider exists, reject or defer placement rather than silently weakening policy.

## 5. Independent verification

Where practical, reconcile provider claims with scheduler reservations, node telemetry, hardware inventory, workload runtime metrics, and tenant-observable results. Use signed measurements or attestation only where their provenance and coverage are understood.

Independent verification can increase confidence but may not eliminate provider control over the host, firmware, or physical environment.

## 6. Tenant data protections

- Encrypt data in transit and at rest.
- Use short-lived, scoped credentials.
- Avoid exposing long-lived secrets to provider-controlled workloads.
- Prefer customer-side encryption for data that the provider must not read.
- Apply checkpoint access controls and integrity verification.
- Support workload migration or termination when provider trust is revoked.

Encryption does not prevent a malicious provider from observing plaintext that must be processed on a provider-controlled host unless stronger confidential-computing protections are used.

## 7. Marketplace integrity

Detect discrepancies between advertised and observed capacity, repeated SLA violations, implausible telemetry, and abnormal interruption patterns. Apply policy-based consequences such as reduced eligibility, temporary quarantine, settlement review, or provider suspension.

Do not automatically treat every anomalous metric as fraud; hardware faults and telemetry failures require investigation.

## 8. Evidence and disputes

Preserve placement decisions, reservation history, telemetry timestamps, signed artifact identities, workload lifecycle events, usage measurements, and billing calculations. Make evidence tamper-evident and access-controlled. Define a dispute workflow that separates automated detection from final sanctions.

## 9. Recovery

On suspected malicious activity, stop new placements, assess running workloads, revoke provider credentials if warranted, protect tenant artifacts, reconcile usage and billing, and notify affected parties according to policy.

## 10. Validation criteria

- Stale or inconsistent capacity reports trigger reconciliation.
- Provider suspension prevents new placement.
- Sensitive workloads enforce assurance requirements.
- Tenant artifacts remain access-controlled during migration and recovery.
- Settlement disputes can be reconstructed from auditable evidence.
- Provider reputation signals cannot override hard security policies.