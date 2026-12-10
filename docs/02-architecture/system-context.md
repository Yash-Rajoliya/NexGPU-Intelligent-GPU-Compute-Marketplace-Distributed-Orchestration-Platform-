
# System Context

## 1. Purpose

Define the platform boundary and the people, systems, and external dependencies that interact with the Dynamic GPU Cluster & AI Compute Marketplace.

## 2. Primary Actors

### Tenant

Submits workloads, specifies resource requirements and constraints, inspects execution state, cancels workloads, and reviews usage and billing information.

### GPU provider

Registers infrastructure, reports GPU inventory and health, configures eligible capacity, and receives execution or settlement information according to the provider contract.

### Platform operator

Manages platform configuration, investigates incidents, reviews provider trust signals, and performs authorized operational actions.

### Finance or settlement operator

Reviews usage reconciliation, pricing application, invoices, provider settlements, and authorized financial adjustments.

### Security operator

Investigates suspicious access, isolation failures, compromised providers, and other security incidents.

## 3. External Systems

- **Identity provider:** optional external authentication or federation system.
- **Cloud infrastructure:** compute, networking, managed databases, message brokers, and object storage.
- **Kubernetes:** cluster management and workload execution integration.
- **Ray:** supported distributed AI workload execution integration.
- **GPU nodes:** physical or virtualized GPU resources managed by enrolled providers.
- **Telemetry systems:** metrics, logs, traces, alerting, and incident management.
- **Payment or accounting systems:** optional external systems for payment collection or financial reconciliation.

The use of a specific external system depends on the selected deployment and integration contract.

## 4. System Boundary

Inside the platform boundary:
- Tenant, provider, and operator consoles.
- Public API gateway and identity service.
- Workload, marketplace, capacity, scheduler, checkpoint, billing, and prediction services.
- Provider-agent control protocols.
- Platform-owned event schemas and database schemas.
- Platform policies, audit records, and operational workflows.

Outside the platform boundary:
- Tenant-developed workload code.
- Provider-owned physical infrastructure and operating environments.
- External identity, cloud, payment, and observability systems.
- Third-party container images and model artifacts.

## 5. Trust Boundaries

A trust boundary exists between:
- Browser clients and public APIs.
- Public APIs and internal services.
- Tenants and provider infrastructure.
- Provider agents and the control plane.
- Workload containers and host systems.
- The platform and third-party services.
- One tenant's data and another tenant's data.

Requests crossing these boundaries require explicit authentication, authorization, validation, and data-handling rules.

## 6. Important Context Constraints

- The platform cannot assume provider-supplied telemetry is truthful.
- The platform cannot assume tenant workloads are benign.
- Runtime availability does not prove that a workload is safe or correctly isolated.
- GPU availability is time-dependent and must be revalidated before allocation.
- External dependency failures must not bypass authorization or financial correctness.
- Multi-region recovery requires defined state ownership and reconciliation semantics.

## 7. Context Validation

Review this context when adding a new actor, provider type, runtime, external integration, region, data category, or trust relationship.
