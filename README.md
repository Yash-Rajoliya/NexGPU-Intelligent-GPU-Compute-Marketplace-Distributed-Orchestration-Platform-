
# Dynamic GPU Cluster & AI Compute Marketplace

A platform for discovering, provisioning, scheduling, and managing GPU compute capacity for AI and machine-learning workloads across providers and regions.

The platform brings together GPU capacity inventory, workload orchestration, dynamic pricing, spot-market bidding, checkpointing, usage metering, billing, and capacity forecasting.

> **Project status:** Active development. Components, integrations, and operational workflows must be validated in the target environment before production use.

## Contents

- [Overview](#overview)
- [Core capabilities](#core-capabilities)
- [Architecture](#architecture)
- [Repository layout](#repository-layout)
- [Technology stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Quick start](#quick-start)
- [Environment configuration](#environment-configuration)
- [Development commands](#development-commands)
- [Testing and quality](#testing-and-quality)
- [API and event contracts](#api-and-event-contracts)
- [Infrastructure and deployment](#infrastructure-and-deployment)
- [Security](#security)
- [Observability and reliability](#observability-and-reliability)
- [Contributing](#contributing)
- [License](#license)

## Overview

GPU capacity can be fragmented across providers, regions, clusters, and hardware types. AI workloads also have different priorities, budgets, resource requirements, and interruption tolerances.

Dynamic GPU Cluster & AI Compute Marketplace is designed to connect these concerns through a unified platform:

1. Providers register clusters and advertise available GPU capacity.
2. Tenants submit workloads with resource, placement, budget, and execution requirements.
3. The marketplace exposes capacity offers and supports pricing and bidding workflows.
4. The scheduler evaluates eligible capacity and places workloads.
5. Checkpointing and recovery mechanisms support interruption-aware execution.
6. Usage metering and billing associate compute consumption with tenant accounts.
7. Prediction services estimate demand, capacity, and pricing trends.

The system is intended to evolve toward multi-tenant, multi-region operation with auditable state transitions and resilient asynchronous processing.

## Core capabilities

### Workload management
- Workload submission and lifecycle tracking.
- GPU type, region, resource, and placement constraints.
- Priority-aware scheduling.
- Support for workloads with different interruption and recovery requirements.

### GPU capacity management
- Provider, cluster, node, and GPU inventory.
- Health and availability tracking.
- Capacity registration and updates.
- Capacity telemetry and reconciliation.

### Marketplace
- Capacity listings and offer discovery.
- Dynamic pricing inputs.
- Spot-market bids and matching workflows.
- Market and pricing analytics.

### Scheduling and orchestration
- Resource-aware workload placement.
- Capacity and topology constraints.
- Kubernetes integration.
- Ray integration for distributed AI workloads.
- Retry, preemption, and gang-scheduling capabilities as supported by the deployed implementation.

### Checkpointing and recovery
- Checkpoint metadata and lifecycle management.
- Object-storage integration.
- Recovery and migration workflows.
- Recovery behavior dependent on workload runtime support.

### Billing and forecasting
- Usage metering and ledger-oriented accounting.
- Invoice and usage reporting.
- Capacity, demand, and pricing prediction services.

## Architecture

```mermaid
flowchart LR
    Tenant[Tenant / Client] --> Gateway[API Gateway]
    Provider[GPU Provider] --> Gateway
    Operator[Platform Operator] --> Gateway

    Gateway --> Identity[Identity Service]
    Gateway --> Workload[Workload Service]
    Gateway --> Marketplace[Marketplace Service]
    Gateway --> Capacity[Capacity Service]
    Gateway --> Billing[Billing Service]

    Workload --> Scheduler[Scheduler Service]
    Marketplace --> Scheduler
    Capacity --> Scheduler
    Scheduler --> Runtime[Kubernetes / Ray Runtime]

    Runtime --> Agent[Provider Agent]
    Workload --> Checkpoint[Checkpoint Service]
    Checkpoint --> Storage[Object Storage]

    Workload --> Events[(Kafka)]
    Marketplace --> Events
    Capacity --> Events
    Billing --> Events
    Events --> Prediction[Prediction Service]

    Identity --> DB[(PostgreSQL)]
    Workload --> DB
    Marketplace --> DB
    Capacity --> DB
    Scheduler --> DB
    Checkpoint --> DB
    Billing --> DB
    Gateway --> Cache[(Redis)]
```

The diagram represents intended logical responsibilities, not a guarantee that every integration is fully implemented or enabled in every environment.

## Repository layout

```text
dynamic-gpu-marketplace/
├── apps/
│   ├── web-console/
│   ├── provider-console/
│   └── operator-console/
├── services/
│   ├── api-gateway/
│   ├── identity-service/
│   ├── workload-service/
│   ├── marketplace-service/
│   ├── capacity-service/
│   ├── scheduler-service/
│   ├── checkpoint-service/
│   ├── billing-service/
│   └── prediction-service/
├── agents/
│   └── provider-agent/
├── runtimes/
│   ├── kubernetes-scheduler/
│   └── ray-integration/
├── proto/
├── events/
├── db/
│   ├── migrations/
│   ├── seeds/
│   └── schemas/
├── simulator/
├── tests/
├── infra/
│   ├── terraform/
│   ├── kubernetes/
│   ├── helm/
│   └── networking/
├── scripts/
├── docs/
├── config/
├── .github/
│   └── workflows/
├── docker-compose.yml
├── Makefile
├── README.md
└── LICENSE
```

## Technology stack

| Area | Technologies |
|---|---|
| Backend services | Java, Spring Boot, Maven |
| Prediction and simulation | Python |
| Provider agent | Go |
| Web consoles | React, TypeScript, Vite |
| Runtime integration | Kubernetes, Ray |
| Relational persistence | PostgreSQL |
| Cache and ephemeral coordination | Redis |
| Event streaming | Kafka |
| Service contracts | Protocol Buffers, JSON event schemas |
| Object storage | S3-compatible object storage |
| Containers | Docker |
| Orchestration and packaging | Kubernetes, Helm |
| Infrastructure as code | Terraform |
| CI/CD | GitHub Actions |

Exact versions and runtime compatibility are defined by the individual component manifests and infrastructure configuration.

## Prerequisites

Install the tools needed for the components you intend to work on:

- Git
- Docker Engine and Docker Compose v2
- Java Development Kit and Maven
- Node.js and npm
- Python 3
- Go
- PostgreSQL client tools, including `psql`, for direct database operations
- Helm and `kubectl` for Kubernetes workflows
- Terraform for infrastructure workflows
- `protoc` or Buf for Protobuf generation

Check component-specific `README.md`, `pom.xml`, `package.json`, `go.mod`, and Python project metadata for exact version requirements.

## Quick start

### 1. Clone the repository

```bash
git clone <your-repository-url>
cd dynamic-gpu-marketplace
```

### 2. Configure local environment

Review the Compose configuration and component environment variables before starting. Use local-only credentials for development.

If your environment requires a root `.env` file, create one from the project's documented example and never commit secrets.

### 3. Start development dependencies

```bash
docker compose up -d
docker compose ps
```

Inspect service logs when a dependency fails:

```bash
docker compose logs --tail=200
```

### 4. Build the project

```bash
chmod +x scripts/*.sh
./scripts/build.sh
```

The build script can only build components whose required manifests and toolchains are present and compatible.

### 5. Run tests

```bash
./scripts/test.sh
./scripts/lint.sh
```

Tests that require external services, credentials, or a live cluster need those dependencies configured first.

### 6. Stop local infrastructure

```bash
./scripts/stop-dev.sh
```

To remove local Compose containers and volumes, use the destructive reset script only after confirming that local data can be deleted:

```bash
CONFIRM_RESET=yes ./scripts/reset-dev.sh
```

## Environment configuration

Configuration varies by service and environment. Typical settings include:

| Variable | Purpose |
|---|---|
| `DATABASE_URL` | PostgreSQL connection URL for scripts or applications that support it |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka bootstrap endpoints |
| `REDIS_URL` | Redis connection URL |
| `AWS_REGION` | Cloud region for AWS integrations |
| `OBJECT_STORAGE_BUCKET` | Bucket used by checkpoint storage |
| `DGCM_GATEWAY_URL` | Gateway base URL used by tests |
| `DGCM_TEST_TOKEN` | Test-only authentication token |
| `IMAGE_REGISTRY` | Container image registry |
| `IMAGE_TAG` | Image version or build tag |
| `NAMESPACE` | Kubernetes namespace |
| `RELEASE_NAME` | Helm release name |

Actual variable names must match the configuration of each component. Do not assume that a variable listed here is consumed by every service.

### Secrets

- Do not commit `.env` files, access tokens, private keys, or cloud credentials.
- Use a secret manager or Kubernetes Secret integration for deployed workloads.
- Use GitHub environment secrets for deployment credentials.
- Prefer short-lived credentials and workload identity over long-lived cloud keys.
- Use separate credentials and databases for development, staging, and production.

## Development commands

The `Makefile` provides shortcuts for common tasks:

```bash
make help
make build
make test
make lint
make format
make dev-up
make dev-down
make images
make health
```

For the exact behavior of each command, inspect `Makefile` and the corresponding script under `scripts/`.

## Testing and quality

The repository organizes tests by purpose:

- `tests/unit/` — focused component-level tests.
- `tests/integration/` — multi-component and dependency integration.
- `tests/contract/` — API, event, and gRPC contract checks.
- `tests/e2e/` — end-to-end flows against a configured environment.
- `tests/performance/` — workload, marketplace, scheduler, and capacity load scenarios.
- `tests/chaos/` — controlled failure experiments for a dedicated test cluster.

Suggested local checks:

```bash
./scripts/build.sh
./scripts/test.sh
./scripts/lint.sh
helm lint infra/helm/dynamic-gpu-marketplace
terraform fmt -check -recursive infra/terraform
```

A test file's presence does not establish that it covers production implementations or that the suite has passed. Confirm test-to-production wiring, test prerequisites, and expected API contracts before relying on results.

## API and event contracts

- Keep HTTP APIs versioned and documented.
- Keep event names, schemas, and versioning consistent across producers and consumers.
- Preserve backward compatibility when evolving events consumed by deployed services.
- Make asynchronous handlers idempotent where retries can repeat deliveries.
- Include correlation identifiers in logs and distributed traces.
- Treat tenant identifiers from untrusted requests as untrusted input until authenticated and authorized.

Protocol Buffer definitions are maintained under `proto/`; event-related definitions and payloads are organized under `events/`.

## Infrastructure and deployment

Infrastructure and deployment resources are organized under `infra/`:

- `infra/terraform/` — cloud infrastructure modules and environment configurations.
- `infra/kubernetes/` — Kubernetes manifests.
- `infra/helm/` — Helm chart and environment values.
- `infra/networking/` — network architecture and connectivity designs.

Example commands:

```bash
helm lint infra/helm/dynamic-gpu-marketplace

helm template dgcm infra/helm/dynamic-gpu-marketplace \
  --namespace dynamic-gpu-marketplace \
  --values infra/helm/dynamic-gpu-marketplace/values-dev.yaml
```

Terraform plans and applies should be performed against the intended environment and backend. Review plans before applying infrastructure changes.

Production deployment should require controlled approvals, immutable image tags, backups, health checks, and a documented rollback procedure.

## Security

Security controls should include:

- Authentication and role-based authorization.
- Tenant isolation and server-side ownership checks.
- Rate limiting and request validation.
- TLS for service traffic crossing trust boundaries.
- Secret management and credential rotation.
- Least-privilege cloud and Kubernetes identities.
- Dependency, source-code, and container vulnerability scanning.
- Audit trails for administrative and billing operations.
- Safe isolation of user workloads and provider execution environments.

Never execute arbitrary tenant-provided commands with host privileges. Treat workload images, metadata, and provider-reported telemetry as untrusted inputs.

## Observability and reliability

Recommended operational practices include:

- Structured logs with request and correlation IDs.
- Metrics for workload queue time, placement latency, GPU utilization, job failures, retries, checkpoint duration, and billing reconciliation.
- Distributed tracing across synchronous and asynchronous boundaries.
- Readiness and liveness probes.
- Bounded retries, dead-letter handling, and idempotent consumers.
- Backups and tested restore procedures.
- Controlled chaos experiments in isolated environments.

Establish service-level objectives and alert thresholds from measured behavior rather than assumed performance figures.

## Contributing

1. Create a feature branch.
2. Keep changes focused and include tests where applicable.
3. Run relevant build, lint, unit, contract, and integration checks.
4. Update API/event documentation and architecture decisions when behavior changes.
5. Submit a pull request with the problem, implementation, testing evidence, and operational impact.

Do not include credentials, real customer data, private keys, or unredacted production logs in commits or issues.

## License

See [LICENSE](LICENSE). Confirm the selected license and copyright holder before public distribution.
