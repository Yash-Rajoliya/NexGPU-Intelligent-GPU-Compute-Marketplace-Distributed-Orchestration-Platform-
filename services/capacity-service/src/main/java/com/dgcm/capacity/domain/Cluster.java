package com.dgcm.capacity.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "clusters",
       indexes = @Index(name = "idx_cluster_provider_status",
               columnList = "provider_id,status"))
public class Cluster {
    public enum Status { PROVISIONING, READY, DEGRADED, DRAINING, OFFLINE }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "provider_id", nullable = false)
    private UUID providerId;

    @Column(name = "cluster_key", nullable = false, length = 120)
    private String clusterKey;

    @Column(nullable = false, length = 120)
    private String region;

    @Column(name = "availability_zone", length = 120)
    private String availabilityZone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.PROVISIONING;

    @Column(name = "total_cpu_millicores", nullable = false)
    private int totalCpuMilliCores;

    @Column(name = "total_memory_mib", nullable = false)
    private long totalMemoryMiB;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private Map<String, String> labels = Map.of();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Version
    @JsonIgnore
    private long version;

    protected Cluster() {}

    public static Cluster create(UUID providerId, String clusterKey,
            String region, String availabilityZone, int cpuMilliCores,
            long memoryMiB, Map<String, String> labels) {
        if (cpuMilliCores < 0 || memoryMiB < 0) {
            throw new IllegalArgumentException("Cluster resources cannot be negative");
        }
        Cluster cluster = new Cluster();
        cluster.providerId = providerId;
        cluster.clusterKey = clusterKey;
        cluster.region = region;
        cluster.availabilityZone = availabilityZone;
        cluster.totalCpuMilliCores = cpuMilliCores;
        cluster.totalMemoryMiB = memoryMiB;
        cluster.labels = labels == null ? Map.of() : Map.copyOf(labels);
        return cluster;
    }

    public void update(String region, String availabilityZone,
                       int cpuMilliCores, long memoryMiB,
                       Map<String, String> labels) {
        if (cpuMilliCores < 0 || memoryMiB < 0) {
            throw new IllegalArgumentException("Cluster resources cannot be negative");
        }
        this.region = region;
        this.availabilityZone = availabilityZone;
        this.totalCpuMilliCores = cpuMilliCores;
        this.totalMemoryMiB = memoryMiB;
        this.labels = labels == null ? Map.of() : Map.copyOf(labels);
    }

    public UUID getId() { return id; }
    public UUID getProviderId() { return providerId; }
    public String getClusterKey() { return clusterKey; }
    public String getRegion() { return region; }
    public String getAvailabilityZone() { return availabilityZone; }
    public Status getStatus() { return status; }
    public int getTotalCpuMilliCores() { return totalCpuMilliCores; }
    public long getTotalMemoryMiB() { return totalMemoryMiB; }
    public Map<String, String> getLabels() { return labels; }
    public Instant getCreatedAt() { return createdAt; }
}