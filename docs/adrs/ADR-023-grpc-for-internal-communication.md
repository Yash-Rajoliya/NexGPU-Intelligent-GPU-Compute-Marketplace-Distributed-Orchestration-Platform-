# ADR-023: gRPC for Internal Service Communication

- **Status:** Proposed
- **Decision owners:** Platform Architecture and Service Owners
- **Date:** 2026-10-13

## Context

Internal platform communication includes scheduling requests, capacity queries, provider-agent operations, checkpoint coordination, and runtime integration. These operations benefit from typed contracts, efficient serialization, explicit deadlines, and support for streaming where appropriate.

## Decision

Adopt **gRPC with Protocol Buffers** as the preferred contract for latency-sensitive internal request-response communication and suitable streaming interfaces.

Use the existing `proto/` repository structure to organize contracts by domain, including scheduler, capacity, agent, and checkpoint APIs.

Each contract must define:
- Request and response messages.
- Error semantics and retry safety.
- Authentication and authorization expectations.
- Deadline and cancellation behavior.
- Compatibility rules for field evolution.
- Resource ownership and tenant context requirements.

## Alternatives considered

1. **REST/JSON for all internal communication:** Easier to inspect but less strongly typed and potentially less efficient for high-volume service calls.
2. **Custom TCP or binary protocols:** Adds operational and maintenance burden.
3. **gRPC/Protocol Buffers:** Chosen for typed contracts, code generation, and streaming support.

## Operational requirements

- Set explicit deadlines for outbound calls.
- Propagate cancellation where supported.
- Bound message sizes and concurrent requests.
- Apply retries only when the operation is safe to retry or protected by an idempotency contract.
- Distinguish transport failures from application-level errors.
- Maintain backward-compatible protobuf evolution; never reuse removed field numbers.
- Authenticate workloads using approved service identities and secure transport.

## Security

Do not trust tenant, user, or provider identifiers merely because they appear in request metadata. Derive or validate caller identity from authenticated credentials and enforce resource-level authorization.

## Consequences

### Positive
- Contracts are explicit and code generation reduces handwritten protocol mapping.
- Internal communication supports efficient request-response and streaming patterns.
- API compatibility can be checked through schema review.

### Negative
- Browser-facing clients and generic HTTP tooling may need a gateway.
- Protobuf code generation becomes part of the build pipeline.
- Debugging requires tooling that understands gRPC metadata and payloads.

## Validation criteria

- Proto compatibility checks run in CI.
- Calls have explicit deadlines and bounded retries.
- Authentication and authorization are tested for each sensitive service.
- Client and server versions can coexist during rolling deployments.