package com.dgcm.scheduler.api;

import com.dgcm.scheduler.placement.PlacementConstraints;
import com.dgcm.scheduler.placement.PlacementDecision;
import com.dgcm.scheduler.scheduling.SchedulingEngine;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/scheduler")
public class SchedulerController {

    public record ScheduleRequest(
            PlacementConstraints constraints,
            List<PlacementConstraints.NodeCandidate> candidates
    ) {}

    public record CycleRequest(
            List<PlacementConstraints.NodeCandidate> candidates
    ) {}

    private final SchedulingEngine schedulingEngine;

    public SchedulerController(SchedulingEngine schedulingEngine) {
        this.schedulingEngine = schedulingEngine;
    }

    @PostMapping("/schedule")
    public ResponseEntity<PlacementDecision> schedule(@RequestBody ScheduleRequest request) {
        PlacementDecision decision = schedulingEngine.scheduleSingle(
                request.constraints(),
                request.candidates()
        );
        return ResponseEntity.ok(decision);
    }

    @PostMapping("/cycle")
    public ResponseEntity<List<PlacementDecision>> runCycle(@RequestBody CycleRequest request) {
        return ResponseEntity.ok(schedulingEngine.runSchedulingCycle(request.candidates()));
    }
}