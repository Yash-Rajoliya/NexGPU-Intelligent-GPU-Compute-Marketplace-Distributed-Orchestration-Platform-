# Reliability Budget

## 1. Purpose

Define how DGCM tracks reliability risk and balances feature delivery against service stability.

## 2. Error budget

For an SLO defined as successful eligible requests divided by total eligible requests, the error budget is the permitted unsuccessful fraction during the measurement window.

For example, a 99.9% SLO allows a 0.1% error budget under the agreed measurement definition. A separate latency SLO has its own threshold and budget.

## 3. Reliability budget policy

Establish explicit responses when budget consumption increases:

- **Healthy budget:** continue normal delivery with standard safeguards.
- **Elevated consumption:** investigate error trends and review risky changes.
- **Fast budget burn:** prioritize mitigation and consider pausing affected rollouts.
- **Exhausted budget:** require reliability review before high-risk changes to the affected capability.

The exact thresholds and change restrictions require service-owner approval.

## 4. Change-risk controls

For high-risk deployments, consider canary rollout, automated health gates, progressive traffic shifting, and rollback criteria. Avoid introducing several independent high-risk changes simultaneously when attribution would be difficult.

## 5. Budget ownership

Each SLO must have an owner accountable for measurement quality, alert response, incident follow-up, and remediation priorities.

Reliability budgets should not encourage hiding failures, excluding valid errors, or redefining successful outcomes after an incident.

## 6. Budget dimensions

Track, as appropriate:

- Request availability.
- Latency.
- Workload scheduling delays.
- Workload interruption.
- Checkpoint success.
- Data integrity and recovery performance.
- Billing reconciliation correctness.

Not every reliability concern is appropriately represented by a single request-availability percentage. Integrity and security requirements may be hard constraints rather than budgeted failure allowances.

## 7. Review

Review budget consumption regularly, identify recurring failure modes, and connect corrective actions to measurable outcomes. Update the SLO definition only through an explicit review process.