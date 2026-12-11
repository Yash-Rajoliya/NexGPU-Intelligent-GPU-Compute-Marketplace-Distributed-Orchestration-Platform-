# ADR-024: REST for Public APIs

- **Status:** Proposed
- **Decision owners:** API Platform and Service Owners
- **Date:** 2026-10-13

## Context

Tenants, provider integrations, operator tools, and web consoles need accessible APIs for workload submission, marketplace discovery, provider management, billing, and platform administration. These clients benefit from standard HTTP semantics and broad tooling support.

## Decision

Use **REST over HTTPS with JSON** as the default public API style.

The API gateway is responsible for cross-cutting concerns such as authentication enforcement, request correlation, rate limiting, and routing. Individual services remain responsible for business authorization and validation.

Public APIs must document:
- Resource paths and supported methods.
- Request and response schemas.
- Authentication and authorization requirements.
- Error response format.
- Pagination, filtering, and sorting behavior.
- Rate limits and retry guidance.
- Versioning and deprecation policy.
- Idempotency requirements for retryable state-changing requests.

## API design principles

- Use resource-oriented paths and appropriate HTTP methods.
- Validate inputs at the service boundary.
- Return consistent error structures without exposing stack traces or secrets.
- Use pagination for potentially large collections.
- Use explicit state-transition endpoints where ordinary CRUD would obscure business rules.
- Avoid using HTTP success codes to imply that asynchronous processing has completed when it has only been accepted.
- Use a documented asynchronous-operation pattern for long-running tasks.

## Alternatives considered

1. **Public gRPC:** Efficient and strongly typed, but less convenient for general clients and browsers.
2. **GraphQL:** Flexible querying, but introduces additional authorization, caching, and complexity considerations.
3. **REST/JSON:** Chosen as the default for broad interoperability.

## Security

Enforce TLS, authentication, authorization, request-size limits, rate limits, input validation, and audit logging for sensitive actions. Never rely on client-supplied identity headers without authenticated provenance and server-side validation.

## Consequences

### Positive
- Easy integration with web, mobile, CLI, and partner systems.
- Broad support for API documentation and testing.
- Clear compatibility and deprecation mechanisms.

### Negative
- Multiple endpoints may be required for complex client views.
- Payloads may be larger than binary internal protocols.
- Public API compatibility must be managed carefully.

## Validation criteria

- OpenAPI specifications are maintained for supported public endpoints.
- Contract tests verify request, response, and error behavior.
- Authentication, authorization, pagination, and rate-limit behavior are tested.
- Breaking changes follow the documented versioning and deprecation policy.