package com.dgcm.workload.domain;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(
    name = "workloads",
    indexes = {
        @Index(
            name = "idx_workloads_tenant_status",
            columnList = "tenant_id,status"),
        @Index(
            name = "idx_workloads_status_priority",
            columnList = "status,priority"),
        @Index(
            name = "idx_workloads_deadline",
            columnList = "deadline")
    }
)
public class Workload {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(name = "container_image", nullable = false, length = 512)
    private String containerImage;

    @Column(nullable = false, length = 32)
    @Enumerated(EnumType.STRING)
    private WorkloadStatus status = WorkloadStatus.SUBMITTED;

    @Column(nullable = false, length = 32)
    @Enumerated(EnumType.STRING)
    private WorkloadPriority priority = WorkloadPriority.NORMAL;

    @Column(name = "placement_id")
    private UUID placementId;

    @Column(name = "gpu_count", nullable = false)
    private int gpuCount;

    @Column(name = "gpu_memory_mb", nullable = false)
    private long gpuMemoryMb;

    @Column(name = "cpu_millicores", nullable = false)
    private int cpuMillicores;

    @Column(name = "memory_mb", nullable = false)
    private long memoryMb;

    @Column(name = "storage_mb", nullable = false)
    private long storageMb;

    @Column(name = "deadline")
    private Instant deadline;

    @Column(name = "max_runtime_minutes")
    private Integer maxRuntimeMinutes;

    @Column(name = "preemptible", nullable = false)
    private boolean preemptible;

    @Column(name = "checkpoint_enabled", nullable = false)
    private boolean checkpointEnabled;

    @Column(name = "submitted_at", nullable = false)
    private Instant submittedAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "failure_reason", length = 2048)
    private String failureReason;

    @Column(name = "version", nullable = false)
    @Version
    private long version;

    @PrePersist
    void onCreate() {
        if (submittedAt == null) {
            submittedAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public String getName() {
        return name;
    }

    public String getContainerImage() {
        return containerImage;
    }

    public WorkloadStatus getStatus() {
        return status;
    }

    public WorkloadPriority getPriority() {
        return priority;
    }

    public UUID getPlacementId() {
        return placementId;
    }

    public int getGpuCount() {
        return gpuCount;
    }

    public long getGpuMemoryMb() {
        return gpuMemoryMb;
    }

    public int getCpuMillicores() {
        return cpuMillicores;
    }

    public long getMemoryMb() {
        return memoryMb;
    }

    public long getStorageMb() {
        return storageMb;
    }

    public Instant getDeadline() {
        return deadline;
    }

    public Integer getMaxRuntimeMinutes() {
        return maxRuntimeMinutes;
    }

    public boolean isPreemptible() {
        return preemptible;
    }

    public boolean isCheckpointEnabled() {
        return checkpointEnabled;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public long getVersion() {
        return version;
    }

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setContainerImage(String containerImage) {
        this.containerImage = containerImage;
    }

    public void setStatus(WorkloadStatus status) {
        this.status = status;
    }

    public void setPriority(WorkloadPriority priority) {
        this.priority = priority;
    }

    public void setPlacementId(UUID placementId) {
        this.placementId = placementId;
    }

    public void setGpuCount(int gpuCount) {
        this.gpuCount = gpuCount;
    }

    public void setGpuMemoryMb(long gpuMemoryMb) {
        this.gpuMemoryMb = gpuMemoryMb;
    }

    public void setCpuMillicores(int cpuMillicores) {
        this.cpuMillicores = cpuMillicores;
    }

    public void setMemoryMb(long memoryMb) {
        this.memoryMb = memoryMb;
    }

    public void setStorageMb(long storageMb) {
        this.storageMb = storageMb;
    }

    public void setDeadline(Instant deadline) {
        this.deadline = deadline;
    }

    public void setMaxRuntimeMinutes(Integer maxRuntimeMinutes) {
        this.maxRuntimeMinutes = maxRuntimeMinutes;
    }

    public void setPreemptible(boolean preemptible) {
        this.preemptible = preemptible;
    }

    public void setCheckpointEnabled(boolean checkpointEnabled) {
        this.checkpointEnabled = checkpointEnabled;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }
}