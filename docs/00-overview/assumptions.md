
# Assumptions

## 1. Architecture Assumptions

- The platform consists of multiple independently deployable services.
- Public client traffic enters through an API gateway or another explicitly authorized ingress path.
- PostgreSQL is the primary relational persistence technology in the intended design.
- Kafka provides asynchronous event transport where event-driven integration is required.
- Redis may support caching, rate limiting, and other workloads whose consistency requirements permit it.
- Object storage is available for supported artifacts and checkpoint data.
- Kubernetes and Ray are integration targets, not universal execution requirements for every workload.
- Internal gRPC contracts and public REST APIs are versioned and documented.

These are design assumptions and must be verified against the actual deployed configuration.

## 2. Identity and Tenancy

- Each authenticated principal has a stable identity.
- Tenant-owned resources carry an authoritative tenant association.
- Provider-owned resources carry an authoritative provider association.
- Authorization is enforced by trusted services, not only by the user interface.
- Administrative access is restricted and audited.

## 3. Provider Assumptions

- Providers can enroll clusters through an approved process.
- The provider agent can report inventory and health data subject to configured permissions.
- Inventory reports may be delayed, incomplete, duplicated, or inaccurate.
- Capacity freshness and provider trust are separate attributes.
- Provider eligibility may depend on health, policy, location, software compatibility, and verification status.

## 4. Workload Assumptions

- A workload submission describes its resource requirements and execution inputs.
- Workloads may fail, time out, be cancelled, or lose their assigned capacity.
- Retry and recovery safety depends on workload semantics.
- Checkpoint support is workload- and runtime-dependent.
- User-supplied workloads and images are potentially untrusted.

## 5. Marketplace and Billing Assumptions

- Pricing and allocation rules are explicit, versioned, and auditable.
- A displayed price is not a final charge unless the pricing contract defines it as such.
- Billing is based on recorded usage and applicable policy.
- Usage data can require reconciliation.
- Financial records must preserve enough history to explain charges and adjustments.

## 6. Operational Assumptions

- Production deployment requires monitoring, alerting, backup, restoration, and incident procedures.
- Secrets are supplied through a secure configuration or secret-management mechanism.
- Development credentials are not suitable for production.
- Network policies must explicitly permit required dependencies.
- Service availability depends on deployment topology, resource capacity, and dependency behavior.

## 7. Items Requiring Confirmation

The following must be decided or validated rather than assumed:

- Supported GPU vendors, models, drivers, and minimum hardware capabilities.
- Initial launch regions and provider eligibility criteria.
- Production SLOs and support coverage.
- Data residency and retention requirements.
- Legal, tax, privacy, and regulatory obligations for target markets.
- Pricing, auction, refund, dispute, and settlement policies.
- Checkpoint formats, storage durability, and recovery guarantees.
- Workload isolation strength and threat model.
- Capacity forecasts and performance targets.

## 8. Assumption Management

Maintain an assumption register with an owner, status, validation method, and review date for every assumption that materially affects security, reliability, cost, or launch scope.
