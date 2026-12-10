
# Terminology

| Term | Definition |
|---|---|
| Tenant | An organization or principal grouping that owns workloads and consumes platform resources |
| Workload | A requested unit of GPU-backed computation with defined inputs, resource requirements, and lifecycle |
| Provider | An entity contributing compute capacity |
| Provider agent | Software operating in a provider environment that reports inventory, health, or supported operational state |
| Cluster | A group of compute nodes managed as a scheduling or execution unit |
| Node | A machine that provides CPU, memory, GPU, storage, and network resources |
| GPU | A graphics processing unit or supported accelerator exposed as a schedulable resource |
| GPU inventory | Reported accelerator identities, types, counts, capabilities, and health information |
| Capacity | Resources considered eligible for allocation under current state and policy |
| Capacity snapshot | A time-bounded view of reported or calculated resource availability |
| Stale capacity | Capacity data older than the configured freshness threshold |
| Marketplace listing | An offer describing eligible resources and applicable commercial terms |
| Bid | A request or offer participating in a defined market allocation mechanism |
| Reservation | A durable claim on specified capacity for a defined period or workload |
| Admission control | Validation of a workload against policy, quota, compatibility, and resource constraints |
| Placement | The selection of resources on which a workload may execute |
| Scheduler | A component that evaluates placement candidates and coordinates resource allocation |
| Gang scheduling | Coordinated scheduling in which a group of related tasks must satisfy a collective placement condition |
| Fair share | A policy for distributing resources among tenants, groups, or workloads |
| Bin packing | Assigning workloads to resources to improve a defined utilization or fragmentation objective |
| Spot compute | Capacity offered under interruption-prone terms |
| Reserved compute | Capacity committed according to an explicit reservation contract |
| Preemption | Deliberately interrupting an eligible workload to reclaim resources under policy |
| Checkpoint | A saved representation of supported workload state |
| Resume | Restarting or continuing a workload from a compatible checkpoint |
| Migration | Moving eligible workload execution or state to another execution environment |
| Runtime integration | An adapter between platform decisions and an execution system such as Kubernetes or Ray |
| Control plane | Services that manage identity, policy, inventory, placement, and lifecycle decisions |
| Data plane | Systems that execute workloads and carry workload data or runtime traffic |
| Domain event | A record describing a meaningful state change in a domain |
| Idempotency | A property whereby repeating an operation with the same defined identity does not create unintended duplicate effects |
| Transactional outbox | A pattern that stores a domain change and its event-publication intent in one database transaction |
| Dead-letter queue (DLQ) | A destination for messages that cannot be processed under the configured retry policy |
| SLO | Service-level objective: a measurable reliability or performance target |
| SLI | Service-level indicator: a measurement used to evaluate service behavior |
| SLA | Service-level agreement: a commitment defined by an applicable agreement |
| RPO | Recovery point objective: the acceptable amount of data loss measured in time |
| RTO | Recovery time objective: the target time to restore a service or capability |
| Metering | Collection and normalization of resource usage measurements |
| Settlement | The process of reconciling amounts owed between relevant parties |
| Provenance | Information identifying the origin and processing history of a record |
| Tenant isolation | Controls preventing unauthorized cross-tenant access or interference |
| Provider isolation | Controls separating providers and their resources from one another |
| Workload isolation | Controls limiting a workload's access to hosts, other workloads, and platform resources |

## Naming Conventions

- Use **workload ID**, **tenant ID**, **provider ID**, **cluster ID**, and **node ID** consistently in APIs and events.
- Distinguish reported inventory from verified inventory and eligible capacity.
- Distinguish workload acceptance from admission, reservation, execution, and completion.
- Distinguish a checkpoint request from a successfully persisted checkpoint.
- Distinguish metered usage from a finalized charge and a settled payment.
- Use UTC timestamps for persisted event times unless a contract explicitly specifies another representation.
