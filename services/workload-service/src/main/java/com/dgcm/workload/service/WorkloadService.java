package com.dgcm.workload.service;

import java.util.UUID;

import com.dgcm.workload.api.model.WorkloadResponse;
import com.dgcm.workload.domain.Workload;
import com.dgcm.workload.exception.WorkloadNotFoundException;
import com.dgcm.workload.repository.WorkloadRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkloadService {

    private final WorkloadRepository workloadRepository;

    public WorkloadService(
            WorkloadRepository workloadRepository) {
        this.workloadRepository = workloadRepository;
    }

    @Transactional(readOnly = true)
    public WorkloadResponse get(
            UUID workloadId,
            UUID tenantId) {

        Workload workload =
            workloadRepository.findByIdAndTenantId(
                workloadId,
                tenantId)
            .orElseThrow(() ->
                new WorkloadNotFoundException(workloadId));

        return WorkloadResponse.from(workload);
    }
}