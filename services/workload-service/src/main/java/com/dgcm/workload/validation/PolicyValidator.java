package com.dgcm.workload.validation;

import com.dgcm.workload.domain.WorkloadPriority;
import com.dgcm.workload.domain.WorkloadSpec;
import com.dgcm.workload.exception.InvalidWorkloadException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Component
public class PolicyValidator {

    private static final int MAX_NON_PREEMPTIBLE_GPUS = 32;
    private static final int MAX_CRITICAL_GPUS = 64;
    private static final int MAX_RUNTIME_MINUTES = 10_080; // 7 days

    public void validate(UUID tenantId, WorkloadSpec spec) {
        Objects.requireNonNull(tenantId, "tenantId must not be null");
        Objects.requireNonNull(spec, "WorkloadSpec must not be null");

        if (!spec.preemptible() && spec.gpuCount() > MAX_NON_PREEMPTIBLE_GPUS) {
            throw new InvalidWorkloadException(
                    "Non-preemptible workloads cannot request more than " + MAX_NON_PREEMPTIBLE_GPUS + " GPUs"
            );
        }

        if (spec.priority() == WorkloadPriority.CRITICAL && spec.gpuCount() > MAX_CRITICAL_GPUS) {
            throw new InvalidWorkloadException(
                    "CRITICAL priority workloads cannot exceed " + MAX_CRITICAL_GPUS + " GPUs"
            );
        }

        if (spec.maxRuntimeMinutes() != null && spec.maxRuntimeMinutes() > MAX_RUNTIME_MINUTES) {
            throw new InvalidWorkloadException(
                    "maxRuntimeMinutes cannot exceed " + MAX_RUNTIME_MINUTES + " (7 days)"
            );
        }

        if (spec.deadline() != null && spec.maxRuntimeMinutes() != null) {
            Instant earliestCompletion = Instant.now().plus(Duration.ofMinutes(spec.maxRuntimeMinutes()));
            if (earliestCompletion.isAfter(spec.deadline())) {
                throw new InvalidWorkloadException(
                        "maxRuntimeMinutes exceeds remaining time until workload deadline"
                );
            }
        }
    }
}