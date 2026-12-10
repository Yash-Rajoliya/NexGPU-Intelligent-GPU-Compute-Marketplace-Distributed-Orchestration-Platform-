# Security Monitoring

## 1. Purpose

Define the signals, detections, and operational responsibilities needed to identify security threats across DGCM.

## 2. Monitoring sources

Collect appropriate security signals from:

- API gateway and identity services.
- Authorization decisions and audit logs.
- Kubernetes audit logs and admission controllers.
- Container runtime and node operating systems.
- Provider agents and GPU telemetry.
- Network and DNS monitoring.
- Database, object-storage, Kafka, and secrets-manager audit logs.
- CI/CD, image registries, artifact-signing systems, and cloud control planes.
- Workload lifecycle, scheduler, checkpoint, and billing events.

## 3. Detection use cases

Prioritize detections for:

- Credential stuffing, token misuse, and abnormal login patterns.
- Privilege escalation and unexpected role changes.
- Cross-tenant access attempts.
- Privileged containers or prohibited host mounts.
- Access to metadata services or control-plane endpoints from tenant workloads.
- Agent identity anomalies and implausible telemetry.
- Unexpected image digests or signature failures.
- Unusual checkpoint export and data-transfer activity.
- Audit pipeline interruption or suspicious deletion.
- Rapid resource creation, quota evasion, and suspicious GPU usage.

## 4. Alert quality

Each alert should identify the detection rule, severity, affected entities, observed evidence, event time, correlation identifiers, and recommended response. Deduplicate repeated signals and group related events into incidents.

Tune detections using approved baselines. Do not suppress high-impact security alerts solely because an event is frequent.

## 5. Severity and response

Define severity by impact, confidence, scope, and exposure. A confirmed cross-tenant data-access event should receive higher priority than an isolated low-confidence anomaly.

Assign each alert to an accountable responder and define escalation criteria, acknowledgement targets, and containment authority. The precise service-level targets must be approved by operations.

## 6. Monitoring the monitoring system

Alert on missing log sources, delayed event ingestion, failed detection jobs, collector outages, dropped events, and unexpected changes to alerting configuration. Protect detection rules and notification credentials from ordinary workload access.

## 7. Privacy

Minimize payload collection and access to tenant-sensitive data. Use redaction, role-based access, and documented retention periods. Security investigations should access detailed workload data only when authorized and necessary.

## 8. Validation criteria

- High-risk use cases have tested detections.
- Alerts contain sufficient context for triage.
- Missing telemetry generates an operational signal.
- Detection rules are version-controlled and reviewed.
- Alert routing and escalation are tested periodically.