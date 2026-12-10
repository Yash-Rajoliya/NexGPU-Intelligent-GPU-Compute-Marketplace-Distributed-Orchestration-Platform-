# Auction Engine

## 1. Purpose

Define the auction lifecycle for matching GPU supply with tenant bids under a documented and auditable market rule.

An auction is a commercial allocation mechanism. The scheduler remains responsible for confirming operational feasibility and reserving resources.

## 2. Auction configuration

Each auction configuration specifies:
- Auction ID and resource scope
- Opening and closing times
- Eligible providers and resource classes
- Bid format and minimum increments, if applicable
- Auction type and winner-selection rule
- Clearing-price rule
- Tie-breaking policy
- Minimum acceptable price or reserve price
- Cancellation and extension policy
- Currency, billing unit, and offer expiry
- Policy version

The system must clearly distinguish a uniform-price auction from a pay-as-bid auction.

## 3. Auction lifecycle

`CREATED → OPEN → CLOSING → CLEARED`

Other terminal states may include `CANCELLED`, `NO_BIDS`, and `FAILED`.

Transitions must be durable and conditional on the current auction version. Repeated close or settlement commands must not create duplicate winners or charges.

## 4. Bid handling

Validate tenant authorization, resource compatibility, bid bounds, budget constraints, and auction status. Record the accepted bid terms, timestamp, version, and idempotency key.

Define whether bid amendments replace prior bids or create new versions. Late bids must follow the documented server-side close-time rule.

## 5. Winner selection

Apply the configured ranking and eligibility policy to valid bids. Resolve ties deterministically, for example by a documented timestamp and stable bid identifier rule.

Do not award resources based solely on bid price when a candidate fails mandatory trust, region, topology, or resource requirements.

## 6. Clearing and fulfillment

1. Freeze the eligible bid set at the defined close point.
2. Compute winners using the configured algorithm.
3. Calculate the price according to the auction's declared rule.
4. Persist the result and immutable terms snapshot.
5. Attempt capacity reservation and scheduler validation.
6. Confirm allocation or apply the documented failure path.
7. Emit settlement and audit events.
8. Trigger billing only under the applicable charging rules.

The platform must define whether a failed reservation causes the next eligible bid to be considered, the auction to be reopened, or the award to be cancelled.

## 7. Concurrency and integrity

Use durable state transitions, transaction boundaries, idempotent settlement, and an immutable audit trail. Protect bid confidentiality where sealed bids are used. Restrict operator overrides and record the reason.

## 8. Fraud and abuse controls

Apply rate limits, account eligibility, bid validation, suspicious-pattern detection, and controls against collusive or manipulative activity. Automated flags should follow a documented review or enforcement policy.

## 9. Observability

Track valid bids per auction, close and settlement latency, failed awards, price distribution, reservation failures, and disputes.

## 10. Audit record

Retain the auction configuration, eligible bid set or protected references, algorithm version, tie-break result, winners, clearing-price calculation, reservation outcome, and any operator intervention.