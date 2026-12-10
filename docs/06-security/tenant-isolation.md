# Tenant Isolation

## 1. Purpose

Ensure that one tenant cannot access, modify, infer, or interfere with another tenant's resources except through an explicitly authorized platform operation.

Tenant isolation applies across the entire workload lifecycle, not only at API authentication.

## 2. Protected resources

Tenant boundaries cover:
- Workloads and workload specifications
- GPU allocations and reservations
- Inputs, outputs, and datasets
- Checkpoints and container images
- Logs, metrics, traces, and diagnostic artifacts
- Marketplace bids and private transaction details
- Usage records, invoices, and billing settings
- API credentials, secrets, and workload identities

## 3. Tenant identity

Resolve tenant identity from an authenticated and validated principal. Do not treat a client-supplied `tenant_id`, `X-Tenant-ID` header, or resource identifier as proof of ownership.

If a gateway forwards verified identity context, internal services must authenticate the gateway and reject untrusted or conflicting identity claims.

## 4. Data isolation

Every tenant-owned resource must have an explicit ownership relationship. Enforce ownership in service-layer authorization and, where suitable, database constraints or row-level security.

For object storage, use scoped access policies and tenant-aware object references. Random object names alone do not establish access control.

## 5. Compute isolation

Enforce tenant resource quotas, allocation ownership, runtime restrictions, and supported GPU-sharing policies. A scheduler must prevent conflicting allocations and must not rely exclusively on tenant-provided resource identifiers.

For higher-risk workloads, consider dedicated devices or stronger sandboxing profiles according to documented requirements.

## 6. Network isolation

Restrict communication between tenant workloads by default. Permit only the destinations and protocols required by the workload policy.

Prevent tenant workloads from accessing platform administration endpoints, provider-agent control interfaces, internal metadata services, or other tenants' private services without explicit authorization.

## 7. Cache and messaging isolation

Include appropriate tenant and resource scope in cache keys and authorization checks. Ensure that cached results cannot be reused across tenants without explicit permission.

Authorize event producers and consumers. Avoid publishing private workload data into broadly accessible topics or logs.

## 8. Observability isolation

Scope logs, metrics, traces, and dashboards by tenant permissions. Shared infrastructure telemetry should not reveal another tenant's workload inputs, credentials, or confidential execution details.

## 9. Cleanup and lifecycle

On workload completion or cancellation, revoke temporary credentials, release allocations, and clean up ephemeral data according to retention policy. Preserve records that must be retained for billing, security, or audit.

Cleanup must be idempotent and must not delete resources belonging to a newer allocation or another tenant.

## 10. Testing

Test cross-tenant read and write attempts across every API and data store. Include identifier substitution, cache collisions, object-reference guessing, event leakage, log access, and direct internal API calls.

## 11. Incident response

On suspected isolation failure, restrict affected access, preserve evidence, identify potentially exposed tenants and resources, rotate affected credentials, and follow the incident notification process.

## 12. Acceptance criteria

Isolation is accepted only when implementation evidence and tests demonstrate that unauthorized cross-tenant access is denied across the relevant control-plane, data-plane, and observability boundaries.