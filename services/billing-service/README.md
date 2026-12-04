# Billing Service

Tenant-aware billing, usage metering, account balances, ledger entries and invoice generation for the Dynamic GPU Cluster & AI Compute Marketplace.

## Responsibilities

- Record GPU workload usage and calculate billable costs.
- Maintain tenant billing accounts and balances.
- Apply credits and debits through an auditable ledger.
- Enforce idempotency for financial operations.
- Generate invoices for billing periods.
- Expose tenant-scoped billing, invoice and usage APIs.

## Architecture

The service is implemented with Java 21, Spring Boot, Spring Data JPA, PostgreSQL and Kafka.

Core components:

- `BillingService`: account and balance operations.
- `LedgerService`: idempotent financial ledger mutations.
- `UsageService`: usage ingestion and retrieval.
- `InvoiceService`: billing-period aggregation and invoice lifecycle.
- API controllers: REST endpoints for billing accounts, invoices and usage.

## Financial correctness

- Use `BigDecimal` for monetary values; do not use floating-point arithmetic for currency.
- Every ledger mutation must have an idempotency key.
- Enforce uniqueness of tenant-scoped idempotency keys in the database.
- Lock account rows or use an equivalent concurrency-control strategy during balance changes.
- Keep ledger entries auditable; corrections should be compensating entries rather than silently rewriting financial history.
- Perform account mutation and ledger insertion in the same database transaction.
- Define and enforce currency consistency before accepting a ledger operation.

## Security

Tenant and user identity must be derived from validated authentication claims or trusted service-to-service identity. Never treat arbitrary client-supplied `X-Tenant-ID` or `X-User-ID` headers as authoritative.

Apply tenant scoping to every repository lookup and API operation. Restrict actuator endpoints and never expose database credentials or payment secrets in logs.

## Configuration

Configure database and Kafka connectivity through environment variables or externalized Spring configuration. Use managed secrets in production.

## Local development

From this directory:

```bash
mvn test
mvn spring-boot:run
```

Build the container:

```bash
docker build -t dgcm/billing-service:local .
docker run --rm -p 8080:8080 dgcm/billing-service:local
```

The service requires a compatible PostgreSQL schema and database connection configuration before persistence-backed endpoints can operate.

## Production considerations

- Use database migrations as the schema authority.
- Add transactional outbox publishing for billing events.
- Monitor duplicate idempotency requests, failed debits, ledger reconciliation differences and invoice-generation failures.
- Define invoice tax, rounding, currency conversion and payment-provider behavior explicitly for the applicable jurisdictions.
- Add retention policies for raw usage events without deleting required financial audit records.
