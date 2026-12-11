
# Workload Volume Model

## 1. Purpose

Define the workload demand model used for capacity planning, scheduler sizing, queue analysis, and performance testing.

## 2. Workload Classes

Segment workloads by relevant characteristics:

- Training, fine-tuning, inference, batch processing, or interactive tasks.
- GPU type, GPU count, memory requirement, and topology.
- Expected runtime and interruption tolerance.
- Checkpoint support and checkpoint size.
- Priority, quota, deadline, and retry policy.
- Region and data-locality constraints.
- Spot, reserved, or on-demand compute mode.

Avoid treating all jobs as interchangeable when their resource demands differ materially.

## 3. Arrival Model

Measure arrival rate by time interval, workload class, tenant, and region. Record average and peak rates, burst duration, inter-arrival distributions, and seasonal effects. Do not rely solely on a daily average when traffic is bursty.

For a window of duration \(T\), observed arrival rate is:

\[
\lambda = \frac{\text{workloads admitted during }T}{T}
\]

Use appropriate units and distinguish submitted, admitted, scheduled, started, and completed workloads.

## 4. Duration and Concurrency

Measure runtime distributions by workload class. Report median and tail values as well as the mean. Estimate concurrency with Little's Law only when the system is stable and the selected arrival rate and duration refer to consistent workload populations.

Queue wait time is distinct from execution duration. Track both.

## 5. Demand Scenarios

Maintain at least:

- Baseline demand.
- Expected peak demand.
- Short burst demand.
- Growth scenario.
- Provider-loss or regional-loss scenario.
- Recovery/replay burst.
- Large-workload or gang-scheduling scenario.

Clearly mark forecasts and synthetic test data.

## 6. Data Collection

Capture workload submissions, state transitions, resource requests, scheduling attempts, start/end times, interruptions, retries, checkpoint events, and terminal outcomes. Protect tenant privacy and enforce access controls for detailed traces.

## 7. Model Validation

Compare forecast volume and concurrency against observed values over equivalent periods. Track bias, forecast error, and changes in workload mix. Update the model when workloads or product behavior change.

## 8. Outputs

Publish arrival and duration distributions, concurrency estimates, queue demand, resource demand by GPU class, burst assumptions, and uncertainty ranges. Use these outputs to plan infrastructure and benchmark test profiles.
