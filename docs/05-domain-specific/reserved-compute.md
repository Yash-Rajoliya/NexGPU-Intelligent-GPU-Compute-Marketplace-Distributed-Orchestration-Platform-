# Reserved Compute

## 1. Purpose

Define time-bounded capacity commitments that give tenants predictable access to eligible GPU resources.

A reservation is a commercial and capacity commitment. It does not by itself guarantee that a specific workload will start successfully unless the contract explicitly defines that guarantee.

## 2. Reservation models

Possible models include:
- **Capacity reservation:** Capacity is held for a specified time window.
- **Committed-use agreement:** A tenant commits to a quantity or spend over a longer term.
- **Dedicated allocation:** Resources are assigned exclusively to a tenant under explicit terms.
- **Recurring reservation:** A capacity commitment repeats on a defined schedule.

These models have different cancellation, billing, and capacity guarantees.

## 3. Reservation specification

Record tenant, resource class, quantity, topology, region, start/end time, price terms, cancellation rules, renewal behavior, and policy version.

For heterogeneous resources, define whether the commitment is for exact GPU models, a capability class, or an equivalent-resource pool.

## 4. Booking workflow

1. Validate tenant authorization and budget or payment requirements.
2. Verify future capacity against existing reservations and expected commitments.
3. Calculate price and cancellation terms.
4. Atomically create the reservation and hold the required capacity commitment.
5. Return a durable reservation ID and terms snapshot.
6. Notify relevant services through versioned events.
7. Reconcile capacity and workload allocation as the start time approaches.

## 5. Capacity accounting

Prevent double-selling by tracking commitments independently from currently running allocations. A reservation may be idle but still unavailable for other commitments during its protected window.

Define explicit rules for overbooking, if permitted at all. Overbooking must not be represented as guaranteed physical capacity.

## 6. Changes and cancellation

Rescheduling, quantity changes, early termination, and renewal require versioned state transitions and policy checks. Cancellation must release future capacity holds without erasing historical financial obligations.

## 7. Fulfillment

Before the reservation window begins, verify provider health and compatible resource availability. If the committed capacity cannot be fulfilled, apply the documented substitution, credit, refund, or incident process.

## 8. Billing

Separate reservation fees, usage fees, idle-capacity charges, and cancellation penalties. The billing ledger must make the commercial basis explicit and prevent duplicate charging after retries.

## 9. Observability

Track reservation utilization, fulfillment rate, idle committed capacity, capacity shortfall, cancellations, and reservation-to-workload conversion.

## 10. Security and audit

Only authorized tenant users may manage their reservations. Changes to quantity, time window, resource class, and price terms must be auditable.