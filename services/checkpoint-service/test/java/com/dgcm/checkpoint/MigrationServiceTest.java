package com.dgcm.checkpoint;

import com.dgcm.checkpoint.domain.Checkpoint;
import com.dgcm.checkpoint.domain.CheckpointStatus;
import com.dgcm.checkpoint.domain.Migration;
import com.dgcm.checkpoint.domain.MigrationStatus;
import com.dgcm.checkpoint.repository.CheckpointRepository;
import com.dgcm.checkpoint.repository.MigrationRepository;
import com.dgcm.checkpoint.service.CheckpointEventPublisher;
import com.dgcm.checkpoint.service.MigrationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MigrationServiceTest {

    @Mock CheckpointRepository checkpoints;
    @Mock MigrationRepository migrations;
    @Mock CheckpointEventPublisher events;

    @InjectMocks MigrationService service;

    @Test
    void requestCreatesMigrationForAvailableCheckpoint() {
        UUID tenant = UUID.randomUUID();
        UUID workload = UUID.randomUUID();
        UUID checkpointId = UUID.randomUUID();

        Checkpoint checkpoint = Checkpoint.create(
                checkpointId, tenant, workload, "object-key", 10,
                "a".repeat(64));
        checkpoint.markUploading();
        checkpoint.markAvailable();

        when(checkpoints.findByIdAndTenantId(checkpointId, tenant))
                .thenReturn(Optional.of(checkpoint));
        when(migrations.save(any(Migration.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Migration result = service.request(
                tenant, workload, checkpointId,
                UUID.randomUUID(), UUID.randomUUID());

        assertEquals(MigrationStatus.REQUESTED, result.getStatus());
        verify(events).publishMigrationRequested(result);
    }

    @Test
    void requestRejectsCheckpointForDifferentWorkload() {
        UUID tenant = UUID.randomUUID();
        UUID checkpointId = UUID.randomUUID();

        Checkpoint checkpoint = Checkpoint.create(
                checkpointId, tenant, UUID.randomUUID(),
                "object-key", 10, "b".repeat(64));
        checkpoint.markUploading();
        checkpoint.markAvailable();

        when(checkpoints.findByIdAndTenantId(checkpointId, tenant))
                .thenReturn(Optional.of(checkpoint));

        assertThrows(IllegalArgumentException.class,
                () -> service.request(
                        tenant, UUID.randomUUID(), checkpointId,
                        UUID.randomUUID(), UUID.randomUUID()));

        verify(migrations, never()).save(any());
    }
}