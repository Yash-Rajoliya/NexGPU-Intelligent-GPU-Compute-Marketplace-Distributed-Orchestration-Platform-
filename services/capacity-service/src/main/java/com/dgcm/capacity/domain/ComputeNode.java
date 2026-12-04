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
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "compute_nodes",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_nodes_cluster_node_name", columnNames = {"cluster_id", "node_name"})
    },
    indexes = {
        @Index(name = "idx_nodes_cluster_id", columnList = "cluster_id"),
        @Index(name = "idx_nodes_health_status", columnList = "health_status, allocatable")
    }
)
public class ComputeNode {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "cluster_id", nullable = false)
    private UUID clusterId;

    @Column(name = "provider_id", nullable = false)
    private UUID providerId;

    @Column(name = "node_name", nullable = false, length = 128)
    private String nodeName;

    @Column(name = "region_code", nullable = false, length = 64)
    private String regionCode;

    @Column(name = "gpu_model", nullable = false, length = 255)
    private String gpuModel;

    @Column(name = "gpu_count", nullable = false)
    private int gpuCount;

    @Column(name = "available_gpus", nullable = false)
    private int availableGpus;

    @Column(name = "cpu_cores", nullable = false)
    private int cpuCores;

    @Column(name = "memory_mb", nullable = false)
    private long memoryMb;

    @Column(name = "health_status", nullable = false, length = 32)
    private String healthStatus = "HEALTHY";

    @Column(name = "health_score", nullable = false)
    private double healthScore = 100.0;

    @Column(nullable = false)
    private boolean allocatable = true;

    @Column(name = "last_heartbeat_at")
    private Instant lastHeartbeatAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @PrePersist
    void onCreate() {
        if (healthStatus == null || healthStatus.isBlank()) {
            healthStatus = "HEALTHY";
        } else {
            healthStatus = healthStatus.trim().toUpperCase();
        }
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        if (healthStatus != null && !healthStatus.isBlank()) {
            healthStatus = healthStatus.trim().toUpperCase();
        }
        updatedAt = Instant.now();
    }

    public boolean isHealthy() {
        return ("HEALTHY".equalsIgnoreCase(healthStatus) || "DEGRADED".equalsIgnoreCase(healthStatus)) && allocatable;
    }

    public boolean isUnhealthy() {
        return "UNHEALTHY".equalsIgnoreCase(healthStatus) || "OFFLINE".equalsIgnoreCase(healthStatus);
    }

    public UUID getId() {
        return id;
    }

    public UUID getClusterId() {
        return clusterId;
    }

    public UUID getProviderId() {
        return providerId;
    }

    public String getNodeName() {
        return nodeName;
    }

    public String getRegionCode() {
        return regionCode;
    }

    public String getGpuModel() {
        return gpuModel;
    }

    public int getGpuCount() {
        return gpuCount;
    }

    public int getAvailableGpus() {
        return availableGpus;
    }

    public int getCpuCores() {
        return cpuCores;
    }

    public long getMemoryMb() {
        return memoryMb;
    }

    public String getHealthStatus() {
        return healthStatus;
    }

    public double getHealthScore() {
        return healthScore;
    }

    public boolean isAllocatable() {
        return allocatable;
    }

    public Instant getLastHeartbeatAt() {
        return lastHeartbeatAt;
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

    public void setClusterId(UUID clusterId) {
        this.clusterId = clusterId;
    }

    public void setProviderId(UUID providerId) {
        this.providerId = providerId;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public void setRegionCode(String regionCode) {
        this.regionCode = regionCode;
    }

    public void setGpuModel(String gpuModel) {
        this.gpuModel = gpuModel;
    }

    public void setGpuCount(int gpuCount) {
        this.gpuCount = Math.max(0, gpuCount);
    }

    public void setAvailableGpus(int availableGpus) {
        this.availableGpus = Math.max(0, availableGpus);
    }

    public void setCpuCores(int cpuCores) {
        this.cpuCores = cpuCores;
    }

    public void setMemoryMb(long memoryMb) {
        this.memoryMb = memoryMb;
    }

    public void setHealthStatus(String healthStatus) {
        this.healthStatus = healthStatus;
    }

    public void setHealthScore(double healthScore) {
        this.healthScore = healthScore;
    }

    public void setAllocatable(boolean allocatable) {
        this.allocatable = allocatable;
    }

    public void setLastHeartbeatAt(Instant lastHeartbeatAt) {
        this.lastHeartbeatAt = lastHeartbeatAt;
    }
}