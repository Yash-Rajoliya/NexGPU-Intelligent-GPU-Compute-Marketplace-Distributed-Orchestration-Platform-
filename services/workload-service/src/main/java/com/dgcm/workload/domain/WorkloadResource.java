package com.dgcm.workload.domain;

import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(
    name = "workload_resources",
    indexes = {
        @Index(
            name = "idx_workload_resources_workload",
            columnList = "workload_id")
    }
)
public class WorkloadResource {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "workload_id", nullable = false, unique = true)
    private UUID workloadId;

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

    public UUID getId() {
        return id;
    }

    public UUID getWorkloadId() {
        return workloadId;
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

    public void setWorkloadId(UUID workloadId) {
        this.workloadId = workloadId;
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
}