# Job Duration Estimation

## 1. Purpose

Estimate workload runtime to support deadline-aware scheduling, cost projection, reservation sizing, spot eligibility, and checkpoint planning.

An estimate is a forecast, not a service guarantee. Any contractual completion commitment requires a separately defined service-level policy.

## 2. Inputs

Useful inputs include:

- Workload type and execution configuration
- Model size and dataset size
- GPU model, count, and topology
- Framework, driver, and runtime versions
- Batch size, sequence length, and parallelism strategy
- Historical runs of comparable workloads
- Data-transfer and initialization time
- Checkpoint frequency and checkpoint duration
- Expected contention and resource throttling
- Retry policy and interruption assumptions

The estimator should distinguish compute time from queueing, startup, data movement, checkpointing, and recovery time.

## 3. Estimate decomposition

A conceptual total is:

`estimated_total_time = queue_wait + startup + data_transfer + execution + checkpoint_overhead + recovery_allowance`

For iterative training:

`execution_time ≈ estimated_steps × observed_or_predicted_step_time`

The number of steps and step time must be derived from workload-specific inputs. This formula is not sufficient for arbitrary inference or preprocessing jobs.

## 4. Estimate ranges

Return a central estimate and an uncertainty range, such as P50 and P90 where the model has enough calibrated data. State the hardware and configuration assumptions.

Do not treat P90 as a hard deadline guarantee. If the workload is unlike historical observations, reduce confidence and consider a profiling run.

## 5. Cold-start and queue effects

Track image-pull time, environment setup, data staging, model initialization, and queue wait separately. A faster GPU can still yield worse end-to-end completion if data locality or startup overhead is poor.

Queue estimates should use scheduler state and should be labeled with observation time because concurrent submissions can change them rapidly.

## 6. Scheduling integration

The scheduler may use duration estimates to:

- Reject infeasible deadline commitments
- Compare expected completion time across candidates
- Estimate reservation length
- Select checkpoint intervals
- Evaluate expected spot interruption exposure
- Project cost from rate and runtime

Use hard constraints first. A lower estimated duration must not compensate for incompatible GPU memory, topology, security, or region requirements.

## 7. Calibration and drift

Compare predicted duration with actual runtime by workload family and hardware configuration. Monitor median absolute error, relative error, interval coverage, and drift over time.

Separate censored observations—jobs cancelled or interrupted before completion—from fully observed runtimes. Avoid treating an interrupted job's observed duration as its full execution duration.

## 8. Unknown workloads

For workloads without sufficient history, return a broad estimate, use conservative defaults, or request a benchmark. Clearly distinguish estimates from measured values.

## 9. Data governance

Use only data permitted by platform policy. Aggregate or de-identify historical observations where appropriate, restrict access to tenant-specific performance data, and retain model version and input provenance for auditability.