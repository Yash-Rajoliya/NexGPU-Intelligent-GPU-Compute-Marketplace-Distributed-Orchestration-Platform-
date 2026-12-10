
# Deployment Architecture

## 1. Purpose

Describe how the Dynamic GPU Cluster & AI Compute Marketplace is packaged, deployed, configured, and operated across development, staging, and production environments.

## 2. Deployment Model

The platform uses independently deployable application services and frontend applications, supported by shared data and messaging infrastructure. Kubernetes is the target orchestration environment for containerized services and supported workloads.

The exact topology may vary by environment. This document defines the logical deployment model rather than a verified production topology.

## 3. Deployment Units

### Frontend applications

- `web-console`
- `provider-console`
- `operator-console`

Build each console as a versioned artifact and serve it through the approved web ingress or static-content hosting layer.

### Backend services

- `api-gateway`
- `identity-service`
- `workload-service`
- `marketplace-service`
- `capacity-service`
- `scheduler-service`
- `checkpoint-service`
- `billing-service`
- `prediction-service`

Each service should have a defined image, runtime configuration, service account, resource requests and limits, readiness checks, logging configuration, and dependency list.

### Runtime integrations

- `agents/provider-agent`
- `runtimes/kubernetes-scheduler`
- `runtimes/ray-integration`

These components require explicit deployment permissions and must not receive broad cluster privileges by default.

### Supporting infrastructure

- PostgreSQL
- Kafka
- Redis
- Object storage
- Secret and certificate delivery
- Metrics, logs, traces, and alerting
- Container registry and deployment automation

## 4. Environments

### Development

Supports local iteration, contract testing, and integration testing. Development credentials and datasets must not be reused as production secrets or customer data.

### Staging

Should resemble production in relevant networking, identity, deployment, and dependency behavior. Use it to validate migrations, release compatibility, and operational procedures.

### Production

Requires restricted administrative access, protected secrets, encrypted transport, controlled releases, monitoring, backup policies, and documented incident response.

Environment differences must be explicit and reviewable.

## 5. Network Architecture

- Public ingress exposes only approved external endpoints.
- Internal services use controlled service discovery and network access.
- Databases, brokers, caches, and object storage remain inaccessible to arbitrary public clients.
- Provider-agent communication uses authenticated, narrowly scoped endpoints.
- Administrative interfaces require appropriate access controls.
- Egress is restricted where feasible, with explicit rules for required dependencies.

Network policy must account for DNS, secret delivery, telemetry, database access, broker access, and object storage. A default-deny policy without the necessary allow rules can prevent valid service operation.

## 6. Configuration and Secrets

Keep non-secret configuration separate from secret values. Define required configuration, defaults, validation, rotation, and failure behavior.

Production credentials must not be committed to source control, embedded in container images, or emitted in logs. Services should fail safely when required credentials or certificates are unavailable.

## 7. Deployment Strategy

A release should follow these steps:

1. Build and scan immutable artifacts.
2. Run unit, contract, integration, and security checks.
3. Verify database and event-schema compatibility.
4. Deploy backward-compatible changes.
5. Run readiness and smoke tests.
6. Monitor errors, latency, and domain-specific invariants.
7. Continue rollout or roll back according to documented criteria.

Database rollback may not be safe after a destructive migration. Prefer expand-and-contract migrations and explicitly plan recovery for irreversible changes.

## 8. Availability and Scaling

Use multiple replicas for critical stateless services when supported by the environment. Configure autoscaling from suitable signals, not CPU alone.

Stateful components require an explicit high-availability and recovery design. Scheduler replicas must coordinate durable allocations; replica count alone does not guarantee safe scheduling.

## 9. Observability and Operations

Every deployable component should expose sufficient health, metrics, and diagnostic information. Alerts should cover readiness, dependency failure, consumer lag, stale capacity, scheduling conflicts, and billing reconciliation.

## 10. Verification

Validate manifests, image references, service ports, network policies, secret-store configuration, resource limits, readiness behavior, graceful shutdown, rollback procedures, and restore processes in the target environment.
