package com.dgcm.scheduler.service;

import com.dgcm.scheduler.domain.Placement;
import com.dgcm.scheduler.repository.PlacementRepository;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Finds lower-priority, running placements as preemption candidates.
 * Workload priority must be verified by the workload authority before termination.
 */
@Service
public class PreemptionService {
    private final PlacementRepository placements;
    private final CheckpointClientFacade checkpointClient;

    public PreemptionService(PlacementRepository placements, CheckpointClientFacade checkpointClient) {
        this.placements = placements;
        this.checkpointClient = checkpointClient;
    }

    @Transactional(readOnly = true)
    public List<Placement> candidates(UUID tenantId) {
        return placements.findByTenantIdAndStatus(tenantId, Placement.Status.RUNNING)
            .stream()
            .sorted(Comparator.comparing(Placement::getHourlyPrice).reversed())
            .toList();
    }

    public boolean checkpointBeforePreemption(UUID workloadId) {
        return checkpointClient.requestCheckpoint(workloadId);
    }

    public interface CheckpointClientFacade {
        boolean requestCheckpoint(UUID workloadId);
    }
}