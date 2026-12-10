# Workload Data Model

## 1. Purpose

Define the data required to submit, validate, schedule, execute, and audit
GPU workloads.

## 2. Workload Entity

Suggested fields:

| Field | Meaning |
|---|---|
| `id` | Stable workload identifier |
| `tenant_id` | Owning tenant |
| `created_by_user_id` | Submitting user |
| `name` | Human-readable name |
| `workload_type` | Training, inference, batch, or interactive |
| `container_image` | Approved workload image reference |
| `command_spec_ref` | Reference to a validated command or execution specification |
| `requested_gpu_count` | Number of GPUs requested |
| `gpu_profile` | Required GPU family, memory, or capability |
| `cpu_millicores` | Requested CPU |
| `memory_bytes` | Requested system memory |
| `storage_bytes` | Requested ephemeral or attached storage |
| `region_constraint` | Optional permitted region |
| `max_price` | Optional maximum price with currency |
| `priority` | Tenant-authorized priority |
| `preemptible` | Whether policy permits preemption |
| `deadline_at` | Optional deadline |
| `state` | Current lifecycle state |
| `version` | Optimistic concurrency or entity version |
| `created_at` | Creation timestamp |
| `updated_at` | Last update timestamp |

Validate image provenance, resource bounds, command format, tenant quota,
network access, and pricing constraints before scheduling.

## 3. Workload Attempts

An attempt represents one execution generation. Suggested fields:
- `id`
- `workload_id`
- `attempt_number`
- `state`
- `placement_id`
- `started_at`
- `finished_at`
- `failure_code`
- `failure_summary`
- `runtime_seconds`
- `created_at`

A retry should create a new attempt or execution generation rather than
reusing a completed attempt's identity. Late events from older attempts must
not overwrite the current attempt state.

## 4. Lifecycle States

A suggested lifecycle is:

`SUBMITTED -> VALIDATING -> QUEUED -> SCHEDULING -> RESERVED -> STARTING -> RUNNING`

Terminal or alternate states:
- `SUCCEEDED`
- `FAILED`
- `CANCELLED`
- `REJECTED`
- `TIMED_OUT`
- `PREEMPTED`

Additional transitions may include `CHECKPOINTING`, `RESUMING`, or `RETRY_WAIT`
where required by implementation.

State transitions must be explicit and validated by the workload owner.
An event handler should compare the workload or attempt version before
applying an out-of-order update.

## 5. Idempotency

Submission APIs should accept an idempotency key. Scope uniqueness by tenant
and operation. Persist the result associated with the key so that retries
return the original accepted workload instead of creating duplicates.

Define key expiration and reuse behavior. Do not rely on a process-local map
for durable idempotency.

## 6. Artifacts and Secrets

Store large input and output artifacts in object storage and keep references,
checksums, sizes, and access metadata in relational records.

Do not place credentials or long-lived access tokens in the workload row.
Use short-lived scoped credentials or workload identity where available.

## 7. Auditability

Record state transitions with actor or source, timestamp, attempt ID, reason,
and correlation ID. Avoid storing unrestricted raw container output in the
relational history table.

## 8. Indexing Candidates

- `(tenant_id, created_at DESC)`
- `(tenant_id, state, created_at DESC)`
- `(state, priority, created_at)`
- Unique `(tenant_id, idempotency_key)` where the key is stored on workload
- Unique `(workload_id, attempt_number)`

Validate index usefulness against real query plans and workload volume.