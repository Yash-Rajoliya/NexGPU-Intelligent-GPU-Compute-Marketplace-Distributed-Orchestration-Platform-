package com.dgcm.checkpoint.api;

import com.dgcm.checkpoint.checkpoint.CheckpointCoordinator;
import com.dgcm.checkpoint.checkpoint.CheckpointManager;
import com.dgcm.checkpoint.checkpoint.CheckpointMetadataService;
import com.dgcm.checkpoint.storage.ArtifactRepository;
import com.dgcm.checkpoint.storage.CheckpointRepository.CheckpointRecord;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/checkpoints")
public class CheckpointController {

    public record GangCheckpointRequest(
            UUID workloadId,
            UUID tenantId,
            List<UUID> participantNodeIds,
            int epoch,
            long stepNumber
    ) {}

    private final CheckpointManager checkpointManager;
    private final CheckpointMetadataService metadataService;
    private final CheckpointCoordinator checkpointCoordinator;

    public CheckpointController(
            CheckpointManager checkpointManager,
            CheckpointMetadataService metadataService,
            CheckpointCoordinator checkpointCoordinator
    ) {
        this.checkpointManager = checkpointManager;
        this.metadataService = metadataService;
        this.checkpointCoordinator = checkpointCoordinator;
    }

    @PostMapping
    public ResponseEntity<CheckpointRecord> create(@RequestBody CheckpointManager.CreateCheckpointCommand command) {
        CheckpointRecord record = checkpointManager.createAndVerifyCheckpoint(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(record);
    }

    @PostMapping("/gang")
    public ResponseEntity<CheckpointCoordinator.DistributedCheckpointResult> coordinateGang(
            @RequestBody GangCheckpointRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                checkpointCoordinator.coordinateGangCheckpoint(
                        request.workloadId(),
                        request.tenantId(),
                        request.participantNodeIds(),
                        request.epoch(),
                        request.stepNumber()
                )
        );
    }

    @GetMapping("/{checkpointId}")
    public ResponseEntity<CheckpointRecord> get(@PathVariable UUID checkpointId) {
        return ResponseEntity.ok(metadataService.getCheckpoint(checkpointId));
    }

    @GetMapping("/{checkpointId}/artifacts")
    public ResponseEntity<List<ArtifactRepository.CheckpointArtifact>> getArtifacts(@PathVariable UUID checkpointId) {
        return ResponseEntity.ok(metadataService.listArtifacts(checkpointId));
    }

    @GetMapping("/workloads/{workloadId}")
    public ResponseEntity<List<CheckpointRecord>> listByWorkload(@PathVariable UUID workloadId) {
        return ResponseEntity.ok(metadataService.listByWorkload(workloadId));
    }
}