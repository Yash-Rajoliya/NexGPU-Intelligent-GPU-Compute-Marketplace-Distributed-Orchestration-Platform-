
# Actors and Use Cases

## 1. Human Actors

### Tenant / Workload Owner

Owns or submits workloads and consumes GPU capacity.

Typical actions:
- Create and manage workloads.
- Specify GPU, memory, runtime, region, budget, and deadline constraints.
- Browse marketplace listings.
- Submit bids or reservations where supported.
- Inspect workload status, logs, and usage.
- Cancel workloads and review invoices.

### GPU Provider

Contributes GPU resources to the marketplace.

Typical actions:
- Register a provider account.
- Enroll clusters and nodes.
- Install and configure the provider agent.
- Publish eligible capacity and pricing.
- Monitor node health, GPU inventory, and utilization.
- Review earnings and settlement records.
- Withdraw or drain capacity according to policy.

### Platform Operator

Operates the shared platform and responds to incidents.

Typical actions:
- Inspect platform and service health.
- Review scheduling decisions and capacity anomalies.
- Investigate failed workloads and provider incidents.
- Manage approved administrative actions.
- Review audit records and security alerts.
- Coordinate incident response and recovery.

### Finance or Support Operator

A role that may be separated from general platform administration.

Typical actions:
- Review billing discrepancies.
- Inspect usage and settlement evidence.
- Process authorized adjustments or disputes.
- Export permitted financial reports.

Access must be explicitly granted and audited.

## 2. System Actors

- **Provider agent:** reports inventory, health, and supported execution information from provider environments.
- **Kubernetes runtime:** executes supported workloads in Kubernetes-managed environments.
- **Ray integration:** connects supported distributed workloads to Ray-based execution environments.
- **Event broker:** transports asynchronous domain events.
- **Object storage:** stores supported artifacts, logs, or checkpoint data.
- **Identity provider:** may provide external identity federation when configured.
- **Monitoring systems:** receive metrics, logs, traces, and alerts.

These actors are integration dependencies, not necessarily human users.

## 3. Principal Use Cases

| Use case | Primary actor | Expected result |
|---|---|---|
| Register provider | GPU Provider | Provider identity and enrollment state recorded |
| Enroll cluster | GPU Provider | Cluster and node metadata registered |
| Report GPU inventory | Provider agent | Capacity state updated with freshness metadata |
| Discover capacity | Tenant | Eligible capacity options returned |
| Submit workload | Tenant | Request validated and workload record created |
| Admit workload | Platform services | Policy, quota, and compatibility checks evaluated |
| Allocate resources | Scheduler | Eligible resources reserved using concurrency-safe semantics |
| Execute workload | Runtime integration | Workload starts and reports lifecycle state |
| Recover workload | Operator or recovery controller | Eligible workload resumed or marked unrecoverable |
| Meter usage | Platform services | Usage records produced with provenance |
| Settle charges | Billing workflow | Charges and adjustments recorded for reconciliation |
| Investigate incident | Platform Operator | Evidence and relevant state transitions available |

## 4. Authorization Principles

1. Users may access only resources authorized for their identity and tenant.
2. Provider users may administer only authorized provider resources.
3. Platform-wide operations require specific privileged permissions.
4. Financial adjustments and security-sensitive actions require audit records.
5. Service identities receive narrowly scoped permissions.
6. External integrations must not be trusted solely because they supply a user or tenant identifier in a request header.

## 5. Use-Case Boundaries

A successful API response does not by itself prove that a workload has started or completed. The platform must distinguish request acceptance, admission, reservation, runtime execution, and terminal completion.

Similarly, a provider's reported capacity does not automatically prove that capacity is healthy, available, exclusive, or suitable for every workload.
