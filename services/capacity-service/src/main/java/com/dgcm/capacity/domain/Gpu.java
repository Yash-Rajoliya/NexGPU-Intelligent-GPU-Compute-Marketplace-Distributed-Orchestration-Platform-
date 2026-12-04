package com.dgcm.capacity.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "gpus",
       indexes = {
           @Index(name = "idx_gpu_cluster_status", columnList = "cluster_id,status"),
           @Index(name = "idx_gpu_model_status", columnList = "model,status")
       },
       uniqueConstraints = @UniqueConstraint(
           name = "uq_gpu_cluster_node_index",
           columnNames = {"cluster_id", "node_name", "device_index"}))
public class Gpu {
    public enum Status { AVAILABLE, ALLOCATED, DRAINING, UNHEALTHY, OFFLINE }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "provider_id", nullable = false)
    private UUID providerId;

    @Column(name = "cluster_id", nullable = false)
    private UUID clusterId;

    @Column(name = "node_name", nullable = false, length = 120)
    private String nodeName;

    @Column(name = "device_index", nullable = false)
    private int deviceIndex;

    @Column(nullable = false, length = 120)
    private String vendor;

    @Column(nullable = false, length = 120)
    private String model;

    @Column(name = "memory_mib", nullable = false)
    private long memoryMiB;

    @Column(name = "driver_version", length = 80)
    private String driverVersion;

    @Column(name = "cuda_version", length = 80)
    private String cudaVersion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.AVAILABLE;

    @Column(name = "registered_at", nullable = false, updatable = false)
    private Instant registeredAt = Instant.now();

    @Version
    @JsonIgnore
    private long version;

    protected Gpu() {}

    public static Gpu create(UUID providerId, UUID clusterId, String nodeName,
            int deviceIndex, String vendor, String model, long memoryMiB,
            String driverVersion, String cudaVersion) {
        if (deviceIndex < 0 || memoryMiB <= 0) {
            throw new IllegalArgumentException("Invalid GPU index or memory");
        }
        Gpu gpu = new Gpu();
        gpu.providerId = providerId;
        gpu.clusterId = clusterId;
        gpu.nodeName = nodeName;
        gpu.deviceIndex = deviceIndex;
        gpu.vendor = vendor;
        gpu.model = model;
        gpu.memoryMiB = memoryMiB;
        gpu.driverVersion = driverVersion;
        gpu.cudaVersion = cudaVersion;
        return gpu;
    }

    public void drain() {
        if (status == Status.ALLOCATED) {
            status = Status.DRAINING;
        } else if (status == Status.AVAILABLE) {
            status = Status.DRAINING;
        }
    }

    public void enable() {
        if (status == Status.UNHEALTHY || status == Status.OFFLINE) {
            throw new IllegalStateException(
                    "An unhealthy or offline GPU cannot be enabled without a health check");
        }
        status = Status.AVAILABLE;
    }

    public void markUnhealthy() { status = Status.UNHEALTHY; }

    public UUID getId() { return id; }
    public UUID getProviderId() { return providerId; }
    public UUID getClusterId() { return clusterId; }
    public String getNodeName() { return nodeName; }
    public int getDeviceIndex() { return deviceIndex; }
    public String getVendor() { return vendor; }
    public String getModel() { return model; }
    public long getMemoryMiB() { return memoryMiB; }
    public String getDriverVersion() { return driverVersion; }
    public String getCudaVersion() { return cudaVersion; }
    public Status getStatus() { return status; }
    public Instant getRegisteredAt() { return registeredAt; }
}