# Threat Model

## 1. Purpose

Identify security threats to the GPU marketplace and define the controls and verification activities needed to reduce risk.

The threat model must evolve when the architecture, workload execution model, provider trust assumptions, or data flows change.

## 2. Assets

Protect:
- Tenant identity and authorization data
- Provider identity, agent credentials, and infrastructure metadata
- Workload images, inputs, outputs, and checkpoints
- GPU allocation and scheduler state
- Marketplace listings, bids, auction results, and price snapshots
- Usage records, invoices, and settlement ledger
- Signing keys, API credentials, and encryption keys
- Operational telemetry, audit events, and incident evidence

## 3. Trust boundaries

Model interactions between:
- Internet clients and the API gateway
- Tenants and other tenants
- Tenant workloads and host operating systems
- Provider-controlled nodes and platform services
- Internal microservices and event brokers
- Prediction pipelines and decision-making services
- Operators and production infrastructure
- Regional control planes and external storage systems

## 4. Threat categories

Use STRIDE or another documented threat classification method to evaluate:

| Category | Example threat |
|---|---|
| Spoofing | Forged tenant identity or provider-agent identity |
| Tampering | Modified workload specification, price, or inventory event |
| Repudiation | Denial of a bid, administrative action, or settlement change |
| Information disclosure | Cross-tenant checkpoint or secret access |
| Denial of service | API flooding, queue exhaustion, or resource hoarding |
| Elevation of privilege | Unauthorized access to host, cluster, or administrative APIs |

Additional domain-specific risks include fraudulent capacity reports, double allocation, auction manipulation, false usage metering, and unsafe recovery of compromised workloads.

## 5. Adversary assumptions

Consider malicious tenants, compromised provider nodes, stolen credentials, vulnerable dependencies, misconfigured cloud resources, compromised service identities, insider misuse, and network attackers.

Do not assume that a provider-reported inventory or health signal is inherently trustworthy.

## 6. Risk assessment

For each threat, record:
- Affected asset and trust boundary
- Attack preconditions and plausible attack path
- Confidentiality, integrity, and availability impact
- Likelihood and severity
- Existing preventive and detective controls
- Residual risk and remediation owner
- Validation method and review date

Use a consistent, documented risk scale. Do not assign a low risk solely because a control is planned.

## 7. Key mitigations

- Strong authentication and resource-scoped authorization
- Immutable workload image references and runtime restrictions
- Tenant-scoped storage and network access
- Provider verification and agent credential revocation
- Atomic allocation, durable state transitions, and idempotency
- Auditable pricing and financial settlement
- Rate limits, quotas, backpressure, and abuse detection
- Monitoring, quarantine, incident response, and recovery testing

## 8. High-risk scenarios

Explicitly assess:
- A provider agent falsely reporting GPU inventory
- Two workloads claiming the same device
- A tenant escaping its workload isolation boundary
- A compromised provider reading checkpoint data
- An operator modifying auction or billing state
- Duplicate or forged events creating incorrect charges
- A stale regional controller allocating already committed capacity
- A malicious image accessing host credentials or cloud metadata

## 9. Verification plan

Map each material threat to one or more verification activities: unit tests, integration tests, penetration tests, configuration reviews, fault injection, or operational exercises.

Record the evidence and any residual risk for threats that cannot be fully mitigated.

## 10. Review triggers

Revisit the threat model when introducing new runtimes, GPU-sharing modes, providers, regions, external integrations, privileged APIs, data flows, or materially different trust assumptions.