# Provider Incentives

## 1. Purpose

Define transparent incentives that encourage providers to supply reliable, appropriately configured GPU capacity and maintain operational quality.

Incentives should reward verified outcomes rather than unverified claims or metrics that providers can manipulate easily.

## 2. Incentive objectives

- Encourage reliable and available capacity.
- Improve accuracy and freshness of inventory and health reporting.
- Reward successful fulfillment of accepted commitments.
- Encourage prompt incident response and security remediation.
- Support under-supplied GPU models and regions.
- Reduce avoidable workload failures and capacity withdrawal.

## 3. Eligible mechanisms

The platform may support:

- Lower marketplace fees for verified reliability tiers.
- Performance-based bonuses under explicit contracts.
- Promotional credits for supplying scarce resource classes.
- Preferred ranking for providers meeting documented service standards.
- Limited onboarding incentives for newly supported regions.
- Penalties or reduced eligibility for substantiated contractual violations.

Each mechanism must have published eligibility rules, calculation windows, and appeal procedures.

## 4. Provider scorecard

A scorecard may consider:

- Verified availability
- Successful allocation fulfillment
- Health telemetry freshness
- Hardware and inventory accuracy
- Workload failure rates attributable to provider infrastructure
- Incident response time
- Contractual service-level attainment
- Security and compliance status

Exclude factors outside the provider's reasonable control where the policy requires attribution. For example, a tenant application bug should not automatically count as provider hardware failure.

## 5. Calculation

For each incentive program, define the metric, denominator, measurement window, exclusions, thresholds, cap, and settlement schedule.

Scores may be normalized across comparable resource classes, but unlike GPU models should not be compared without a documented normalization method.

## 6. Anti-gaming controls

- Validate telemetry using independent observations where available.
- Detect missing or selectively reported intervals.
- Audit suspiciously repeated health transitions.
- Prevent duplicate claims and duplicate incentive settlement.
- Apply minimum sample sizes before assigning reliability tiers.
- Review anomalous outcomes before imposing significant penalties.

A model-generated risk score should not be the sole basis for irreversible financial action.

## 7. Settlement

Persist the incentive program version, provider identity, eligibility window, measured inputs, calculation result, and approval status. Process incentive payments or credits through the billing ledger using idempotent operations.

Corrections should be recorded as compensating entries rather than silently rewriting historical settlements.

## 8. Transparency

Providers should be able to view their eligibility, measured results, exclusions, and the reasons for denied incentives, subject to fraud-prevention controls.

## 9. Metrics

Track provider participation, eligible capacity growth, fulfillment rate, quality changes, incentive cost, dispute rate, and whether incentives improve supply in targeted regions or GPU classes.

## 10. Governance

Define who can configure incentive programs, approve exceptions, investigate disputes, and retire ineffective programs. Version changes and maintain an auditable record of manual overrides.