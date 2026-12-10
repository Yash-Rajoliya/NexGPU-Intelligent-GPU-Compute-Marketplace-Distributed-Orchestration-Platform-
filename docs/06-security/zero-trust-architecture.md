# Zero-Trust Architecture

## 1. Purpose

Define a zero-trust approach in which access is based on verified identity, explicit authorization, resource context, and continuously evaluated risk—not simply network location.

## 2. Principles

- Verify each actor and service identity.
- Grant the minimum permissions needed for the task.
- Scope authorization to tenant, resource, action, and environment.
- Treat provider infrastructure and tenant workloads as distinct trust domains.
- Assume that credentials and components can be compromised.
- Log security-sensitive decisions.
- Reassess trust when identity, device, workload, or provider status changes.

## 3. Identity classes

DGCM should distinguish human users, tenant service identities, platform services, provider organizations, provider agents, operators, CI/CD workloads, and tenant runtime workloads.

Each class requires its own enrollment, authentication, authorization, and revocation rules. A provider identity must not automatically authorize access to tenant data; a workload identity must not inherit the provider agent's permissions.

## 4. Service-to-service access

Use authenticated service identities, protected transport, and explicit authorization policies. Avoid trusting identity headers supplied directly by untrusted clients. If the gateway injects identity headers, downstream services must accept them only across an authenticated and protected gateway boundary or independently validate the identity assertion.

## 5. Policy decision

Authorization should evaluate:

- Actor identity and status.
- Requested action and target resource.
- Tenant ownership and scope.
- Resource sensitivity.
- Workload and provider trust state.
- Request context and applicable restrictions.
- Relevant quotas and operational state.

Deny access when required identity or authorization context is missing, invalid, or inconsistent.

## 6. Infrastructure enforcement

Combine application authorization with network policy, workload identity, secrets access controls, container hardening, and storage permissions. No single control replaces the others.

Use administrative access through controlled, audited pathways. Production access should be time-bounded and periodically reviewed.

## 7. Continuous verification

Reassess access when credentials expire, a provider is suspended, a node becomes unhealthy, a workload changes tenant or trust class, or an incident requires emergency revocation.

## 8. Exceptions

Document the business purpose, affected resources, compensating controls, approver, expiry, and review process for every exception. Network location or operational convenience alone is not sufficient justification.

## 9. Validation criteria

- Direct clients cannot forge trusted identity headers.
- Services reject missing or invalid identities.
- Cross-tenant access is denied by default.
- Provider suspension affects placement eligibility and credentials as defined.
- Privileged access is auditable and time-limited.
- Security policies are tested independently of frontend behavior.