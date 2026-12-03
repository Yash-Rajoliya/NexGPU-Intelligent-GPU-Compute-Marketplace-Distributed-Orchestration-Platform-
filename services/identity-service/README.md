# Identity Service

The Identity Service owns authentication, tenant identity, users, roles,
permissions, and API-key lifecycle for the Dynamic GPU Cluster & AI Compute
Marketplace.

## Responsibilities

- Authenticate tenant users.
- Issue and validate JWT access tokens.
- Resolve tenant identity.
- Manage user activation state.
- Manage tenant state.
- Resolve roles.
- Generate API-key material.
- Publish identity-domain events.
- Enforce authentication boundaries for protected APIs.

## Technology

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- PostgreSQL
- Flyway
- Apache Kafka
- JWT
- Argon2 password hashing

## Security

Passwords are never stored in plaintext.

JWT signing material must be supplied through the deployment secret-management
system:

```text
JWT_SECRET

The JWT secret must not be committed to source control.

API-key secrets are generated using cryptographically secure random bytes.
Only the secret value is returned to the caller during creation. Persistent
API-key records must store a cryptographic hash rather than the plaintext key.
Tenant Isolation
Every authenticated identity carries:
- user ID
- tenant ID
- role set
Downstream services must use the authenticated tenant context and must not
trust an arbitrary tenant identifier supplied by the caller.
Events
Identity events use versioned Kafka topics, including:
- identity.user-created.v1
- identity.user-updated.v1
- identity.tenant-created.v1
- identity.api-key-created.v1
Event publication should be migrated to an outbox-backed implementation when
the transactional event boundary is hardened.
Configuration
Database:
DB_URL
DB_USERNAME
DB_PASSWORD

Kafka:
KAFKA_BOOTSTRAP_SERVERS

JWT:
JWT_SECRET
JWT_ISSUER
JWT_AUDIENCE
JWT_EXPIRATION_SECONDS

Local Development
Build:
mvn clean package

Run:
java -jar target/identity-service-*.jar

The service listens on port 8080 by default.
Health
Spring Boot Actuator provides:
/actuator/health
/actuator/info
/actuator/metrics
/actuator/prometheus

Production Requirements
Production deployments should provide:
- managed PostgreSQL
- TLS-enabled Kafka
- external secret management
- short-lived JWTs
- key rotation
- centralized audit logging
- distributed tracing
- database connection limits
- Kafka producer idempotence
- tenant-aware authorization