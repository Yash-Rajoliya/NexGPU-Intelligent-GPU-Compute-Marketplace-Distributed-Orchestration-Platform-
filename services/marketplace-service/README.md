# Marketplace Service

Marketplace Service manages GPU compute bids, provider auctions, indicative
market prices, bid matching, clearing-price calculation, and settlements.

## Responsibilities

- Accept and validate tenant bids.
- Create, query, and close provider auctions.
- Select eligible bids using price and capacity constraints.
- Calculate indicative and clearing prices.
- Record settlement amounts and platform fees.
- Publish versioned marketplace domain events to Kafka.

## Technology

- Java 21
- Spring Boot
- Spring Web and Jakarta Validation
- Spring Data JPA
- PostgreSQL
- Kafka

## Configuration

Set the following environment variables before running:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `KAFKA_BOOTSTRAP_SERVERS`
- `CAPACITY_SERVICE_URL`
- `WORKLOAD_SERVICE_URL`

The application expects schema migrations to have run before startup.
Hibernate schema generation is configured to `validate`, not to mutate schema.

## Local development

```bash
mvn test
mvn spring-boot:run

API overview
- POST /v1/bids
- GET /v1/bids/{bidId}
- POST /v1/bids/{bidId}/cancel
- POST /v1/auctions
- GET /v1/auctions/{auctionId}
- POST /v1/auctions/{auctionId}/close
- GET /v1/market/prices
- GET /v1/settlements/{settlementId}
- POST /v1/settlements/{settlementId}/finalize
Security and reliability notes
The tenant, user, and provider headers shown in the API are trusted-context
headers. In deployment, the service must only accept them from authenticated
and authorized gateway/service traffic. Never expose direct unauthenticated
access to these endpoints.

The event publisher is a basic Kafka publisher. For strong database/event
consistency, replace direct publication with a transactional outbox and a
replayable publisher. Settlement processing should be idempotent and integrated
with the billing ledger before handling real money.