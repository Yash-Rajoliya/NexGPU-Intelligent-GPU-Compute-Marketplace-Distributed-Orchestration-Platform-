# Workload Service

The Workload Service owns the lifecycle of AI/ML workloads submitted to the
Dynamic GPU Cluster & AI Compute Marketplace.

## Responsibilities

- Accept workload submissions.
- Validate workload resource requirements.
- Persist workload state.
- Persist workload resource requirements.
- Enforce tenant-scoped workload access.
- Maintain workload lifecycle transitions.
- Accept workload cancellation.
- Publish workload lifecycle events.
- Integrate with scheduler, marketplace, and capacity services.

## Workload Lifecycle

The primary lifecycle is:

```text
SUBMITTED
   |
   v
QUEUED
   |
   v
SCHEDULING
   |
   v
PLACED
   |
   v
STARTING
   |
   v
RUNNING
   |
   +--------------------+
   |                    |
   v                    v
COMPLETED           PREEMPTING
                        |
                        v
                    PREEMPTED
                        |
                        v
                     RESUMING
                        |
                        v
                     RUNNING


Failure and cancellation may occur at permitted lifecycle states.
Resource Model
A workload can request:
- GPU count
- GPU memory
- CPU millicores
- system memory
- storage
The resource request is persisted in workload_resources.
GPU Requirements
A GPU-memory requirement without a GPU allocation is rejected.

For example:
gpuCount = 0
gpuMemoryMb = 8192

is invalid.
Tenant Isolation
Every workload belongs to exactly one tenant.

Read operations use:
findByIdAndTenantId(workloadId, tenantId)

rather than unrestricted workload lookup.

This prevents a caller from accessing another tenant's workload by
substituting a workload UUID.
Events
The service publishes versioned domain events, including:
workload.submitted.v1
workload.cancelled.v1

The broader event contract set is defined under:
events/workload/

Event publishing should eventually be backed by the transactional outbox
pattern already represented by the platform database design.
External Services
Scheduler
The scheduler determines an execution placement for a workload.
Workload Service
       |
       v
Scheduler Service
       |
       v
GPU Placement

Marketplace
The marketplace provides GPU/provider matching and pricing information.
Capacity
The capacity service validates current GPU availability and infrastructure
capacity.
Configuration
Database:
DB_URL
DB_USERNAME
DB_PASSWORD

Kafka:
KAFKA_BOOTSTRAP_SERVERS

Service URLs:
SCHEDULER_SERVICE_URL
MARKETPLACE_SERVICE_URL
CAPACITY_SERVICE_URL

Local Development
Build:
mvn clean package

Run:
java -jar target/workload-service-*.jar

Default port:
8080

API
Create workload:
POST /api/v1/workloads

Get workload:
GET /api/v1/workloads/{workloadId}

List workloads:
GET /api/v1/workloads

Filter by status:
GET /api/v1/workloads?status=RUNNING

Cancel workload:
POST /api/v1/workloads/{workloadId}/cancel

State Machine
Lifecycle transitions are centralized in WorkloadStateMachine.

Services must not mutate workload status directly when a lifecycle transition
is being performed.

This prevents invalid transitions such as:
COMPLETED -> RUNNING
CANCELLED -> RUNNING
FAILED -> RUNNING

Security
The service expects authenticated tenant context from the API gateway.

The trusted context consists of:
X-USER-ID
X-TENANT-ID
X-AUTHENTICATED

In production, these headers must only be accepted from an authenticated
gateway/service identity boundary and must not be directly trusted from
untrusted external clients.
Production Considerations
Production deployments should provide:
- PostgreSQL connection pooling
- Kafka with TLS and authentication
- transactional outbox publishing
- idempotent event consumers
- distributed tracing
- tenant-aware authorization
- request correlation
- workload admission controls
- scheduler backpressure
- API rate limiting
- database optimistic locking
- dead-letter handling
- workload timeout enforcement
- checkpoint-aware preemption                     