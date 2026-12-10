# Checkpoint Data Model

## 1. Purpose

Define checkpoint metadata and artifact references used to pause, resume,
recover, or migrate workloads.

## 2. Checkpoint Metadata

Suggested fields:
- `id`
- `tenant_id`
- `workload_id`
- `workload_attempt_id`
- `checkpoint_sequence`
- `checkpoint_state`
- `created_at`
- `completed_at`
- `storage_provider`
- `artifact_manifest_ref`
- `total_bytes`
- `checksum_algorithm`
- `manifest_checksum`
- `source_provider_id`
- `source_cluster_id`
- `source_node_id`
- `runtime_compatibility`
- `retention_until`

## 3. Artifact Manifest

A manifest should describe each object without embedding the object itself:
- Artifact key or opaque storage reference
- Size in bytes
- Checksum
- Content type
- Format or checkpoint version
- Encryption metadata reference
- Creation timestamp

Object keys must not grant public access. Use private storage and scoped,
short-lived authorization for uploads and downloads.

## 4. Lifecycle

Suggested states:
`REQUESTED`, `CAPTURING`, `UPLOADING`, `VERIFYING`, `AVAILABLE`,
`RESTORING`, `RESTORED`, `FAILED`, `DELETING`, `DELETED`

A checkpoint is restorable only after all required artifacts have been
uploaded, verified, and committed to its manifest.

## 5. Restore and Migration

Track restore attempts separately:
- `id`
- `checkpoint_id`
- `target_provider_id`
- `target_cluster_id`
- `target_node_id`
- `started_at`
- `finished_at`
- `restore_state`
- `failure_code`

Before restore, verify artifact availability, checksums, tenant access,
runtime compatibility, and target capacity.

## 6. Consistency Rules

- Metadata must not claim availability before artifact verification.
- Retries must not create ambiguous manifests for one checkpoint generation.
- Deletion must account for in-progress restores and legal holds.
- Failed uploads must be cleaned up using an explicit orphan policy.
- Cross-region copies must preserve checksums and access restrictions.

## 7. Indexing Candidates

- `(tenant_id, workload_id, created_at DESC)`
- `(workload_attempt_id, checkpoint_sequence DESC)`
- `(checkpoint_state, retention_until)`
- `(checkpoint_id, restore_state, started_at DESC)` on restore attempts