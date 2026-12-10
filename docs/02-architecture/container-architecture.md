
# Container Architecture

## 1. Purpose

Describe the deployable application containers and supporting infrastructure of the Dynamic GPU Cluster & AI Compute Marketplace.

A container in this document means a deployable application or infrastructure unit, not necessarily a Docker container. Actual packaging and runtime settings are defined by deployment manifests and release configuration.

## 2. User-Facing Applications

### Web console

The tenant-facing React and TypeScript application supports workload submission, status inspection, marketplace discovery, bids or reservations, usage, billing, and account settings.

### Provider console

The provider-facing application supports registration, cluster and node inventory, GPU availability, pricing configuration, health, and earnings views.

### Operator console

The operator-facing application supports regional status, incidents, scheduler diagnostics, audits, and privileged operational workflows.

These clients use the public API boundary and must not contain privileged server credentials.

## 3. API and Identity Containers

### API gateway

Responsibilities:
- Route approved public API requests.
- Apply request-size and rate limits.
- Establish correlation identifiers.
- Integrate with authentication and authorization policy.
- Enforce transport and ingress requirements.

The gateway is not the sole authorization boundary. Domain services must validate trusted identity context and enforce domain-level permissions.

### Identity service

Owns user, provider identity, role, permission, and token-related domain behavior. It must define account lifecycle, credential handling, and revocation semantics.

## 4. Domain Service Containers

| Container | Primary responsibility |
|---|---|
| Workload service | Workload validation, metadata, lifecycle |
| Marketplace service | Offers, bids, pricing, and marketplace workflows |
| Capacity service | Inventory, capacity reports, health, freshness |
| Scheduler service | Candidate evaluation, placement, reservation coordination |
| Checkpoint service | Checkpoint metadata and recovery workflows |
| Billing service | Usage, charges, invoices, reconciliation |
| Prediction service | Forecasting and model evaluation |

Each service owns its persistence contract and exposes documented APIs or events. Avoid cross-service writes to another service's private tables.

## 5. Runtime Containers

- **Provider agent:** node-side inventory reporting and approved operational actions.
- **Kubernetes scheduler integration:** bridges scheduling decisions to supported Kubernetes resource and placement mechanisms.
- **Ray integration:** adapts platform workload and resource requirements to supported Ray execution behavior.

Runtime adapters must define authentication, capability negotiation, error mapping, timeouts, and retry semantics.

## 6. Supporting Infrastructure

- PostgreSQL for durable domain records.
- Kafka for asynchronous domain events.
- Redis for explicitly defined caching or coordination use cases.
- Object storage for checkpoints and large artifacts.
- Metrics, log, trace, and alert infrastructure.
- Secret management and certificate delivery.
- Container registry and deployment automation.

Redis must not be treated as the sole authoritative store for critical allocations or financial records unless a separately reviewed design explicitly guarantees the required durability and recovery behavior.

## 7. Communication

Synchronous APIs are suitable for bounded request/response operations requiring immediate outcomes. Asynchronous events are suitable for notifications, long-running workflows, and decoupled consumers.

Internal gRPC may be used for typed service-to-service or agent communication; REST may be used for public APIs. Actual protocol selection must follow the corresponding API and protobuf contracts.

## 8. Deployment Considerations

- Configure resource requests and limits.
- Use readiness and liveness checks with distinct purposes.
- Inject secrets through approved secret-delivery mechanisms.
- Apply network policies and workload identities.
- Pin released images to immutable versions or digests.
- Use graceful shutdown and consumer-drain behavior.
- Define migration ordering and rollback compatibility.
- Ensure critical replicas share safe durable coordination mechanisms.

## 9. Validation

Verify container images, startup configuration, health probes, dependency connectivity, network policy, graceful shutdown, and end-to-end API contracts in the intended deployment environment.
