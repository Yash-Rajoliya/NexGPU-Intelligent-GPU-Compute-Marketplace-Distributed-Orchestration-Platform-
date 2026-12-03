package com.dgcm.workload.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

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

    @Column(name = "submitted_at", nullable = false, updatable = false)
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
        if (status == null) {
            status = WorkloadStatus.SUBMITTED;
        }
        if (priority == null) {
            priority = WorkloadPriority.NORMAL;
        }
    }

    @PreUpdate
    void onUpdate() {
        if (status != null && status.isTerminal() && completedAt == null) {
            completedAt = Instant.now();
        }
    }

    public boolean canTransitionTo(WorkloadStatus target) {
        if (target == null || this.status == null) {
            return false;
        }
        if (this.status == target) {
            return true;
        }
        return this.status.canTransitionTo(target);
    }

    public boolean isTerminal() {
        return status != null && status.isTerminal();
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

    public void setId(UUID id) {
        this.id = id;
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
```[cite: 24]

`services/workload-service/src/main/java/com/dgcm/workload/domain/WorkloadSpec.java`

```java
package com.dgcm.workload.domain;

import com.dgcm.workload.api.model.WorkloadSubmitRequest;
import com.dgcm.workload.exception.InvalidWorkloadException;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record WorkloadSpec(
        String name,
        String containerImage,
        List<String> command,
        List<String> args,
        Map<String, String> environment,
        WorkloadPriority priority,
        int gpuCount,
        long gpuMemoryMb,
        int cpuMillicores,
        long memoryMb,
        long storageMb,
        Instant deadline,
        Integer maxRuntimeMinutes,
        boolean preemptible,
        boolean checkpointEnabled
) {
    public static WorkloadSpec fromRequest(WorkloadSubmitRequest request) {
        if (request == null) {
            throw new InvalidWorkloadException("Workload submit request must not be null");
        }
        return new WorkloadSpec(
                request.name() != null ? request.name().trim() : null,
                request.containerImage() != null ? request.containerImage().trim() : null,
                request.command() != null ? List.copyOf(request.command()) : List.of(),
                request.args() != null ? List.copyOf(request.args()) : List.of(),
                request.environment() != null ? Map.copyOf(request.environment()) : Map.of(),
                request.priority() != null ? request.priority() : WorkloadPriority.NORMAL,
                request.gpuCount(),
                request.gpuMemoryMb(),
                request.cpuMillicores(),
                request.memoryMb(),
                request.storageMb(),
                request.deadline(),
                request.maxRuntimeMinutes(),
                request.preemptible(),
                request.checkpointEnabled()
        );
    }

    public void validateBasicStructure() {
        if (name == null || name.isBlank()) {
            throw new InvalidWorkloadException("Workload name must not be blank");
        }
        if (name.length() > 128 || !name.matches("^[a-zA-Z0-9._-]+$")) {
            throw new InvalidWorkloadException(
                    "Workload name must be 1-128 chars containing only letters, digits, '.', '_', or '-'"
            );
        }
        if (containerImage == null || containerImage.isBlank()) {
            throw new InvalidWorkloadException("Container image must not be blank");
        }
        if (containerImage.length() > 512) {
            throw new InvalidWorkloadException("Container image exceeds maximum length of 512 characters");
        }
        if (deadline != null && !deadline.isAfter(Instant.now())) {
            throw new InvalidWorkloadException("Workload deadline must be in the future");
        }
        if (maxRuntimeMinutes != null && maxRuntimeMinutes <= 0) {
            throw new InvalidWorkloadException("maxRuntimeMinutes must be greater than 0");
        }
    }
}