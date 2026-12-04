package com.dgcm.scheduler.api;

import com.dgcm.scheduler.placement.PlacementDecision;
import com.dgcm.scheduler.state.SchedulerState;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/scheduler/placements")
public class PlacementController {

    private final SchedulerState schedulerState;

    public PlacementController(SchedulerState schedulerState) {
        this.schedulerState = schedulerState;
    }

    @GetMapping
    public ResponseEntity<Collection<PlacementDecision>> listPlacements() {
        return ResponseEntity.ok(schedulerState.allDecisions());
    }

    @GetMapping("/{workloadId}")
    public ResponseEntity<PlacementDecision> getPlacement(@PathVariable UUID workloadId) {
        return schedulerState.getDecision(workloadId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}