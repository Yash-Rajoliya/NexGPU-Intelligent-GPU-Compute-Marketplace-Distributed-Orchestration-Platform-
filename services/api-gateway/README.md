# DGCM API Gateway

Reactive Spring Cloud Gateway service for the Dynamic GPU Compute Marketplace (`com.dgcm.gateway`).

## Key Capabilities

- **Service Routing & Resilience**: Routes `/api/v1/**` traffic to `identity`, `workload`, `marketplace`, `capacity`, `checkpoint`, and `billing` services with circuit breakers, retries, and fallback endpoints.
- **JWT & Tenant Context Enforcement**: Validates HMAC-SHA bearer tokens (`JwtValidator`), resolves and validates tenant identifiers (`TenantResolver`), blocks cross-tenant mismatches, and propagates `X-Tenant-Id`, `X-User-Id`, and `X-Roles` downstream.
- **Distributed Rate Limiting**: Enforces per-tenant/per-route token-bucket limits backed by a Redis Lua script (`RateLimitFilter`) with `X-RateLimit-Remaining` and `X-RateLimit-Retry-After-Seconds` headers.
- **Correlation & Structured JSON Logging**: Generates/propagates `X-Correlation-Id` and `X-Request-Id` across requests and responses and emits JSON logs via `logback-spring.xml`.

## Running Locally

```bash
cd services/api-gateway
mvn test
mvn spring-boot:run