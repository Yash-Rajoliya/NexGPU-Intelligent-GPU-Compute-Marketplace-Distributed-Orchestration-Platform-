# Bid Matching

## 1. Purpose

Define how tenant bids are matched with GPU offers or provider supply while respecting resource compatibility, market rules, and capacity safety.

## 2. Bid representation

A bid should contain:
- Bid ID and tenant ID
- Requested GPU model or capability class
- Quantity and topology requirements
- Region and provider constraints
- Maximum price and explicit currency/billing unit
- Desired time window and duration
- Capacity type
- Workload interruption policy
- Bid expiry and amendment policy
- Idempotency key

## 3. Offer representation

An offer identifies provider supply, resource class, quantity, region, available time window, price terms, trust eligibility, health/capacity freshness, and offer version.

An offer's advertised quantity may change. Matching must revalidate it against current allocatable capacity.

## 4. Matching pipeline

1. Validate bid schema, authorization, expiry, and budget.
2. Filter offers by hard resource, region, trust, time, and policy constraints.
3. Exclude stale or ineligible capacity.
4. Compare prices using normalized units and currency.
5. Apply the configured market rule.
6. Create a provisional match or auction award.
7. Revalidate and reserve capacity.
8. Confirm the match or execute the documented failure path.
9. Record settlement and emit versioned events.

## 5. Price normalization

Prices are comparable only when currency, billing unit, resource unit, and time basis are compatible. A per-GPU-hour offer cannot be directly compared with a per-node-hour offer without a defined conversion and resource composition.

Include relevant fees, data transfer, storage, and reservation terms when the market policy defines them as part of effective cost.

## 6. Matching strategies

Possible strategies include:
- Lowest eligible offer below the tenant's maximum price
- Highest-ranked eligible bid for a scarce offer
- Batch matching that maximizes total feasible value
- Auction-based matching under a declared clearing rule

The strategy must be explicit and consistent with the offer and bid terms presented to participants.

## 7. Partial fills

Define whether a bid can be fulfilled partially. For a distributed workload that requires all requested GPUs together, partial fill is not a valid successful match unless the workload explicitly supports it.

## 8. Race conditions

Multiple bids may compete for the same capacity. Reserve resources atomically and re-evaluate the match if another transaction wins. Do not treat an in-memory match as a durable allocation.

## 9. Failure handling

Handle offer expiry, insufficient capacity, provider suspension, price changes, and reservation conflicts with deterministic outcomes. If the match fails, notify the tenant and follow the documented rematching, cancellation, or retry policy.

## 10. Metrics

Measure match rate, match latency, price competitiveness, partial-fill rate, failed reservations, bid expiry, and mismatch between matched and ultimately allocated resources.