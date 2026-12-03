package com.dgcm.workload.service;

import java.util.List;
import java.util.UUID;

import com.dgcm.workload.api.model.WorkloadResponse;
import com.dgcm.workload.domain.WorkloadStatus;
import com.dgcm.workload.repository.WorkloadRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class WorkloadQueryService {

    private final WorkloadRepository workloadRepository;

    public WorkloadQueryService(
            WorkloadRepository workloadRepository) {
        this.workloadRepository = workloadRepository;
    }

    public List<WorkloadResponse> list(
            UUID tenantId,
            String status,
            int limit) {

        PageRequest page =
            PageRequest.of(0, limit);

        List<?> workloads;

        if (status == null || status.isBlank()) {
            workloads =
                workloadRepository
                    .findByTenantIdOrderBySubmittedAtDesc(
                        tenantId,
                        page);
        } else {
            WorkloadStatus parsed;

            try {
                parsed = WorkloadStatus.valueOf(
                    status.toUpperCase());
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException(
                    "Unknown workload status: " + status);
            }

            workloads =
                workloadRepository
                    .findByTenantIdAndStatusOrderBySubmittedAtDesc(
                        tenantId,
                        parsed,
                        page);
        }

        return workloads.stream()
            .map(item ->
                WorkloadResponse.from(
                    (com.dgcm.workload.domain.Workload) item))
            .toList();
    }
}