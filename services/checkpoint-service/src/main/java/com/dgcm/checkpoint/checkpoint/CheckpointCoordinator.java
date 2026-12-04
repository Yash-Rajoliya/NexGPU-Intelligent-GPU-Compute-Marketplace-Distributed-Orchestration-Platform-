package com.dgcm.checkpoint.checkpoint;

import com.dgcm.checkpoint.storage.CheckpointRepository.CheckpointRecord;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class CheckpointCoordinator {

    private final CheckpointManager checkpointManager;

    public CheckpointCoordinator(CheckpointManager checkpointManager) {
        this.checkpointManager = checkpointManager;
    }

    public record DistributedCheckpointResult(
            UUID workloadId,
            int epoch,
            long stepNumber,
            boolean quorumVerified,
            List<CheckpointRecord> rankCheckpoints
    ) {}

    public DistributedCheckpointResult coordinateGangCheckpoint(
            UUID workloadId,
            UUID tenantId,
            List<UUID> participantNodeIds,
            int epoch,
            long stepNumber
    ) {
        List<UUID> nodes = (participantNodeIds == null || participantNodeIds.isEmpty())
                ? List.of(UUID.randomUUID())
                : participantNodeIds;

        List<CheckpointRecord> records = new ArrayList<>();
        for (int rank = 0; rank < nodes.size(); rank++) {
            UUID nodeId = nodes.get(rank);
            String idemKey = "gang-" + epoch + "-" + stepNumber + "-rank-" + rank;
            CheckpointRecord record = checkpointManager.createAndVerifyCheckpoint(
                    new CheckpointManager.CreateCheckpointCommand(
                            workloadId,
                            tenantId,
                            nodeId,
                            idemKey,
                            epoch,
                            stepNumber,
                            null,
                            null,
                            0L
                    )
            );
            records.add(record);
        }

        boolean allVerified = !records.isEmpty() && records.stream()
                .allMatch(r -> "VERIFIED".equalsIgnoreCase(r.getStatus()));
        return new DistributedCheckpointResult(workloadId, epoch, stepNumber, allVerified, records);
    }
}