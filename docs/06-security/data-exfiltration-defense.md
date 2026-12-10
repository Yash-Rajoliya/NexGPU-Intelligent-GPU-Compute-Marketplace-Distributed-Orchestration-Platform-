# Data Exfiltration Defense

## 1. Purpose

Reduce the risk that tenant data, checkpoints, credentials, billing records, or internal platform information leaves an authorized security boundary.

## 2. Data-flow inventory

Identify data entering, leaving, and moving within the platform, including API uploads, object-storage transfers, checkpoint export and restore, logs, telemetry, model artifacts, provider-agent communication, and third-party integrations.

Each flow should specify the data owner, classification, destination, authorization mechanism, retention period, and approved transfer path.

## 3. Egress controls

- Deny outbound traffic by default for workloads that do not require general internet access.
- Use explicit allowlists or controlled egress gateways where feasible.
- Block access to cloud metadata endpoints and internal control-plane addresses from tenant workloads unless a documented exception applies.
- Restrict DNS resolution to approved resolvers and monitor unusual query patterns.
- Apply rate and volume limits to sensitive export paths.
- Record destination, workload identity, byte counts, and policy decisions where legally and operationally appropriate.

## 4. Storage and artifact controls

Authorize every checkpoint, dataset, model artifact, and object-storage operation against tenant ownership and purpose. Use short-lived, narrowly scoped upload/download credentials. Avoid publicly accessible buckets and permanent presigned URLs.

Validate tenant and object identifiers on the server. Do not rely on a client-supplied path or object key as proof of ownership.

## 5. Secrets and logs

Never log credentials, access tokens, private keys, or unnecessary sensitive payloads. Apply redaction to logs, traces, crash reports, and support bundles. Restrict access to telemetry that may reveal workload inputs, model behavior, or tenant activity.

## 6. Detection

Alert on unusual outbound volume, repeated denied egress, access to sensitive object classes, large checkpoint exports, unexpected DNS patterns, and access to multiple tenants' artifacts from one identity.

Correlate signals with workload, tenant, provider, node, and placement-generation identifiers. Apply context before classifying legitimate bulk data movement as exfiltration.

## 7. Limitations

Network controls cannot prevent all exfiltration if a workload is authorized to process and export plaintext. Sensitive workloads on untrusted providers may require client-side encryption, confidential computing, restricted data access, or a provider assurance model appropriate to the data.

## 8. Validation criteria

- Workloads cannot reach prohibited metadata or internal endpoints.
- Cross-tenant artifact access is denied.
- Export credentials expire and are scope-limited.
- Sensitive values are redacted from logs.
- Large or anomalous transfers generate actionable events.
- Egress exceptions have an owner, purpose, and review date.