
# Architecture Overview

## 1. Purpose

The Dynamic GPU Cluster & AI Compute Marketplace provides a platform for discovering GPU capacity, matching AI/ML workloads to eligible resources, executing workloads through supported runtimes, and reconciling usage with marketplace pricing and provider settlement.

This document describes the logical architecture and the responsibilities of its major components. It is a design baseline, not proof that every component has been implemented or deployed.

## 2. Architectural Goals

- Provide a consistent API for tenant, provider, and operator workflows.
- Represent GPU inventory and its freshness explicitly.
- Separate marketplace policy from resource placement and runtime execution.
- Prevent conflicting allocations during concurrent scheduling.
- Support asynchronous workflows without losing authoritative business state.
- Isolate untrusted workloads and provider-reported information.
- Make checkpointing, recovery, and migration explicit capability-dependent workflows.
- Maintain auditable usage and financial records.
- Enable independent service deployment and horizontal scaling where safe.

## 3. Logical Layers

### Experience layer

Contains the tenant web console, provider console, and operator console. These applications interact with backend APIs and do not directly access service databases.

### API and identity layer

The API gateway handles public request routing and cross-cutting concerns such as authentication integration, rate limiting, request correlation, and API-level controls. The identity service owns account, identity, role, and provider-identity data.

### Domain services

- **Workload service:** submission, validation, lifecycle, and tenant-facing workload state.
- **Marketplace service:** offers, bids, pricing policy, matching, and reservations that belong to marketplace workflows.
- **Capacity service:** provider inventory, GPU capacity, health, and freshness.
- **Scheduler service:** candidate evaluation, placement decisions, and allocation coordination.
- **Checkpoint service:** checkpoint metadata, storage coordination, and recovery workflows.
- **Billing service:** metering records, pricing references, invoices, reconciliation, and settlement workflows.
- **Prediction service:** demand, duration, capacity, and pricing forecasts.

### Execution and infrastructure layer

Provider agents report node and GPU status and perform authorized node-side operations. The Kubernetes scheduler integration and Ray integration connect platform decisions to supported execution environments.

### Data and messaging layer

PostgreSQL stores authoritative domain state where assigned. Kafka carries asynchronous domain events. Redis supports explicitly defined caching or coordination use cases. Object storage stores checkpoint data and other large artifacts.

## 4. Primary Workflows

1. A provider enrolls and registers clusters, nodes, and GPU inventory.
2. Capacity observations are validated and made available for discovery and scheduling.
3. A tenant submits a workload with resource, runtime, and commercial constraints.
4. The workload is validated against identity, quota, policy, and supported capabilities.
5. Marketplace policy identifies an eligible offer or allocation path.
6. The scheduler evaluates candidates and obtains a concurrency-safe reservation.
7. A runtime integration launches the workload and reports execution status.
8. Usage evidence is collected and reconciled with the applicable pricing rules.
9. Compatible workloads may be checkpointed and recovered after interruption.

## 5. Source-of-Truth Rules

Every domain entity must have an authoritative owner. Cached views and events are derived representations and must not silently replace authoritative state.

- Identity service: identity and access-related records.
- Workload service: workload definitions and lifecycle records.
- Capacity service: accepted provider inventory and capacity observations.
- Marketplace service: offers, bids, and marketplace policy state.
- Scheduler service: scheduling decisions and allocation coordination state.
- Checkpoint service: checkpoint metadata and recovery workflow state.
- Billing service: metering, financial records, and reconciliation state.
- Prediction service: model versions, forecasts, and evaluation results.

The exact division of reservation ownership between marketplace and scheduler must be explicit in their API and persistence contracts.

## 6. Cross-Cutting Requirements

- Authenticate and authorize every protected operation.
- Propagate correlation context across service and event boundaries.
- Apply bounded timeouts, retries, and concurrency.
- Make side-effecting operations idempotent where repeated delivery is possible.
- Record audit events for privileged and financially significant actions.
- Define data retention, backup, restore, and migration procedures.
- Keep credentials and tenant data out of logs and untrusted workload environments.

## 7. Architectural Constraints

A service boundary does not automatically provide data consistency, fault isolation, or independent scalability. These properties depend on explicit persistence, messaging, identity, deployment, and coordination designs.

Multi-region operation, live migration, GPU isolation, and checkpoint recovery depend on the capabilities of the selected infrastructure and workload types. They must not be assumed to work for every GPU, provider, or runtime.

## 8. Validation

Validate the architecture through API and event contract tests, reservation concurrency tests, security isolation tests, failure-injection exercises, restore drills, and representative performance benchmarks.
