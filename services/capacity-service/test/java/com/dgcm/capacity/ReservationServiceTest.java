package com.dgcm.capacity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.dgcm.capacity.domain.Cluster;
import com.dgcm.capacity.domain.Gpu;
import com.dgcm.capacity.domain.CapacityReservation;
import com.dgcm.capacity.repository.ClusterRepository;
import com.dgcm.capacity.repository.GpuRepository;
import com.dgcm.capacity.repository.ReservationRepository;
import com.dgcm.capacity.service.CapacityEventPublisher;
import com.dgcm.capacity.service.ReservationService;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReservationServiceTest {
    private ReservationRepository reservations;
    private ClusterRepository clusters;
    private GpuRepository gpus;
    private CapacityEventPublisher events;
    private ReservationService service;

    @BeforeEach
    void setUp() {
        reservations = mock(ReservationRepository.class);
        clusters = mock(ClusterRepository.class);
        gpus = mock(GpuRepository.class);
        events = mock(CapacityEventPublisher.class);
        service = new ReservationService(reservations, clusters, gpus, events);
    }

    @Test
    void createsReservationWhenCapacityIsAvailable() {
        UUID providerId = UUID.randomUUID();
        UUID clusterId = UUID.randomUUID();
        UUID workloadId = UUID.randomUUID();
        Cluster cluster = Cluster.create(
                providerId, "cluster-a", "ap-south-1",
                "zone-a", 32000, 131072, Map.of());

        when(clusters.findById(clusterId)).thenReturn(Optional.of(cluster));
        when(gpus.findAllByClusterIdAndStatus(
                clusterId, Gpu.Status.AVAILABLE)).thenReturn(List.of(
                Gpu.create(providerId, clusterId, "node-a", 0,
                        "NVIDIA", "H100", 81920, "550", "12.4"),
                Gpu.create(providerId, clusterId, "node-a", 1,
                        "NVIDIA", "H100", 81920, "550", "12.4")));
        when(reservations.save(any(CapacityReservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CapacityReservation result = service.reserve(
                workloadId, providerId, clusterId, 2,
                Instant.now().plusSeconds(120));

        assertEquals(2, result.getGpuCount());
        assertEquals(CapacityReservation.Status.HELD, result.getStatus());
        verify(events).publish(
                eq("capacity.reservation.created"), any(), anyMap());
    }

    @Test
    void rejectsReservationWhenCapacityIsInsufficient() {
        UUID providerId = UUID.randomUUID();
        UUID clusterId = UUID.randomUUID();
        Cluster cluster = Cluster.create(
                providerId, "cluster-a", "ap-south-1",
                "zone-a", 32000, 131072, Map.of());

        when(clusters.findById(clusterId)).thenReturn(Optional.of(cluster));
        when(gpus.findAllByClusterIdAndStatus(
                clusterId, Gpu.Status.AVAILABLE)).thenReturn(List.of());

        assertThrows(IllegalStateException.class, () -> service.reserve(
                UUID.randomUUID(), providerId, clusterId, 1,
                Instant.now().plusSeconds(120)));

        verify(reservations, never()).save(any());
    }
}