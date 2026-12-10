# GPU Failure

## 1. Purpose

Define detection, containment, and recovery procedures for GPU device failures affecting DGCM workloads.

## 2. Failure modes

Examples include device disappearance, uncorrectable hardware errors, GPU memory errors, thermal faults, driver resets, communication failures, and sustained performance degradation.

Distinguish device failure from application bugs, host instability, driver incompatibility, and misleading provider telemetry.

## 3. Detection

Correlate device health, driver logs, workload errors, GPU utilization, memory metrics, node health, and provider-agent reports. Track device identity and allocation generation so a failure can be mapped to the workloads affected at that time.

## 4. Containment

- Mark the device unavailable for new placements.
- Prevent new reservations against the affected resource.
- Identify all workloads using the device.
- Determine whether the device, host, or entire node requires quarantine.
- Preserve diagnostics before resetting hardware when feasible.
- Avoid treating a transient recovery signal as proof that the device is safe.

## 5. Workload handling

Apply the workload's recovery policy:

- Retry from the beginning if execution is restartable and policy permits.
- Restore from a valid checkpoint when supported.
- Reschedule to another compatible GPU.
- Mark the workload failed when recovery is unsafe or exceeds retry limits.

Use a new placement generation for a new execution attempt. Ignore stale completion or heartbeat events from the previous generation.

## 6. Device recovery

Perform vendor-supported diagnostics and reset procedures. Validate driver health, memory availability, device visibility, and isolation cleanup before returning the device to service.

Repeated failures should trigger quarantine and provider investigation.

## 7. Capacity and billing

Reconcile reservations and usage records. Charge only according to the defined billing policy and verified usage evidence; do not infer billable runtime from a missing agent heartbeat alone.

## 8. Validation criteria

Test simulated device loss, driver reset, GPU memory faults, and device recovery. Confirm that affected workloads are handled according to policy, reservations remain consistent, and unhealthy devices are not advertised as available.