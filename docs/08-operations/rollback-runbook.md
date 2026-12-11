
# Rollback Runbook

## 1. Purpose

Restore a known-good service version or configuration when a deployment causes unacceptable degradation.

## 2. Rollback Decision

Consider rollback when there is a credible link between a recent change and failed health checks, increased errors, degraded latency, invalid scheduling, data-integrity risk, or security regression.

Before acting, determine whether rollback is compatible with database migrations, event schemas, and state already written by the new version.

## 3. Preconditions

- Identify the faulty release and known-good artifact/configuration.
- Confirm the rollback artifact is available and trusted.
- Identify database, API, and event-schema compatibility constraints.
- Confirm the approved rollback mechanism and required authorization.
- Preserve deployment metadata and relevant incident evidence.
- Decide whether traffic must be reduced or the affected feature temporarily disabled.

## 4. Rollback Procedure

1. Declare the rollback and record its reason.
2. Stop further rollout or automated promotion.
3. Reduce or redirect traffic if needed to protect users and state.
4. Revert the service image or configuration using the approved deployment mechanism.
5. Apply only those schema or data recovery actions explicitly covered by the rollback plan.
6. Verify service readiness and dependency connectivity.
7. Check API behavior, event processing, workload state, capacity, and billing consistency as applicable.
8. Restore traffic gradually if supported.
9. Monitor errors, latency, queue lag, and key business metrics.
10. Record the final versions and rollback outcome.

## 5. Database and Event Safety

Application rollback does not automatically reverse database writes, migrations, Kafka events, external side effects, or billing transactions. If the new release changed persistent state, follow the documented compatibility, forward-fix, or restore procedure. Never delete or replay business events without assessing idempotency and ordering.

## 6. Rollback Failure

If the prior version is incompatible or the rollback does not restore health:

- Stop additional changes.
- Stabilize the system using approved containment controls.
- Escalate to the service, database, and platform owners as appropriate.
- Choose a reviewed forward-fix or recovery plan.
- Maintain incident communications until the service is stable.

## 7. Validation Checklist

- [ ] Target version/configuration is confirmed.
- [ ] Health checks and critical APIs pass.
- [ ] No unsafe duplicate workload execution is present.
- [ ] Queue processing and dependencies recover.
- [ ] Persistent state and billing records remain consistent.
- [ ] Monitoring and alerting are functional.
- [ ] Stakeholders are informed of the outcome.

## 8. Post-Incident Follow-Up

Record the root cause, rollback duration, affected scope, compatibility gaps, and corrective actions. Add missing automated checks or safer rollout controls before attempting the same change again.
