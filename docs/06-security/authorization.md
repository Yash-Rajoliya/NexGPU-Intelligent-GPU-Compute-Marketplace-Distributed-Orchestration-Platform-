# Authorization

## 1. Purpose

Define how the platform decides whether an authenticated principal may perform an action on a specific resource.

Authorization must be enforced at the service that owns the resource or at another explicitly trusted enforcement point whose guarantees are verified.

## 2. Authorization inputs

A decision may consider:
- Principal identity and type
- Assigned roles and permissions
- Tenant and provider ownership
- Requested action
- Resource identity and current state
- Resource classification and region
- Workload isolation profile
- Relevant policy and contractual constraints
- Authentication assurance and credential status

## 3. Policy principles

- Default deny when no applicable allow rule exists.
- Grant the minimum permissions required.
- Verify ownership on every resource operation.
- Enforce tenant and provider scope server-side.
- Separate read, create, update, delete, and administrative actions.
- Require stronger controls for financial and infrastructure operations.
- Re-evaluate permissions when resource ownership or identity state changes.

## 4. Authorization flow

1. Authenticate the caller.
2. Resolve the canonical principal and scope.
3. Load the target resource and its ownership metadata.
4. Evaluate action and resource permissions.
5. Apply mandatory policy restrictions.
6. Permit or deny the operation.
7. Record an audit event for security-sensitive decisions.

If policy evaluation is unavailable, sensitive operations should fail closed unless an explicitly approved, narrowly scoped fallback applies.

## 5. Tenant and provider scope

A tenant must not access another tenant's workload, checkpoint, logs, usage records, or billing data by guessing or changing an identifier.

Provider users and agents must be limited to their registered provider and authorized clusters. A resource ID is not proof of ownership.

## 6. Internal service calls

Service-to-service requests require authenticated identities and operation-specific authorization. A service should not automatically trust a user or tenant identifier simply because it arrived from another internal service.

Where delegated authority is required, use an explicit and verifiable identity context.

## 7. State-aware authorization

Sensitive transitions—such as provider activation, capacity publication, reservation cancellation, preemption, checkpoint deletion, and settlement adjustment—must check both caller permissions and current resource state.

## 8. Administrative operations

Require narrowly scoped administrative permissions, audit records, and additional approval where the risk warrants it. Break-glass access should be time-bounded, monitored, and reviewed after use.

## 9. Policy changes

Version authorization policies and test changes against representative allow and deny cases. Prevent ordinary tenant or provider roles from modifying their own privilege assignments.

## 10. Error handling

Return safe errors that distinguish authentication failure from authorization denial where appropriate, without disclosing private resource existence or sensitive policy details.

## 11. Testing

Test cross-tenant access, horizontal and vertical privilege escalation, ownership changes, IDOR/BOLA scenarios, unauthorized state transitions, stale permissions, and bypasses through internal APIs.