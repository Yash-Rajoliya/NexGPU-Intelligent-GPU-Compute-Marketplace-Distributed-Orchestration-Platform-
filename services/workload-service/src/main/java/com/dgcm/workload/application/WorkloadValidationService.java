package com.dgcm.workload.application;

import com.dgcm.workload.domain.WorkloadSpec;
import com.dgcm.workload.validation.ImageValidator;
import com.dgcm.workload.validation.PolicyValidator;
import com.dgcm.workload.validation.ResourceValidator;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.UUID;

@Service
public class WorkloadValidationService {

    private final ResourceValidator resourceValidator;
    private final ImageValidator imageValidator;
    private final PolicyValidator policyValidator;

    public WorkloadValidationService(
            ResourceValidator resourceValidator,
            ImageValidator imageValidator,
            PolicyValidator policyValidator
    ) {
        this.resourceValidator = resourceValidator;
        this.imageValidator = imageValidator;
        this.policyValidator = policyValidator;
    }

    public void validateForSubmission(UUID tenantId, WorkloadSpec spec) {
        Objects.requireNonNull(tenantId, "tenantId must not be null");
        Objects.requireNonNull(spec, "WorkloadSpec must not be null");

        spec.validateBasicStructure();
        imageValidator.validate(spec);
        resourceValidator.validate(spec);
        policyValidator.validate(tenantId, spec);
    }
}