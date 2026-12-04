package com.dgcm.checkpoint.checkpoint;

import com.dgcm.checkpoint.storage.ArtifactRepository;
import com.dgcm.checkpoint.storage.CheckpointRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

@Service
public class CheckpointMetadataService {

    private final CheckpointRepository checkpointRepository;
    private final ArtifactRepository artifactRepository;

    public CheckpointMetadataService(
            CheckpointRepository checkpointRepository,
            ArtifactRepository artifactRepository
    ) {
        this.checkpointRepository = checkpointRepository;
        this.artifactRepository = artifactRepository;
    }

    @Transactional(readOnly = true)
    public CheckpointRepository.CheckpointRecord getCheckpoint(UUID checkpointId) {
        return checkpointRepository.findById(checkpointId)
                .orElseThrow(() -> new NoSuchElementException("Checkpoint not found: " + checkpointId));
    }

    @Transactional(readOnly = true)
    public List<CheckpointRepository.CheckpointRecord> listByWorkload(UUID workloadId) {
        return checkpointRepository.findByWorkloadIdOrderByEpochDescCreatedAtDesc(workloadId);
    }

    @Transactional(readOnly = true)
    public Optional<CheckpointRepository.CheckpointRecord> findLatestVerified(UUID workloadId) {
        return checkpointRepository.findFirstByWorkloadIdAndStatusOrderByEpochDescCreatedAtDesc(
                workloadId,
                "VERIFIED"
        );
    }

    @Transactional(readOnly = true)
    public List<ArtifactRepository.CheckpointArtifact> listArtifacts(UUID checkpointId) {
        return artifactRepository.findByCheckpointIdOrderByShardIndexAsc(checkpointId);
    }
}