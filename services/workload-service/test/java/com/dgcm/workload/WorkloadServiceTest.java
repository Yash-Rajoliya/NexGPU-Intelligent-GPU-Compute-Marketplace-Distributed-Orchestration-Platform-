package com.dgcm.workload;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import com.dgcm.workload.api.model.WorkloadResponse;
import com.dgcm.workload.domain.Workload;
import com.dgcm.workload.domain.WorkloadPriority;
import com.dgcm.workload.domain.WorkloadStatus;
import com.dgcm.workload.repository.WorkloadRepository;
import com.dgcm.workload.service.WorkloadService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WorkloadServiceTest {

    @Mock
    private WorkloadRepository workloadRepository;

    @Test
    void getReturnsTenantScopedWorkload() {
        UUID workloadId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();

        Workload workload = new Workload();

        workload.setTenantId(tenantId);
        workload.setName("training-job");
        workload.setContainerImage("pytorch:latest");
        workload.setStatus(WorkloadStatus.QUEUED);
        workload.setPriority(WorkloadPriority.NORMAL);
        workload.setGpuCount(2);
        workload.setGpuMemoryMb(48_000);
        workload.setCpuMillicores(8000);
        workload.setMemoryMb(32_768);
        workload.setStorageMb(100_000);

        when(workloadRepository.findByIdAndTenantId(
            workloadId,
            tenantId))
            .thenReturn(Optional.of(workload));

        WorkloadService service =
            new WorkloadService(workloadRepository);

        WorkloadResponse response =
            service.get(workloadId, tenantId);

        assertEquals(
            tenantId,
            response.tenantId());

        assertEquals(
            "training-job",
            response.name());

        assertEquals(
            2,
            response.gpuCount());
    }
}