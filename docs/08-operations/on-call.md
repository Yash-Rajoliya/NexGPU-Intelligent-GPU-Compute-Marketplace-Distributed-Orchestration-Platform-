
# On-Call Operations

## 1. Purpose

Define how on-call responders receive, acknowledge, investigate, escalate, and resolve DGCM production alerts.

## 2. Coverage

Every production-critical service must have:

- A primary responder or rotation.
- A secondary responder or escalation path.
- A service owner.
- An incident commander escalation route.
- A documented runbook and dashboard.
- A tested alert-delivery mechanism.

Coverage hours, response targets, and escalation time limits must be set by the organization rather than assumed by this document.

## 3. Alert Quality

Alerts should be actionable and tied to a user, workload, security, data-integrity, or service-level risk. Prefer symptom-based alerts backed by logs, metrics, and traces. Avoid paging on isolated transient events unless the event itself requires immediate action.

Each paging alert should identify:

- Affected service and environment.
- Severity and observed symptom.
- Dashboard or diagnostic link.
- Relevant runbook.
- Initial safe action and escalation route.

## 4. Response Workflow

1. Acknowledge the alert through the approved incident tool.
2. Validate the signal and check whether an incident already exists.
3. Assess scope and impact.
4. Follow the relevant runbook.
5. Escalate if impact is severe, security-related, unclear, or outside the responder's authority.
6. Record important actions and decisions.
7. Verify recovery before resolving the alert.
8. Hand over any unresolved issue explicitly.

## 5. Escalation Triggers

Escalate when:

- The incident meets the organization's major-incident criteria.
- Workload, marketplace, or billing state may be inconsistent.
- A tenant isolation or credential compromise is suspected.
- Recovery requires privileged or destructive action.
- The primary responder lacks the permissions or expertise to proceed safely.
- Mitigation is not working or impact continues to grow.

## 6. Handover

A handover must include the incident identifier, severity, known impact, timeline, current state, actions taken, evidence collected, unresolved hypotheses, next steps, and relevant contacts.

Do not hand over solely through an undocumented verbal conversation.

## 7. Responder Safety

Responders must use approved identities and access paths. Avoid sharing credentials, making unreviewed permanent configuration changes, or exposing tenant data in communication channels. For prolonged incidents, use a rotation or explicit handover to reduce fatigue-related mistakes.

## 8. After the Incident

Review whether alerts were timely and actionable, the correct runbook was available, escalation worked, and permissions were sufficient. Convert recurring manual diagnosis into tested automation where safe.

## 9. Maintenance

Review on-call contacts, escalation paths, alert routes, and runbook links after team or service changes. Test alert delivery periodically and track any gaps.
