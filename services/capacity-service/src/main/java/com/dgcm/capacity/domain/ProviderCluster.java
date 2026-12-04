package com.dgcm.capacity.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(
    name = "provider_clusters",
    indexes = {
        @Index(name = "idx_clusters_provider_id", columnList = "provider_id"),
        @Index(name = "idx_clusters_region_status", columnList = "region_code, status")
    }
)
public class ProviderCluster {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "provider_id", nullable = false)
    private UUID providerId;

    @Column(name = "cluster_key", nullable = false, unique = true, length = 128)
    private String clusterKey;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(name = "region_code", nullable = false, length = 64)
    private String regionCode;

    @Column(name = "gpu_model", nullable = false, length = 255)
    private String gpuModel;

    @Column(name = "total_nodes", nullable = false)
    private int totalNodes;

    @Column(name = "healthy_nodes", nullable = false)
    private int healthyNodes;

    @Column(name = "total_gpus", nullable = false)
    private int totalGpus;

    @Column(name = "available_gpus", nullable = false)
    private int availableGpus;

    @Column(nullable = false, length = 32)
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @PrePersist
    void onCreate() {
        if (clusterKey != null) {
            clusterKey = clusterKey.trim().toLowerCase(Locale.ROOT);
        }
        if (regionCode != null) {
            regionCode = regionCode.trim().toLowerCase(Locale.ROOT);
        }
        if (status == null || status.isBlank()) {
            status = "ACTIVE";
        } else {
            status = status.trim().toUpperCase(Locale.ROOT);
        }
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        if (regionCode != null) {
            regionCode = regionCode.trim().toLowerCase(Locale.ROOT);
        }
        if (status != null && !status.isBlank()) {
            status = status.trim().toUpperCase(Locale.ROOT);
        }
        updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getProviderId() {
        return providerId;
    }

    public String getClusterKey() {
        return clusterKey;
    }

    public String getName() {
        return name;
    }

    public String getRegionCode() {
        return regionCode;
    }

    public String getGpuModel() {
        return gpuModel;
    }

    public int getTotalNodes() {
        return totalNodes;
    }

    public int getHealthyNodes() {
        return healthyNodes;
    }

    public int getTotalGpus() {
        return totalGpus;
    }

    public int getAvailableGpus() {
        return availableGpus;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public long getVersion() {
        return version;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setProviderId(UUID providerId) {
        this.providerId = providerId;
    }

    public void setClusterKey(String clusterKey) {
        this.clusterKey = clusterKey;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setRegionCode(String regionCode) {
        this.regionCode = regionCode;
    }

    public void setGpuModel(String gpuModel) {
        this.gpuModel = gpuModel;
    }

    public void setTotalNodes(int totalNodes) {
        this.totalNodes = Math.max(0, totalNodes);
    }

    public void setHealthyNodes(int healthyNodes) {
        this.healthyNodes = Math.max(0, healthyNodes);
    }

    public void setTotalGpus(int totalGpus) {
        this.totalGpus = Math.max(0, totalGpus);
    }

    public void setAvailableGpus(int availableGpus) {
        this.availableGpus = Math.max(0, availableGpus);
    }

    public void setStatus(String status) {
        this.status = status;
    }
}