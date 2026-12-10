# Role-Based Access Control (RBAC)

## 1. Purpose

Define the role model used to assign permissions to tenant users, provider users, operators, and service principals.

RBAC simplifies permission administration, but resource ownership and contextual policy checks are still required.

## 2. Role design

Example roles include:

| Role | Intended scope |
|---|---|
| `TENANT_OWNER` | Manage a tenant and its authorized members |
| `TENANT_ADMIN` | Manage tenant workloads, quotas, and settings within assigned limits |
| `TENANT_DEVELOPER` | Submit and manage permitted workloads |
| `TENANT_BILLING_VIEWER` | View authorized tenant billing records |
| `PROVIDER_OWNER` | Manage a registered provider account |
| `PROVIDER_OPERATOR` | Operate authorized provider clusters and nodes |
| `PROVIDER_BILLING_VIEWER` | View provider earnings and statements |
| `SUPPORT_OPERATOR` | Access explicitly approved support functions |
| `SECURITY_OPERATOR` | Investigate security events and manage security response |
| `PLATFORM_ADMIN` | Perform restricted platform administration |
| `SERVICE_PRINCIPAL` | Execute a narrow, machine-specific permission set |

These roles are reference definitions; the final permission matrix must be documented and enforced by the implementation.

## 3. Permission model

Represent permissions as explicit actions on resource types, such as:
- `workload:create`
- `workload:read`
- `workload:cancel`
- `checkpoint:read`
- `checkpoint:delete`
- `provider:manage`
- `capacity:publish`
- `auction:configure`
- `billing:read`
- `settlement:adjust`
- `security:quarantine`

Use separate permissions for sensitive actions rather than one broad administrative permission.

## 4. Role assignment

Assign roles within a defined tenant, provider, or platform scope. Validate that the assigning principal has authority to grant the requested role.

Prevent self-escalation, unauthorized role creation, and privilege inheritance across unrelated tenants or providers.

## 5. Role hierarchy

If hierarchical roles are used, document inherited permissions explicitly. Avoid implicit inheritance of dangerous permissions, especially for billing adjustments, credential management, infrastructure access, and security policy changes.

## 6. Separation of duties

Where practical, separate:
- Provider onboarding approval from provider self-registration
- Auction configuration from settlement adjustment
- Workload operation from cross-tenant data access
- Security investigation from routine infrastructure administration
- Financial report viewing from financial record modification

## 7. Enforcement

Enforce roles server-side. Frontend visibility controls improve usability but are not security controls.

Every service must validate the caller's effective permissions and the resource's ownership. Avoid relying on role names or identity headers that have not been cryptographically or operationally verified.

## 8. Lifecycle and reviews

Review role assignments periodically and after personnel changes, provider offboarding, tenant membership changes, or security incidents. Remove unused and expired grants.

## 9. Auditing

Record role grants, revocations, permission changes, denied privileged actions, and administrative overrides.

## 10. Testing

Maintain positive and negative tests for each role, including attempts to access unrelated tenant resources, assign higher privileges, bypass scoped permissions, and invoke sensitive APIs directly.