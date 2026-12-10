# Marketplace Data Model

## 1. Purpose

Define listings, offers, bids, and pricing decisions for GPU capacity exchange.

## 2. Main Entities

### Marketplace Listing
Suggested fields:
- `id`
- `provider_id`
- `cluster_id`
- `region`
- `gpu_profile`
- `available_gpu_count`
- `pricing_model`
- `price_amount`
- `currency`
- `minimum_duration_seconds`
- `listing_state`
- `valid_from`
- `valid_until`
- `created_at`
- `updated_at`

A listing advertises capacity; it does not itself reserve physical GPUs.

### Bid
Suggested fields:
- `id`
- `tenant_id`
- `workload_id`
- `listing_id`
- `bid_amount`
- `currency`
- `maximum_duration_seconds`
- `bid_state`
- `submitted_at`
- `expires_at`

### Offer
Suggested fields:
- `id`
- `listing_id`
- `provider_id`
- `offer_type`
- `price_amount`
- `currency`
- `valid_from`
- `valid_until`
- `offer_state`

### Price Decision
Suggested fields:
- `id`
- `region`
- `gpu_profile`
- `pricing_model`
- `price_amount`
- `currency`
- `effective_at`
- `input_snapshot_id`
- `algorithm_version`

## 3. Pricing Models

Potential models:
- Fixed price
- On-demand price
- Spot or market-clearing price
- Reserved capacity price
- Contract price

The supported models must be explicit. A price decision should record its
currency, unit, effective period, and calculation version.

Examples of units include GPU-hour, GPU-second, or a defined multi-GPU
workload unit. Never compare prices with different units without conversion.

## 4. Listing Lifecycle

Suggested states:
- `DRAFT`
- `ACTIVE`
- `PAUSED`
- `DEPLETED`
- `EXPIRED`
- `WITHDRAWN`

Listing state must not be treated as authoritative live capacity. Capacity
service and scheduler reservation checks remain necessary.

## 5. Bid Lifecycle

Suggested states:
- `SUBMITTED`
- `VALIDATING`
- `ACCEPTED`
- `REJECTED`
- `EXPIRED`
- `CANCELLED`
- `FULFILLED`

Bid acceptance must be idempotent. Concurrent bids must not oversell the
same capacity.

## 6. Market Snapshots

For analytics and prediction, capture time-bounded snapshots of supply,
demand, prices, and completed market outcomes. Store provenance and schema
version so historical forecasts can be reproduced.

## 7. Financial Integrity

A marketplace price decision is not a ledger entry. Billing must record
actual billable usage and apply the agreed pricing contract independently
from the current display price.

## 8. Indexing Candidates

- `(region, gpu_profile, listing_state)`
- `(provider_id, listing_state, updated_at)`
- `(tenant_id, bid_state, submitted_at DESC)`
- `(listing_id, bid_state, submitted_at)`
- `(region, gpu_profile, effective_at DESC)` for price history