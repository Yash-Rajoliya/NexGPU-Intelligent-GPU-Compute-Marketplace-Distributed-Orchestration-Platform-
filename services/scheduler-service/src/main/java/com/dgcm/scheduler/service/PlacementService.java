package com.dgcm.scheduler.service;

import com.dgcm.scheduler.api.model.PlacementResponse;
import com.dgcm.scheduler.domain.Placement;
import com.dgcm.scheduler.exception.PlacementFailedException;
import com.dgcm.scheduler.repository.PlacementRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlacementService {
    private final PlacementRepository placements;

    public PlacementService(PlacementRepository placements) {
        this.placements = placements;
    }

    @Transactional
    public Placement create(Placement placement) {
        return placements.save(placement);
    }

    @Transactional(readOnly = true)
    public Placement get(UUID id) {
        return placements.findById(id)
            .orElseThrow(() -> new PlacementFailedException("Placement not found: " + id));
    }

    @Transactional
    public Placement transition(UUID id, Placement.Status next) {
        Placement placement = placements.findByIdForUpdate(id)
            .orElseThrow(() -> new PlacementFailedException("Placement not found: " + id));
        placement.transitionTo(next);
        return placements.save(placement);
    }

    public PlacementResponse toResponse(Placement p, String strategy) {
        return new PlacementResponse(
            p.getPlacementId(), p.getWorkloadId(), p.getTenantId(), p.getClusterId(),
            p.getGpuModel(), p.getGpuCount(), p.getStatus().name(), strategy,
            p.getHourlyPrice(), p.getCreatedAt(), p.getReason());
    }
}