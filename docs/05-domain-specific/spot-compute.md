# Spot Compute

## 1. Purpose

Define interruptible GPU capacity offered at potentially lower prices in exchange for reduced availability guarantees.

Spot compute is suitable only when the workload and tenant policy can tolerate the stated interruption behavior.

## 2. Eligibility

A workload may use spot capacity when:
- Its interruption policy allows it.
- The provider offer explicitly supports spot terms.
- The workload's deadline and retry budget permit interruptions.
- Checkpointing or restart behavior is configured where needed.
- The tenant accepts the applicable pricing and termination rules.

Spot eligibility must not override security, residency, or hardware requirements.

## 3. Offer terms

A spot offer should define the price model, billing granularity, interruption notice if supported, termination behavior, eligible resource class, offer expiry, and any applicable refund or minimum-billing rules.

Do not promise advance notice unless the underlying provider integration reliably supports it.

## 4. Admission and allocation

1. Discover eligible spot offers.
2. Validate workload interruption tolerance.
3. Estimate runtime and interruption exposure.
4. Reserve capacity using the same safety controls as other allocations.
5. Record the accepted terms and price snapshot.
6. Monitor capacity and interruption signals.
7. Checkpoint, stop, or retry according to policy when capacity is reclaimed.

## 5. Interruption policy

Possible actions include:
- Finish without interruption when capacity remains available.
- Emit a warning when the platform has a reliable signal.
- Create a checkpoint.
- Stop the workload and release resources.
- Resubmit the workload or resume from a valid checkpoint.
- Escalate when recovery attempts are exhausted.

Checkpointing is not assumed to succeed; it needs a bounded time budget and a verified storage path.

## 6. Price and risk

Spot prices may reflect supply and demand, provider policy, or an explicit auction. These are different market mechanisms and must be documented separately.

Expected cost should account for likely retries and lost work, not just the nominal rate. Interruption-risk estimates are probabilistic and should include model version and observation time.

## 7. Billing

Record actual allocation intervals, interruption reason, accepted rate, and usage events. Process duplicate completion or interruption events idempotently. Define billing for partial intervals and failed starts in the commercial policy.

## 8. Reliability and security

Spot capacity still requires provider verification, workload isolation, authenticated agents, health checks, and auditable allocation changes.

## 9. Metrics

Track interruption rate, notice-to-stop duration where available, checkpoint success, lost work, retry success, effective cost per completed job, and spot capacity reclaimed by reason.

## 10. Limitations

Spot capacity offers no implicit guarantee of continuity or completion. Tenants must be able to understand interruption terms before accepting an offer.