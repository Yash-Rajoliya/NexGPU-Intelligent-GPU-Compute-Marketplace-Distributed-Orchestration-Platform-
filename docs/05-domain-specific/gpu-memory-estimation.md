# GPU Memory Estimation

## 1. Purpose

Estimate whether a workload can fit within a GPU's usable memory before placement, reducing out-of-memory failures and wasted allocations.

Memory estimation is a feasibility aid, not a guarantee. Actual use depends on framework behavior, kernels, sequence lengths, batch sizes, fragmentation, and runtime overhead.

## 2. Memory components

For model workloads, account for:

- Model weights
- Activations and intermediate tensors
- Gradients
- Optimizer state
- Temporary workspace and kernel buffers
- Framework and runtime overhead
- Communication buffers
- Allocator fragmentation and safety headroom

For inference, activations, key/value cache, batching, and temporary workspace may dominate. For training, gradients and optimizer state can substantially increase the memory requirement.

## 3. Estimation inputs

Required or useful inputs include:

- Model architecture and parameter count
- Precision and quantization format
- Training versus inference mode
- Batch size and sequence length
- Optimizer type and optimizer-state precision
- Activation checkpointing settings
- Parallelism strategy
- Framework and runtime version
- Expected concurrent processes
- GPU memory capacity and usable-memory policy

If critical inputs are unknown, return a range with an explicit confidence level rather than a falsely precise estimate.

## 4. Weight-memory approximation

A first-order approximation is:

`weight_memory ≈ parameter_count × bytes_per_parameter`

For example, parameters stored in a two-byte format require approximately two bytes per parameter for the raw weights. This excludes all other allocations and does not account for quantization metadata or padding.

Training memory cannot be estimated reliably from parameter count alone. Optimizer state, gradients, and activations must be included based on the chosen training configuration.

## 5. Total-memory model

A conceptual estimate is:

`estimated_total = weights + activations + gradients + optimizer_state + workspace + runtime_overhead + communication_buffers`

Apply a safety margin based on historical prediction error and the target runtime. Do not apply one universal percentage to every model or framework.

For multi-GPU workloads, model memory per device according to tensor/model parallelism, sharding, replication, and communication strategy. Total model size divided by GPU count is not generally a valid per-GPU estimate without those details.

## 6. Admission policy

1. Calculate a memory range and confidence.
2. Determine usable memory under the target runtime.
3. Reject candidates whose estimated lower bound already exceeds capacity.
4. Treat candidates near the limit as risky and require profiling, more headroom, or explicit policy approval.
5. Recheck memory feasibility after topology and runtime constraints are known.
6. Monitor actual peak memory after launch.

A successful estimate does not override hard device, trust, or isolation constraints.

## 7. Calibration

Compare estimates against observed peak allocation and out-of-memory events. Calibrate separately by workload family, framework, precision, model configuration, and hardware where sufficient data exists.

Track prediction error, OOM rate, rejected-feasible rate, and wasted memory. Do not use data from one tenant to reveal another tenant's model configuration or workload details.

## 8. Fallback behavior

If estimation fails, use a conservative profile, request more metadata, require a profiling run, or mark the candidate as uncertain. Do not silently assume the workload fits.

## 9. Auditability

Record estimator version, input features, estimated range, confidence, selected resource, and observed result. Avoid logging secrets or proprietary model contents unnecessarily.