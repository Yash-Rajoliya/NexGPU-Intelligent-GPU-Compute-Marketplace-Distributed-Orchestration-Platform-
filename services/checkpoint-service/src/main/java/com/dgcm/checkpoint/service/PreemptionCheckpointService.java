package com.dgcm.checkpoint.service;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PreemptionCheckpointService {

    private final CheckpointService checkpointService;
    private final CheckpointEventPublisher events;

    public PreemptionCheckpointService(
            CheckpointService checkpointService,
            CheckpointEventPublisher events) {
        this.checkpointService = checkpointService;
        this.events = events;
    }

    public CheckpointServiceResult checkpointBeforePreemption(
            UUID tenantId,
            UUID workloadId,
            byte[] runtimeSnapshot) {
        var checkpoint = checkpointService.create(
                tenantId, workloadId, runtimeSnapshot);

        events.publishCheckpointCreated(checkpoint);
        return new CheckpointServiceResult(
                checkpoint.getId(), checkpoint.getStatus().name());
    }

    public record CheckpointServiceResult(
            UUID checkpointId,
            String status) {
    }
}