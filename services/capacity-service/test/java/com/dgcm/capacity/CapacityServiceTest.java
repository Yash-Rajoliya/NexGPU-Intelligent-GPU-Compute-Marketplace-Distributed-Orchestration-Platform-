package com.dgcm.capacity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.dgcm.capacity.api.model.CapacityResponse;
import com.dgcm.capacity.domain.Cluster;
import com.dgcm.capacity.domain.Gpu;
import com.dgcm.capacity.repository.ClusterRepository;
import com.dgcm.capacity.repository.GpuRepository;
import com.dgcm.capacity.repository.ReservationRepository;
import com.dgcm.capacity.service.CapacityService;
import com.dgcm.capacity.service.HealthMonitoringService;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CapacityServiceTest {
    @Test
    void calculatesClusterCapacityFromGpuInventory() {
        UUID clusterId = UUID.randomUUID();
        Cluster cluster = Cluster.create(
                UUID.randomUUID(), "cluster-a", "ap-south-1",
                "zone-a", 32000, 131072, Map.of());

        ClusterRepository clusters = mock(ClusterRepository.class);
        GpuRepository gpus = mock(GpuRepository.class);
        ReservationRepository reservations = mock(ReservationRepository.class);
        HealthMonitoringService health = mock(HealthMonitoringService.class);

        when(clusters.findById(clusterId)).thenReturn(java.util.Optional.of(cluster));
        when(gpus.findAllByClusterId(clusterId)).thenReturn(List.of(
                Gpu.create(UUID.randomUUID(), clusterId, "node-a", 0,
                        "NVIDIA", "H100", 81920, "550", "12.4"),
                Gpu.create(UUID.randomUUID(), clusterId, "node-a", 1,
                        "NVIDIA", "H100", 81920, "550", "12.4")));

        CapacityService service = new CapacityService(
                clusters, gpus, reservations, health);

        CapacityResponse response = service.getClusterCapacity(clusterId);

        assertEquals(2, response.totalGpuCount());
        assertEquals(2, response.availableGpuCount());
        assertEquals(0, response.allocatedGpuCount());
        assertEquals(0, response.unhealthyGpuCount());
    }

    @Test
    void reportsNoCapacityWhenNoReadyClustersMatch() {
        ClusterRepository clusters = mock(ClusterRepository.class);
        GpuRepository gpus = mock(GpuRepository.class);
        ReservationRepository reservations = mock(ReservationRepository.class);
        HealthMonitoringService health = mock(HealthMonitoringService.class);

        when(clusters.findAllByRegionAndStatus(
                "ap-south-1", Cluster.Status.READY)).thenReturn(List.of());

        CapacityService service = new CapacityService(
                clusters, gpus, reservations, health);

        CapacityResponse response =
                service.getCapacity("H100", "ap-south-1");

        assertEquals(0, response.totalGpuCount());
        assertEquals(0, response.availableGpuCount());
    }
}