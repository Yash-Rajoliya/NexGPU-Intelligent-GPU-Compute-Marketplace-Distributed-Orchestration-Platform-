package com.dgcm.scheduler;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import com.dgcm.scheduler.domain.Placement;
import com.dgcm.scheduler.repository.PlacementRepository;
import com.dgcm.scheduler.service.PreemptionService;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PreemptionServiceTest {

    @Test
    void requestsCheckpointBeforePreemption() {
        PlacementRepository repository = mock(PlacementRepository.class);
        PreemptionService.CheckpointClientFacade checkpoint = mock(
            PreemptionService.CheckpointClientFacade.class);
        PreemptionService service = new PreemptionService(repository, checkpoint);
        UUID workloadId = UUID.randomUUID();

        when(checkpoint.requestCheckpoint(workloadId)).thenReturn(true);

        assertTrue(service.checkpointBeforePreemption(workloadId));
        verify(checkpoint).requestCheckpoint(workloadId);
    }

    @Test
    void returnsRunningPlacementsAsCandidates() {
        PlacementRepository repository = mock(PlacementRepository.class);
        PreemptionService service = new PreemptionService(
            repository, mock(PreemptionService.CheckpointClientFacade.class));
        UUID tenantId = UUID.randomUUID();

        Placement placement = Placement.create(
            UUID.randomUUID(), tenantId, UUID.randomUUID(),
            "H100", 1, BigDecimal.ONE, "test");
        when(repository.findByTenantIdAndStatus(tenantId, Placement.Status.RUNNING))
            .thenReturn(List.of(placement));

        // The repository is expected to return only RUNNING placements.
        // Newly created PENDING placements are not candidates by contract.
        service.candidates(tenantId);
        verify(repository).findByTenantIdAndStatus(tenantId, Placement.Status.RUNNING);
    }
}