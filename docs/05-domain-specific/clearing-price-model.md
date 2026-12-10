# Clearing Price Model

## 1. Purpose

Specify how a market price is calculated and recorded when bids are matched or an auction is cleared.

The selected pricing rule must be disclosed before a participant commits to the market.

## 2. Pricing terminology

- **Bid price:** The maximum price a buyer is willing to pay under the bid's stated unit.
- **Ask price:** The minimum price a provider is willing to accept.
- **Reserve price:** A configured minimum acceptable sale price.
- **Clearing price:** The price determined by the declared market rule.
- **Listed price:** A displayed offer price; it may not equal an auction clearing price.
- **Effective price:** The comparable cost after applicable fees and defined adjustments.

## 3. Pricing models

### Fixed price

The provider publishes a price and eligible buyers accept it. No auction clearing calculation is required.

### Pay-as-bid auction

Each winning buyer pays its own accepted bid price, subject to the auction terms.

### Uniform-price auction

Winners pay a common price determined by the declared clearing rule, often based on the marginal accepted offer or bid. The exact calculation depends on the auction design and must be documented.

### Supply-demand pricing

A policy or model adjusts price according to observed supply, demand, utilization, or forecast signals. It must define bounds, update intervals, and fallback behavior.

These models should not be mixed without explicit market rules.

## 4. Unit normalization

Before comparing bids and asks, normalize currency, billing period, GPU or resource unit, and relevant fee components. Do not silently mix hourly, per-second, per-node, and per-device prices.

Currency conversion, if supported, must use a defined rate source and timestamp. Financial calculations should use decimal arithmetic rather than binary floating-point for settlement.

## 5. Example: uniform-price auction

Assume one identical GPU-hour unit is offered by three providers at ask prices of 1.00, 1.20, and 1.50 currency units. Eligible buyer bids are 1.80, 1.40, and 1.10.

A market that pairs highest eligible bids with lowest asks can identify mutually acceptable trades, but the final clearing price depends on the chosen auction rule. The platform must not infer a universal clearing price from these values without specifying that rule.

This example is illustrative, not a prescribed market algorithm.

## 6. Price bounds

Define minimum and maximum allowed prices, provider reserve prices, tenant budget limits, and rounding rules. Price limits must be versioned and applied consistently.

Emergency price caps or floors require explicit operator authority and audit records.

## 7. Price snapshots

At acceptance, persist:
- Offer and bid versions
- Auction or pricing-policy version
- Currency and billing unit
- Winning price and calculation inputs
- Fee and adjustment rules
- Timestamp and settlement identifier

Subsequent market-price changes must not silently rewrite an already accepted contractual price.

## 8. Settlement and billing

The clearing engine determines the agreed commercial rate. Billing computes actual charges from accepted terms and eligible usage intervals. These are separate responsibilities.

Duplicate settlement events must be idempotent, and refunds or corrections should use auditable compensating ledger entries rather than destructive edits.

## 9. Governance and monitoring

Track price volatility, clearing-price distribution, trade volume, failed settlements, provider participation, and tenant disputes. Evaluate the market rule for predictable behavior and manipulation risks.

## 10. Model changes

Changes to pricing algorithms require versioned rollout, historical replay or simulation, clear effective times, and a rollback plan. Existing accepted terms remain governed by their recorded price snapshots.