# API Security

## 1. Purpose

Define security requirements for public and internal APIs used by tenants, providers, operators, agents, and platform services.

## 2. Authentication and authorization

Require authentication for non-public operations and authorize every sensitive action against the authenticated principal, resource ownership, and current policy.

Do not rely solely on frontend checks, gateway routing, client-supplied identity headers, or knowledge of a resource ID.

## 3. Input validation

Validate request schemas, types, sizes, ranges, identifiers, timestamps, and enumerated values. Reject unknown or unsupported fields where accepting them could create ambiguous behavior.

Treat workload manifests, image references, object keys, callback URLs, and provider telemetry as untrusted inputs.

## 4. Request limits

Apply configurable limits to request body size, pagination, query complexity, execution duration, upload size, and concurrent operations.

Use rate limits and quotas at appropriate identity and resource scopes. Protect expensive discovery, prediction, workload submission, and checkpoint operations against abuse.

## 5. Injection and unsafe execution

Use parameterized database queries, safe serialization, output encoding, and established framework protections. Avoid constructing shell commands from user-controlled values.

If a workload requires command execution, run it within an explicitly restricted runtime rather than granting arbitrary execution privileges to an API service.

## 6. Transport security

Use TLS for external APIs and protect internal service communication with authenticated transport where supported. Validate certificates and service identities; do not disable verification to work around deployment errors.

## 7. Token and session handling

Validate token issuer, audience, expiry, signature, and required claims. Protect browser sessions, apply CSRF defenses where relevant, and prevent credential leakage in URLs or logs.

## 8. Sensitive operations

Require stricter authorization and audit coverage for:
- Provider activation and suspension
- Capacity publication and withdrawal
- Auction configuration and award overrides
- Resource preemption and quarantine
- Checkpoint access and deletion
- Billing adjustments and settlement operations
- Credential issuance and revocation
- Administrative policy changes

## 9. Error handling

Return safe, consistent error responses. Avoid exposing stack traces, database queries, secret values, private provider details, or cross-tenant resource existence.

Use correlation IDs for diagnostics while keeping sensitive information out of client-visible errors.

## 10. Webhook and callback security

Authenticate incoming webhook requests and validate signatures, timestamps, and replay protection where supported. For outbound callbacks, restrict destinations and prevent server-side request forgery, including access to internal IP ranges and cloud metadata endpoints.

## 11. CORS and browser security

Use an explicit CORS origin allowlist. Do not combine credentialed requests with an unrestricted origin policy. Apply appropriate browser security headers and content-security controls for web applications.

## 12. API versioning

Version contracts and validate changes that affect authorization, data exposure, or security-sensitive semantics. Deprecate insecure behavior through a controlled migration.

## 13. Observability

Log request IDs, principal identifiers where appropriate, route, response status, latency, and security-relevant outcomes. Redact authorization headers, secrets, payment data, and confidential workload content.

## 14. Testing

Test broken object-level authorization, privilege escalation, injection, rate-limit bypass, replay, SSRF, malformed payloads, oversized requests, CORS errors, and unauthorized internal endpoints.