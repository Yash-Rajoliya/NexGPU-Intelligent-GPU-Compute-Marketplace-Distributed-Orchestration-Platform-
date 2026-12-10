# Workload Classification

## 1. Purpose

Classify workloads so discovery, estimation, placement, pricing, preemption, and recovery use a consistent interpretation of workload requirements.

Classification informs decisions; it must not replace tenant-specified constraints or security policy.

## 2. Classification dimensions

### Execution pattern
- Batch training
- Distributed training
- Fine-tuning
- Offline inference
- Online inference
- Interactive development
- Data preprocessing
- Evaluation and benchmarking

### Interruption tolerance
- **Strict:** Interruption is prohibited or tightly constrained.
- **Checkpointable:** Interruption is permitted when a valid checkpoint can be produced or recovered.
- **Restartable:** Work can restart from the beginning within its retry budget.
- **Best-effort:** Work may be interrupted or cancelled under stated terms.

### Resource profile
- Single GPU
- Multi-GPU on one node
- Multi-node distributed
- Memory-intensive
- Compute-intensive
- Network/interconnect-intensive
- Storage- or data-ingestion-intensive

### Service requirements
- Deadline or completion window
- Latency target
- Availability target
- Region and data-residency constraints
- Trusted-provider requirements
- Minimum performance or hardware capabilities

## 3. Classification sources

Inputs may come from an explicit workload manifest, framework metadata, historical execution, tenant policy, and approved profiling runs.

Explicit tenant requirements take precedence over inferred preferences. Inferred values must be marked with their confidence and provenance.

## 4. Workload manifest

A normalized workload specification should include:

- Workload ID and tenant ID
- Container image reference and immutable digest
- Entrypoint and resource requests
- GPU model, count, memory, and topology requirements
- CPU, RAM, storage, and network requirements
- Runtime and driver constraints
- Region and data-locality constraints
- Expected duration and deadline
- Checkpoint and restart capabilities
- Maximum retry count and interruption policy
- Security classification and provider trust requirements
- Budget, currency, and billing constraints

Validate the manifest before it enters scheduling. Do not allow an inferred classification to weaken a declared security requirement.

## 5. Classification output

Store a versioned classification record with:
- Workload class
- Resource profile
- Interruption class
- Performance sensitivity
- Expected runtime range
- Checkpoint strategy
- Confidence and evidence source
- Classifier or policy version

A classification change must be auditable and should trigger revalidation if it affects an existing reservation or placement.

## 6. Scheduling implications

| Class characteristic | Scheduling implication |
|---|---|
| Strict latency target | Favor predictable capacity and suitable topology |
| Distributed training | Require feasible multi-GPU or multi-node placement |
| Checkpointable batch job | May qualify for eligible spot capacity |
| Online inference | Prioritize stable latency and availability constraints |
| Data-intensive job | Prefer locality when data transfer is expensive |
| Strict trust requirement | Filter providers before ranking |
| Tight deadline | Compare feasible completion estimates, not just hourly price |

## 7. Safety and abuse prevention

Classification must not be used as the sole sandboxing or security boundary. Validate container images, permissions, resource limits, network access, and execution policy independently.

## 8. Continuous learning

Historical performance may improve classification and estimation, but training data must be quality-checked for hardware changes, workload drift, provider-specific bias, and outliers. Record model versions so decisions can be reproduced.