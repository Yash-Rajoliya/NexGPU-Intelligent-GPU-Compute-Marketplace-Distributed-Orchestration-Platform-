package com.dgcm.capacity.service;

import com.dgcm.capacity.api.model.CapacityResponse;
import com.dgcm.capacity.domain.Cluster;
import com.dgcm.capacity.domain.Gpu;
import com.dgcm.capacity.domain.GpuHealth;
import com.dgcm.capacity.exception.ClusterNotFoundException;
import com.dgcm.capacity.repository.ClusterRepository;
import com.dgcm.capacity.repository.GpuRepository;
import com.dgcm.capacity.repository.ReservationRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CapacityService {
    private final ClusterRepository clusters;
    private final GpuRepository gpus;
    private final ReservationRepository reservations;
    private final HealthMonitoringService health;

    public CapacityService(ClusterRepository clusters, GpuRepository gpus,
            ReservationRepository reservations, HealthMonitoringService health) {
        this.clusters = clusters;
        this.gpus = gpus;
        this.reservations = reservations;
        this.health = health;
    }

    @Transactional(readOnly = true)
    public CapacityResponse getClusterCapacity(UUID clusterId) {
        Cluster cluster = clusters.findById(clusterId)
                .orElseThrow(() -> new ClusterNotFoundException(clusterId));
        List<Gpu> inventory = gpus.findAllByClusterId(clusterId);

        int total = inventory.size();
        int available = (int) inventory.stream()
                .filter(g -> g.getStatus() == Gpu.Status.AVAILABLE)
                .count();
        int allocated = (int) inventory.stream()
                .filter(g -> g.getStatus() == Gpu.Status.ALLOCATED)
                .count();
        int unhealthy = (int) inventory.stream()
                .filter(g -> g.getStatus() == Gpu.Status.UNHEALTHY
                        || g.getStatus() == Gpu.Status.OFFLINE)
                .count();

        return new CapacityResponse(
                cluster.getId(), null, cluster.getRegion(),
                total, available, allocated, unhealthy, Instant.now());
    }

    @Transactional(readOnly = true)
    public CapacityResponse getCapacity(String gpuModel, String region) {
        List<Cluster> candidates = region == null || region.isBlank()
                ? clusters.findAll()
                : clusters.findAllByRegionAndStatus(region, Cluster.Status.READY);

        List<UUID> clusterIds = candidates.stream()
                .filter(c -> c.getStatus() == Cluster.Status.READY)
                .map(Cluster::getId)
                .toList();

        List<Gpu> inventory = clusterIds.isEmpty()
                ? List.of()
                : gpuModel == null || gpuModel.isBlank()
                    ? clusterIds.stream()
                        .flatMap(id -> gpus.findAllByClusterId(id).stream())
                        .toList()
                    : gpus.findAllByModelAndStatusAndClusterIdIn(
                        gpuModel, Gpu.Status.AVAILABLE, clusterIds);

        int total = inventory.size();
        int available = (int) inventory.stream()
                .filter(g -> g.getStatus() == Gpu.Status.AVAILABLE).count();
        int allocated = (int) inventory.stream()
                .filter(g -> g.getStatus() == Gpu.Status.ALLOCATED).count();
        int unhealthy = (int) inventory.stream()
                .filter(g -> g.getStatus() == Gpu.Status.UNHEALTHY
                        || g.getStatus() == Gpu.Status.OFFLINE).count();

        return new CapacityResponse(
                null, gpuModel, region, total, available,
                allocated, unhealthy, Instant.now());
    }
}