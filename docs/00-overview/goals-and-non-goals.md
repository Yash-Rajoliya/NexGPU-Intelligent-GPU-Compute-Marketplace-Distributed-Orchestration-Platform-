
# Goals and Non-Goals

## 1. Goals

### G1. Unified GPU discovery

Represent provider capacity consistently, including accelerator type, count, memory, topology, region, health, availability, and applicable constraints.

### G2. Workload lifecycle management

Support workload submission, validation, admission, queuing, placement, execution tracking, cancellation, failure handling, and terminal-state reporting.

### G3. Marketplace capabilities

Expose eligible capacity through listings and support defined pricing, bidding, reservation, allocation, and settlement policies.

### G4. Correct scheduling

Select eligible resources using workload requirements, capacity state, quotas, policy constraints, price, locality, and scheduling priorities.

### G5. Provider integration

Use a provider-side agent and documented integration contracts to report inventory, health, and execution-related information.

### G6. Recovery support

Provide checkpoint and recovery workflows for compatible workloads where the execution framework and workload support the required semantics.

### G7. Auditable billing

Record metered usage and financial adjustments so charges can be reconciled with workload, provider, pricing, and execution records.

### G8. Secure multi-tenancy

Enforce authentication, authorization, tenant boundaries, workload isolation, secret protection, and auditable privileged operations.

### G9. Operational visibility

Expose health, metrics, logs, traces, scheduling decisions, resource usage, and incident information to authorized users.

### G10. Capacity forecasting

Provide a prediction service that can estimate demand, capacity, or pricing signals using documented data quality and evaluation methods.

## 2. Non-Goals

The following are not assumed to be guaranteed by the initial platform design:

- Manufacturing or physically operating GPU hardware.
- Guaranteeing that every provider-reported GPU is genuine or performant without independent verification.
- Supporting every GPU model, driver, accelerator runtime, or distributed training framework.
- Transparent live migration of arbitrary processes between incompatible GPUs or hosts.
- Checkpointing workloads that have no compatible checkpoint mechanism.
- Guaranteeing zero data loss or zero downtime under all failures.
- Providing unrestricted root access to tenant workloads.
- Automatically resolving every pricing, auction, or provider dispute without policy and audit mechanisms.
- Treating predictions as guaranteed future demand, capacity, or market prices.
- Replacing cloud-provider control planes or Kubernetes itself.
- Claiming compliance certification merely because controls are documented.
- Claiming production readiness solely from generated design documents.

## 3. Conditional Capabilities

The following depend on explicit compatibility and policy checks:

| Capability | Conditions |
|---|---|
| Checkpoint and resume | Workload/framework support, compatible storage, and sufficient destination resources |
| Live migration | Runtime support, state-transfer feasibility, network compatibility, and policy approval |
| Gang scheduling | Atomic or coordinated reservation semantics and rollback on partial failure |
| Spot preemption | Published policy, interruption handling, and workload eligibility |
| Multi-region failover | Replicated state, compatible capacity, network reachability, and recovery procedures |
| Automated settlement | Trusted metering inputs, pricing versioning, and reconciliation rules |

## 4. Prioritization

Initial implementation should prioritize identity, provider enrollment, capacity correctness, workload lifecycle management, safe scheduling, auditability, and operational visibility. Advanced auctions, predictive optimization, cross-region execution, and live migration should be introduced only when their prerequisites can be validated.
