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
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(
    name = "gpu_devices",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_gpus_node_device_index", columnNames = {"node_id", "device_index"})
    },
    indexes = {
        @Index(name = "idx_gpus_node_id", columnList = "node_id"),
        @Index(name = "idx_gpus_model_state", columnList = "gpu_model, allocation_state, health_state")
    }
)
public class GpuDevice {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "node_id", nullable = false)
    private UUID nodeId;

    @Column(name = "cluster_id", nullable = false)
    private UUID clusterId;

    @Column(name = "provider_id", nullable = false)
    private UUID providerId;

    @Column(name = "device_index", nullable = false)
    private int deviceIndex;

    @Column(name = "gpu_uuid", unique = true, length = 128)
    private String gpuUuid;

    @Column(name = "gpu_model", nullable = false, length = 255)
    private String gpuModel;

    @Column(name = "memory_mb", nullable = false)
    private long memoryMb;

    @Column(name = "temperature_celsius")
    private Double temperatureCelsius;

    @Column(name = "power_watts")
    private Double powerWatts;

    @Column(name = "ecc_errors")
    private Long eccErrors = 0L;

    @Column(name = "allocation_state", nullable = false, length = 32)
    private String allocationState = "AVAILABLE";

    @Column(name = "health_state", nullable = false, length = 32)
    private String healthState = "HEALTHY";

    @Column(name = "reserved_workload_id")
    private UUID reservedWorkloadId;

    @Column(name = "last_seen_at")
    private Instant lastSeenAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @PrePersist
    void onCreate() {
        if (gpuUuid != null && !gpuUuid.isBlank()) {
            gpuUuid = gpuUuid.trim().toUpperCase(Locale.ROOT);
        }
        if (gpuModel != null) {
            gpuModel = gpuModel.trim();
        }
        if (allocationState == null || allocationState.isBlank()) {
            allocationState = "AVAILABLE";
        } else {
            allocationState = allocationState.trim().toUpperCase(Locale.ROOT);
        }
        if (healthState == null || healthState.isBlank()) {
            healthState = "HEALTHY";
        } else {
            healthState = healthState.trim().toUpperCase(Locale.ROOT);
        }
        if (eccErrors == null) {
            eccErrors = 0L;
        }
        Instant now = Instant.now();
        if (lastSeenAt == null) {
            lastSeenAt = now;
        }
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        if (gpuUuid != null && !gpuUuid.isBlank()) {
            gpuUuid = gpuUuid.trim().toUpperCase(Locale.ROOT);
        }
        if (allocationState != null && !allocationState.isBlank()) {
            allocationState = allocationState.trim().toUpperCase(Locale.ROOT);
        }
        if (healthState != null && !healthState.isBlank()) {
            healthState = healthState.trim().toUpperCase(Locale.ROOT);
        }
        if (eccErrors == null) {
            eccErrors = 0L;
        }
        updatedAt = Instant.now();
    }

    public boolean isHealthy() {
        return "HEALTHY".equalsIgnoreCase(healthState);
    }

    public boolean isAllocatable() {
        return "AVAILABLE".equalsIgnoreCase(allocationState) && isHealthy();
    }

    public UUID getId() {
        return id;
    }

    public UUID getNodeId() {
        return nodeId;
    }

    public UUID getClusterId() {
        return clusterId;
    }

    public UUID getProviderId() {
        return providerId;
    }

    public int getDeviceIndex() {
        return deviceIndex;
    }

    public String getGpuUuid() {
        return gpuUuid;
    }

    public String getGpuModel() {
        return gpuModel;
    }

    public long getMemoryMb() {
        return memoryMb;
    }

    public Double getTemperatureCelsius() {
        return temperatureCelsius;
    }

    public Double getPowerWatts() {
        return powerWatts;
    }

    public Long getEccErrors() {
        return eccErrors;
    }

    public String getAllocationState() {
        return allocationState;
    }

    public String getHealthState() {
        return healthState;
    }

    public UUID getReservedWorkloadId() {
        return reservedWorkloadId;
    }

    public Instant getLastSeenAt() {
        return lastSeenAt;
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

    public void setNodeId(UUID nodeId) {
        this.nodeId = nodeId;
    }

    public void setClusterId(UUID clusterId) {
        this.clusterId = clusterId;
    }

    public void setProviderId(UUID providerId) {
        this.providerId = providerId;
    }

    public void setDeviceIndex(int deviceIndex) {
        this.deviceIndex = deviceIndex;
    }

    public void setGpuUuid(String gpuUuid) {
        this.gpuUuid = gpuUuid;
    }

    public void setGpuModel(String gpuModel) {
        this.gpuModel = gpuModel;
    }

    public void setMemoryMb(long memoryMb) {
        this.memoryMb = memoryMb;
    }

    public void setTemperatureCelsius(Double temperatureCelsius) {
        this.temperatureCelsius = temperatureCelsius;
    }

    public void setPowerWatts(Double powerWatts) {
        this.powerWatts = powerWatts;
    }

    public void setEccErrors(Long eccErrors) {
        this.eccErrors = eccErrors;
    }

    public void setAllocationState(String allocationState) {
        this.allocationState = allocationState;
    }

    public void setHealthState(String healthState) {
        this.healthState = healthState;
    }

    public void setReservedWorkloadId(UUID reservedWorkloadId) {
        this.reservedWorkloadId = reservedWorkloadId;
    }

    public void setLastSeenAt(Instant lastSeenAt) {
        this.lastSeenAt = lastSeenAt;
    }
}