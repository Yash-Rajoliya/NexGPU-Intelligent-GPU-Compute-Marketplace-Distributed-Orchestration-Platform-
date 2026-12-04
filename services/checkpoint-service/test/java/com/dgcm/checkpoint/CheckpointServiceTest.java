package com.dgcm.checkpoint;

import com.dgcm.checkpoint.client.ObjectStorageClient;
import com.dgcm.checkpoint.domain.Checkpoint;
import com.dgcm.checkpoint.domain.CheckpointStatus;
import com.dgcm.checkpoint.repository.CheckpointRepository;
import com.dgcm.checkpoint.service.CheckpointService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckpointServiceTest {

    @Mock CheckpointRepository checkpoints;
    @Mock ObjectStorageClient storage;

    @InjectMocks CheckpointService service;

    @Test
    void createPersistsMetadataAndUploadsUsingSameObjectKey() throws Exception {
        UUID tenantId = UUID.randomUUID();
        UUID workloadId = UUID.randomUUID();
        byte[] payload = "checkpoint-data".getBytes(StandardCharsets.UTF_8);

        when(checkpoints.save(any(Checkpoint.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Checkpoint result = service.create(tenantId, workloadId, payload);

        assertEquals(CheckpointStatus.AVAILABLE, result.getStatus());
        assertEquals(payload.length, result.getSizeBytes());

        String expectedChecksum = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(payload));
        assertEquals(expectedChecksum, result.getChecksumSha256());

        verify(storage).put(
                eq(result.getObjectKey()), eq(payload), eq(expectedChecksum));
        verify(checkpoints, times(2)).save(any(Checkpoint.class));
    }

    @Test
    void downloadRejectsChecksumMismatch() {
        UUID tenantId = UUID.randomUUID();
        UUID workloadId = UUID.randomUUID();
        UUID checkpointId = UUID.randomUUID();
        byte[] original = "original".getBytes(StandardCharsets.UTF_8);

        String checksum;
        try {
            checksum = HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(original));
        } catch (Exception exception) {
            throw new AssertionError(exception);
        }

        Checkpoint checkpoint = Checkpoint.create(
                checkpointId, tenantId, workloadId,
                "tenant/workload/checkpoint", original.length, checksum);
        checkpoint.markUploading();
        checkpoint.markAvailable();

        when(checkpoints.findByIdAndTenantId(checkpointId, tenantId))
                .thenReturn(Optional.of(checkpoint));
        when(storage.get(checkpoint.getObjectKey()))
                .thenReturn("corrupted".getBytes(StandardCharsets.UTF_8));

        assertThrows(IllegalStateException.class,
                () -> service.download(tenantId, checkpointId));
    }
}