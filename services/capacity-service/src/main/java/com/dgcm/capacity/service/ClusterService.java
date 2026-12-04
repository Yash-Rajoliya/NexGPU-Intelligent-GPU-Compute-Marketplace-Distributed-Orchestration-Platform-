package com.dgcm.capacity.service;

import com.dgcm.capacity.api.model.ClusterRequest;
import com.dgcm.capacity.domain.Cluster;
import com.dgcm.capacity.domain.Provider;
import com.dgcm.capacity.exception.ClusterNotFoundException;
import com.dgcm.capacity.exception.ProviderNotFoundException;
import com.dgcm.capacity.repository.ClusterRepository;
import com.dgcm.capacity.repository.ProviderRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClusterService {
    private final ClusterRepository clusters;
    private final ProviderRepository providers;
    private final CapacityEventPublisher events;

    public ClusterService(
            ClusterRepository clusters,
            ProviderRepository providers,
            CapacityEventPublisher events) {
        this.clusters = clusters;
        this.providers = providers;
        this.events = events;
    }

    @Transactional
    public Cluster register(ClusterRequest request) {
        Provider provider = providers.findById(request.providerId())
                .orElseThrow(() -> new ProviderNotFoundException(request.providerId()));

        if (provider.getStatus() == Provider.Status.SUSPENDED
                || provider.getStatus() == Provider.Status.OFFLINE) {
            throw new IllegalStateException("Provider cannot register clusters");
        }

        if (clusters.findByProviderIdAndClusterKey(
                request.providerId(), request.clusterKey()).isPresent()) {
            throw new IllegalArgumentException("Cluster key already exists for provider");
        }

        Cluster cluster = clusters.save(Cluster.create(
                request.providerId(), request.clusterKey().trim(),
                request.region().trim(), request.availabilityZone(),
                request.totalCpuMilliCores(), request.totalMemoryMiB(),
                request.labels()));

        events.publish("cluster.registered", cluster.getId(),
                java.util.Map.of(
                        "clusterId", cluster.getId().toString(),
                        "providerId", cluster.getProviderId().toString(),
                        "region", cluster.getRegion()));
        return cluster;
    }

    @Transactional(readOnly = true)
    public Cluster get(UUID id) {
        return clusters.findById(id)
                .orElseThrow(() -> new ClusterNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<Cluster> list(UUID providerId) {
        return providerId == null
                ? clusters.findAll()
                : clusters.findAllByProviderId(providerId);
    }

    @Transactional
    public Cluster update(UUID id, ClusterRequest request) {
        Cluster cluster = clusters.findById(id)
                .orElseThrow(() -> new ClusterNotFoundException(id));

        if (!cluster.getProviderId().equals(request.providerId())) {
            throw new IllegalArgumentException(
                    "A cluster cannot be reassigned to another provider");
        }

        cluster.update(request.region().trim(), request.availabilityZone(),
                request.totalCpuMilliCores(), request.totalMemoryMiB(),
                request.labels());

        events.publish("cluster.updated", id,
                java.util.Map.of("clusterId", id.toString()));
        return cluster;
    }
}