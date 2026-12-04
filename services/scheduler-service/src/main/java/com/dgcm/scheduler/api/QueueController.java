package com.dgcm.scheduler.api;

import com.dgcm.scheduler.placement.PlacementConstraints;
import com.dgcm.scheduler.queues.PriorityQueueManager;
import com.dgcm.scheduler.queues.WorkloadQueue;
import com.dgcm.scheduler.scheduling.SchedulingEngine;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/scheduler/queues")
public class QueueController {

    private final PriorityQueueManager priorityQueueManager;
    private final SchedulingEngine schedulingEngine;

    public QueueController(
            PriorityQueueManager priorityQueueManager,
            SchedulingEngine schedulingEngine
    ) {
        this.priorityQueueManager = priorityQueueManager;
        this.schedulingEngine = schedulingEngine;
    }

    @PostMapping
    public ResponseEntity> enqueue(@RequestBody PlacementConstraints constraints) {
        boolean added = schedulingEngine.enqueueWorkload(constraints);
        HttpStatus status = added ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(Map.of(
                "workloadId", constraints.workloadId(),
                "enqueued", added,
                "queueDepth", priorityQueueManager.size()
        ));
    }

    @GetMapping
    public ResponseEntity<List<WorkloadQueue>> listQueue() {
        return ResponseEntity.ok(priorityQueueManager.snapshot());
    }

    @DeleteMapping("/{workloadId}")
    public ResponseEntity<Void> dequeue(@PathVariable UUID workloadId) {
        priorityQueueManager.remove(workloadId);
        return ResponseEntity.noContent().build();
    }
}