# Availability Model

## 1. Purpose

Define how DGCM evaluates availability across APIs, control-plane services, storage systems, and GPU workload execution.

## 2. Availability is capability-specific

The platform must not use one aggregate uptime number to imply that every capability is available.

Measure availability separately for:

- Public API and authentication.
- Workload submission and status retrieval.
- Marketplace listing and bid operations.
- Capacity discovery and reservation.
- Scheduling and placement.
- Checkpoint creation and restore.
- Usage metering and billing.
- Provider registration and telemetry ingestion.

A service may be reachable while its underlying operation is unsafe or unable to complete.

## 3. Request outcome classification

For each API operation, define which outcomes count as successful, failed, or excluded from the SLI.

For example, a workload submission can count as successful when the platform durably accepts it and returns a stable workload identifier. It does not need to start immediately unless the API contract explicitly promises synchronous scheduling.

A placement operation must not count as successful merely because a scheduler returned a response; the required reservation and state transition must be committed.

## 4. Dependency-aware availability

For a critical request, identify its required dependencies and optional dependencies.

- Required dependency unavailable: fail safely or return a documented retryable response.
- Optional dependency unavailable: continue with a safe fallback where defined.
- Dependency state uncertain: do not assume that a non-idempotent operation failed or succeeded; reconcile its durable outcome.

Availability calculations must account for shared dependencies and correlated failures rather than assuming all service failures are independent.

## 5. Control plane versus data plane

The control plane handles identities, submissions, capacity, scheduling, and lifecycle state. The data plane executes tenant workloads on provider infrastructure.

Control-plane availability does not guarantee that a GPU workload is running. Conversely, a running workload may continue executing temporarily while a control-plane service is unavailable.

Track both:

- Control-plane service availability.
- Workload execution availability and interruption duration.

## 6. Planned maintenance

Define how approved maintenance is treated in each SLI and SLA. Exclusions must be explicit, consistently applied, and reported transparently. Planned maintenance must not conceal unplanned failure.

## 7. Regional availability

Document which capabilities are regional, which have cross-region recovery, and which depend on a single region or provider. Avoid claiming regional independence unless identity, storage, messaging, keys, networking, and deployment dependencies have been evaluated.

## 8. Reporting

Report availability by service, operation, tenant-facing capability, and region where useful. Include request volume and error-budget consumption so low traffic does not make an unreliable service appear healthy.

## 9. Validation criteria

- Each critical capability has an explicit success definition.
- Dependency outages produce the documented outcome.
- Metrics distinguish API health from workload execution.
- Maintenance exclusions are documented.
- Regional recovery claims have supporting test evidence.