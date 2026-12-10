# Marketplace Failure

## 1. Purpose

Define reliability controls for marketplace listings, bids, auctions, pricing, and settlement inputs.

## 2. Failure modes

- Listing or bid API unavailable.
- Bid submission outcome ambiguous.
- Auction deadline processing delayed.
- Price calculation dependency unavailable.
- Duplicate market events.
- Capacity changes during an auction.
- Settlement data inconsistent with actual usage.
- Database or event-broker outage.

## 3. Transaction correctness

Persist accepted bids and their idempotency identifiers before acknowledging durable acceptance. Define how the system resolves duplicate requests and competing bid updates.

Auction outcomes must follow a documented rule set for deadlines, tie-breaking, eligibility, and clearing prices. The result must be reproducible from the recorded inputs and rule version.

## 4. Degradation

When market data or predictions are unavailable, use a pre-approved fallback only if the product policy defines one. Otherwise, pause affected auctions or return a clear unavailable response.

Do not invent prices, silently change auction rules, or treat missing capacity data as available inventory.

## 5. Recovery

- Restore marketplace dependencies.
- Identify bids and auctions with ambiguous outcomes.
- Replay events idempotently.
- Reconcile accepted bids with auction results.
- Verify capacity reservations before confirming allocation.
- Reconcile settlement inputs with usage records.
- Publish corrections through an auditable process.

## 6. Customer impact

Expose stable transaction identifiers and clearly distinguish submitted, accepted, pending, rejected, and settled states. Communicate delays without exposing sensitive market information.

## 7. Validation criteria

Test duplicate bid submissions, interrupted auctions, stale capacity, delayed events, and settlement replay. Verify that outcomes follow the documented rules and cannot be silently rewritten.