
# Marketplace Incident Runbook

## 1. Purpose

Respond to marketplace incidents involving listings, bids, pricing, matching, reservations, or settlement.

## 2. Potential Symptoms

- Listings show unavailable or inaccurate GPU capacity.
- Bid matching or auction completion is delayed.
- Prices change unexpectedly or violate configured bounds.
- Reservations conflict or exceed eligible capacity.
- Settlement totals do not match recorded usage or market transactions.
- Marketplace APIs return elevated errors or stale results.

## 3. Initial Triage

1. Identify the affected marketplace operation, region, provider, and tenant scope.
2. Check API error rates, latency, queue depth, and recent changes.
3. Determine whether the incident affects discovery, trading, placement, or financial settlement.
4. Preserve listing, bid, pricing, reservation, event, and ledger identifiers.
5. If financial integrity or allocation safety is at risk, pause the affected operation using an approved control mechanism.

## 4. Diagnosis

- Compare published capacity with the capacity service's authoritative state.
- Inspect listing freshness, provider eligibility, and health-state transitions.
- Verify bid validation, auction-window boundaries, ordering, and tie-breaking rules.
- Inspect pricing inputs, model versions, limits, and recent configuration changes.
- Review idempotency keys and duplicate event processing.
- Compare marketplace transactions with durable reservations and billing ledger records.
- Check Kafka lag, failed consumers, and dead-letter events.

## 5. Mitigation

Apply the narrowest safe mitigation:

- Hide stale or unhealthy listings.
- Suspend affected bidding or auction processing.
- Restore a known-good pricing configuration.
- Reconcile conflicting reservations before enabling new matching.
- Retry failed event processing only after confirming idempotency and ordering behavior.
- Pause settlement for affected records if ledger correctness is uncertain.

Do not manually edit financial records without the approved reconciliation and audit procedure.

## 6. Recovery Validation

Confirm that listings match eligible capacity, prices remain within policy, bids and reservations are consistent, event processing is healthy, and settlement can be reconciled to authoritative records.

## 7. Closure

Record affected transactions, financial exposure if any, customer/provider impact, temporary restrictions, reconciliation results, and preventive actions. Escalate suspected manipulation or unauthorized pricing changes to security and marketplace owners.
