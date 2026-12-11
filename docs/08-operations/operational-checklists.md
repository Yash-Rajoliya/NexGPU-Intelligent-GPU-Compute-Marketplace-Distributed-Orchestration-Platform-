
# Operational Checklists

## 1. Purpose

Provide repeatable checks for routine operations, release readiness, incidents, and recovery.

## 2. Daily Platform Health

- [ ] Review critical alerts and unresolved incidents.
- [ ] Check API error rates and latency.
- [ ] Check scheduler queue age and placement failures.
- [ ] Review provider-agent heartbeat and GPU/node health.
- [ ] Inspect Kafka consumer lag and failed event processing.
- [ ] Check database health, connection saturation, and storage headroom.
- [ ] Verify checkpoint storage accessibility and recent failures.
- [ ] Review billing/settlement reconciliation alerts.
- [ ] Check capacity freshness and marketplace inventory consistency.
- [ ] Confirm monitoring pipelines are functioning.

## 3. Before a Production Deployment

- [ ] Change has the required review and approval.
- [ ] Artifact and source revision are traceable.
- [ ] Automated tests and required security checks passed.
- [ ] Dependencies and schema compatibility are understood.
- [ ] Configuration and secret references are available.
- [ ] Resource headroom and baseline health are acceptable.
- [ ] Rollback or forward-recovery plan is documented.
- [ ] Relevant owners and responders are available.

## 4. After a Production Deployment

- [ ] Expected release version is running.
- [ ] Readiness and smoke checks pass.
- [ ] Error rate and latency remain within policy.
- [ ] Event consumers are processing normally.
- [ ] Scheduler and capacity state remain consistent.
- [ ] Workloads can be admitted and executed where applicable.
- [ ] Billing/metering behavior is validated for relevant changes.
- [ ] No new security alerts or privilege regressions appear.
- [ ] Deployment record contains the outcome.

## 5. Provider or Cluster Onboarding

- [ ] Provider identity and approval are verified.
- [ ] Dedicated agent identity is provisioned.
- [ ] Cluster and node inventory is reconciled.
- [ ] GPU health and runtime compatibility pass.
- [ ] Security and workload-isolation checks pass.
- [ ] Controlled test workload succeeds and is cleaned up.
- [ ] Only eligible capacity is advertised.
- [ ] Operational contacts and evidence are recorded.

## 6. Incident Checklist

- [ ] Incident record and severity are established.
- [ ] Incident commander and technical owner are assigned.
- [ ] Scope, tenant impact, and regional impact are assessed.
- [ ] Evidence and timestamps are preserved.
- [ ] Safe mitigation and rollback options are evaluated.
- [ ] Stakeholder communication is active.
- [ ] Recovery and data-integrity checks are complete.
- [ ] Follow-up actions have owners.

## 7. Disaster-Recovery Exercise

- [ ] Exercise scope and success criteria are approved.
- [ ] Dependencies and recovery owners are known.
- [ ] Backups and recovery points are verified.
- [ ] Fencing and failover steps are documented.
- [ ] Workload and billing reconciliation are included.
- [ ] RPO/RTO measurements are captured.
- [ ] Failback or cleanup is planned.
- [ ] Findings are assigned and tracked.

## 8. Checklist Governance

Tailor these lists to each environment and service. A checked item means that the activity was performed and its result verified; it does not mean the system is inherently healthy. Record exceptions, evidence, and follow-up actions.
