# STRIDE Threat Analysis

## 1. Purpose

Apply STRIDE—Spoofing, Tampering, Repudiation, Information Disclosure, Denial of Service, and Elevation of Privilege—to identify threats in DGCM's control plane, provider boundary, workload execution environment, and data flows.

This document is a working threat register. Teams must update it as actual service interfaces and deployment controls evolve.

## 2. Assets and trust boundaries

Key assets include tenant data and checkpoints, identity tokens, GPU capacity reservations, provider-agent credentials, marketplace bids, scheduler decisions, billing records, cryptographic keys, and audit logs.

Important boundaries include:

- Internet clients to API gateway.
- API gateway to internal services.
- Control plane to provider agents and GPU nodes.
- Tenant workloads to host kernel and device runtime.
- Tenant identity to shared databases and object storage.
- CI/CD to registries and production environments.
- Platform services to third-party providers.

## 3. STRIDE register

| Category | Example threat | Primary controls |
|---|---|---|
| Spoofing | Attacker impersonates a tenant, provider, or agent | Strong authentication, scoped identity, token validation, certificate rotation |
| Tampering | Client changes workload ownership or placement data | Server-side authorization, immutable audit events, schema validation, integrity checks |
| Repudiation | Provider disputes reported GPU usage or workload termination | Correlated audit records, signed measurements where available, consistent timestamps |
| Information Disclosure | Tenant reads another tenant's checkpoint | Tenant-scoped authorization, storage policies, encryption, access auditing |
| Denial of Service | Tenant exhausts GPUs, API capacity, or queue partitions | Quotas, admission control, rate limits, backpressure, isolation |
| Elevation of Privilege | Container escapes to host or service account gains admin access | Least privilege, runtime hardening, admission policy, restricted credentials |

## 4. Additional domain threats

### Marketplace

- Fake capacity listings and manipulated bids.
- Replay of bid submissions or settlement events.
- Unauthorized price or provider-status changes.

Controls: idempotency keys, authenticated actor identity, server-calculated prices, durable event records, and reviewable settlement evidence.

### Scheduler and capacity

- Duplicate GPU allocation.
- Stale events releasing current resources.
- Forged telemetry or placement results.

Controls: durable reservations, placement generations, reconciliation, validated state transitions, and idempotent consumers.

### Checkpoints and artifacts

- Unauthorized export, restore, or substitution.
- Malicious serialized artifacts.
- Exposure through temporary storage.

Controls: tenant-scoped access, integrity validation, restricted deserialization, short-lived access, and cleanup.

### Provider boundary

- Agent compromise, fabricated health reports, host inspection, and runtime modification.

Controls: scoped identities, signed updates, telemetry validation, trust tiers, workload isolation, and quarantine.

## 5. Risk prioritization

Rate each threat by likelihood, impact, exploitability, exposure, and detectability. Record the risk owner, mitigation, residual risk, evidence, and review date. Do not treat an unimplemented planned control as an existing mitigation.

## 6. Verification

For each high-risk threat, define a test or review that demonstrates the relevant control. Examples include cross-tenant authorization tests, replay tests, image-signature enforcement tests, duplicate-allocation concurrency tests, and incident tabletop exercises.

## 7. Maintenance

Review the threat model when adding a service, changing a trust boundary, introducing a new GPU runtime, adding a provider integration, changing data flows, or responding to a significant incident.