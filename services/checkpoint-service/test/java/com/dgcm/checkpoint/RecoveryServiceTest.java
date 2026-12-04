package com.dgcm.checkpoint;

import com.dgcm.checkpoint.client.WorkloadClient;
import com.dgcm.checkpoint.domain.Checkpoint;
import com.dgcm.checkpoint.domain.CheckpointStatus;
import com.dgcm.checkpoint.repository.CheckpointRepository;
import com.dgcm.checkpoint.service.CheckpointEventPublisher;
import com.dgcm.checkpoint.service.CheckpointService;
import com.dgcm.checkpoint.service.RecoveryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecoveryServiceTest {

    @Mock CheckpointRepository checkpoints;
    @Mock CheckpointService checkpointService;
    @Mock WorkloadClient workloadClient;
    @Mock CheckpointEventPublisher events;

    @InjectMocks RecoveryService service;

    @Test
    void recoverRequestsRestoreAndReturnsOperationId() {
        UUID tenant = UUID.randomUUID();
        UUID workload = UUID.randomUUID();
        UUID checkpointId = UUID.randomUUID();

        Checkpoint checkpoint = Checkpoint.create(
                checkpointId, tenant, workload,
                "object-key", 8, "c".repeat(64));
        checkpoint.markUploading();
        checkpoint.markAvailable();

        when(checkpoints.findByIdAndTenantId(checkpointId, tenant))
                .thenReturn(Optional.of(checkpoint));
        when(checkpointService.download(tenant, checkpointId))
                .thenReturn(new byte[]{1, 2, 3});
        when(workloadClient.restore(tenant, workload, new byte[]{1, 2, 3}))
                .thenReturn("operation-123");

        RecoveryService.RecoveryResult result =
                service.recover(tenant, checkpointId);

        assertEquals("operation-123", result.recoveryOperationId());
        assertEquals("REQUESTED", result.status());
        verify(events).publishRecoveryStarted(checkpoint);
    }

    @Test
    void recoverRejectsUnavailableCheckpoint() {
        UUID tenant = UUID.randomUUID();
        UUID checkpointId = UUID.randomUUID();

        Checkpoint checkpoint = Checkpoint.create(
                checkpointId, tenant, UUID.randomUUID(),
                "object-key", 8, "d".repeat(64));

        when(checkpoints.findByIdAndTenantId(checkpointId, tenant))
                .thenReturn(Optional.of(checkpoint));

        assertThrows(IllegalStateException.class,
                () -> service.recover(tenant, checkpointId));

        verifyNoInteractions(workloadClient);
    }
}