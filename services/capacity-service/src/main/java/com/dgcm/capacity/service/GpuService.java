package com.dgcm.capacity.service;

import com.dgcm.capacity.api.model.GpuRequest;
import com.dgcm.capacity.domain.Cluster;
import com.dgcm.capacity.domain.Gpu;
import com.dgcm.capacity.domain.Provider;
import com.dgcm.capacity.exception.ClusterNotFoundException;
import com.dgcm.capacity.exception.GpuNotFoundException;
import com.dgcm.capacity.exception.ProviderNotFoundException;
import com.dgcm.capacity.repository.ClusterRepository;
import com.dgcm.capacity.repository.GpuRepository;
import com.dgcm.capacity.repository.ProviderRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GpuService {
    private final GpuRepository gpus;
    private final ClusterRepository clusters;
    private final ProviderRepository providers;
    private final CapacityEventPublisher events;

    public GpuService(GpuRepository gpus, ClusterRepository clusters,
                      ProviderRepository providers, CapacityEventPublisher events) {
        this.gpus = gpus;
        this.clusters = clusters;
        this.providers = providers;
        this.events = events;
    }

    @Transactional
    public Gpu register(GpuRequest request) {
        Provider provider = providers.findById(request.providerId())
                .orElseThrow(() -> new ProviderNotFoundException(request.providerId()));
        Cluster cluster = clusters.findById(request.clusterId())
                .orElseThrow(() -> new ClusterNotFoundException(request.clusterId()));

        if (!cluster.getProviderId().equals(provider.getId())) {
            throw new IllegalArgumentException(
                    "GPU provider does not own the requested cluster");
        }

        Gpu gpu = gpus.save(Gpu.create(
                request.providerId(), request.clusterId(),
                request.nodeName().trim(), request.deviceIndex(),
                request.vendor().trim(), request.model().trim(),
                request.memoryMiB(), request.driverVersion(),
                request.cudaVersion()));

        events.publish("gpu.registered", gpu.getId(),
                java.util.Map.of(
                        "gpuId", gpu.getId().toString(),
                        "clusterId", gpu.getClusterId().toString(),
                        "model", gpu.getModel()));
        return gpu;
    }

    @Transactional(readOnly = true)
    public Gpu get(UUID id) {
        return gpus.findById(id).orElseThrow(() -> new GpuNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<Gpu> list(UUID clusterId, String model) {
        if (clusterId != null) {
            return gpus.findAllByClusterId(clusterId);
        }
        if (model != null && !model.isBlank()) {
            return gpus.findAllByModelAndStatus(model, Gpu.Status.AVAILABLE);
        }
        return gpus.findAll();
    }

    @Transactional
    public Gpu drain(UUID id) {
        Gpu gpu = gpus.findByIdForUpdate(id)
                .orElseThrow(() -> new GpuNotFoundException(id));
        gpu.drain();
        events.publish("gpu.updated", id,
                java.util.Map.of("gpuId", id.toString(), "status", gpu.getStatus().name()));
        return gpu;
    }

    @Transactional
    public Gpu enable(UUID id) {
        Gpu gpu = gpus.findByIdForUpdate(id)
                .orElseThrow(() -> new GpuNotFoundException(id));
        gpu.enable();
        events.publish("gpu.updated", id,
                java.util.Map.of("gpuId", id.toString(), "status", gpu.getStatus().name()));
        return gpu;
    }
}