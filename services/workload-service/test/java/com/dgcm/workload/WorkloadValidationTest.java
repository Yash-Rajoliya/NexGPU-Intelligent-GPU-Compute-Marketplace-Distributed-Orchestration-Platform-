package com.dgcm.workload;

import com.dgcm.workload.domain.WorkloadPriority;
import com.dgcm.workload.domain.WorkloadSpec;
import com.dgcm.workload.exception.InvalidWorkloadException;
import com.dgcm.workload.validation.ImageValidator;
import com.dgcm.workload.validation.PolicyValidator;
import com.dgcm.workload.validation.ResourceValidator;
import com.dgcm.workload.application.WorkloadValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class WorkloadValidationServiceTest {

    private WorkloadValidationService validationService;

    @BeforeEach
    void setUp() {
        validationService = new WorkloadValidationService(
                new ResourceValidator(),
                new ImageValidator(),
                new PolicyValidator()
        );
    }

    @Test
    void acceptsValidGpuTrainingSpec() {
        WorkloadSpec spec = new WorkloadSpec(
                "llama3-finetune-job",
                "nvcr.io/nvidia/pytorch:24.08-py3",
                List.of("torchrun"),
                List.of("--nproc_per_node=4", "train.py"),
                Map.of("NCCL_DEBUG", "WARN"),
                WorkloadPriority.HIGH,
                4,
                81920L,
                16000,
                65536L,
                102400L,
                Instant.now().plus(24, ChronoUnit.HOURS),
                720,
                true,
                true
        );

        assertDoesNotThrow(() -> validationService.validateForSubmission(UUID.randomUUID(), spec));
    }

    @Test
    void rejectsGpuWorkloadWithoutGpuMemory() {
        WorkloadSpec spec = new WorkloadSpec(
                "bad-gpu-mem",
                "nvcr.io/nvidia/pytorch:24.08-py3",
                List.of(),
                List.of(),
                Map.of(),
                WorkloadPriority.NORMAL,
                2,
                0L,
                4000,
                16384L,
                1024L,
                null,
                null,
                true,
                false
        );

        assertThrows(
                InvalidWorkloadException.class,
                () -> validationService.validateForSubmission(UUID.randomUUID(), spec)
        );
    }

    @Test
    void rejectsMalformedOrUnsafeContainerImage() {
        WorkloadSpec spec = new WorkloadSpec(
                "bad-image",
                "../etc/passwd:v1",
                List.of(),
                List.of(),
                Map.of(),
                WorkloadPriority.NORMAL,
                1,
                24576L,
                2000,
                8192L,
                512L,
                null,
                null,
                true,
                false
        );

        assertThrows(
                InvalidWorkloadException.class,
                () -> validationService.validateForSubmission(UUID.randomUUID(), spec)
        );
    }

    @Test
    void rejectsExcessiveNonPreemptibleGpuCount() {
        WorkloadSpec spec = new WorkloadSpec(
                "over-quota-non-spot",
                "nvcr.io/nvidia/pytorch:24.08-py3",
                List.of(),
                List.of(),
                Map.of(),
                WorkloadPriority.HIGH,
                64,
                81920L,
                64000,
                262144L,
                102400L,
                null,
                null,
                false,
                true
        );

        assertThrows(
                InvalidWorkloadException.class,
                () -> validationService.validateForSubmission(UUID.randomUUID(), spec)
        );
    }
}