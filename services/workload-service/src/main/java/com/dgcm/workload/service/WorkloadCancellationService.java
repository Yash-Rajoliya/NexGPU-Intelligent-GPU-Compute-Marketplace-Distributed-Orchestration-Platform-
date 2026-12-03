package com.dgcm.workload.service;

import java.util.UUID;

import com.dgcm.workload.domain.Workload;
import com.dgcm.workload.domain.WorkloadStatus;
import com.dgcm.workload.exception.WorkloadNotFoundException;
import com.dgcm.workload.repository.WorkloadRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkloadCancellationService {

    private final WorkloadRepository workloadRepository;
    private final WorkloadStateMachine stateMachine;
    private final WorkloadEventPublisher eventPublisher;

    public WorkloadCancellationService(
            WorkloadRepository workloadRepository,
            WorkloadStateMachine stateMachine,
            WorkloadEventPublisher eventPublisher) {
        this.workloadRepository = workloadRepository;
        this.stateMachine = stateMachine;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void cancel(
            UUID workloadId,
            UUID tenantId) {

        Workload workload =
            workloadRepository.findByIdAndTenantId(
                workloadId,
                tenantId)
            .orElseThrow(() ->
                new WorkloadNotFoundException(workloadId));

        WorkloadStatus previous =
            workload.getStatus();

        stateMachine.transition(
            workload,
            WorkloadStatus.CANCELLED);

        workloadRepository.save(workload);

        eventPublisher.publishCancelled(
            workload,
            previous);
    }
}