package com.dgcm.capacity.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "capacity_snapshots",
    indexes = {
        @Index(name = "idx_snapshots_region_model", columnList = "region_code, gpu_model, captured_at")
    }
)
public class CapacitySnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "region_code", nullable = false, length = 64)
    private String regionCode;

    @Column(name = "gpu_model", nullable = false, length = 255)
    private String gpuModel;

    @Column(name = "total_gpus", nullable = false)
    private int totalGpus;

    @Column(name = "available_gpus", nullable = false)
    private int availableGpus;

    @Column(name = "reserved_gpus", nullable = false)
    private int reservedGpus;

    @Column(name = "unhealthy_gpus", nullable = false)
    private int unhealthyGpus;

    @Column(name = "utilization_pct", nullable = false)
    private double utilizationPct;

    @Column(name = "captured_at", nullable = false, updatable = false)
    private Instant capturedAt;

    @PrePersist
    void onCreate() {
        if (capturedAt == null) {
            capturedAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public String getRegionCode() {
        return regionCode;
    }

    public String getGpuModel() {
        return gpuModel;
    }

    public int getTotalGpus() {
        return totalGpus;
    }

    public int getAvailableGpus() {
        return availableGpus;
    }

    public int getReservedGpus() {
        return reservedGpus;
    }

    public int getUnhealthyGpus() {
        return unhealthyGpus;
    }

    public double getUtilizationPct() {
        return utilizationPct;
    }

    public Instant getCapturedAt() {
        return capturedAt;
    }

    public void setRegionCode(String regionCode) {
        this.regionCode = regionCode;
    }

    public void setGpuModel(String gpuModel) {
        this.gpuModel = gpuModel;
    }

    public void setTotalGpus(int totalGpus) {
        this.totalGpus = totalGpus;
    }

    public void setAvailableGpus(int availableGpus) {
        this.availableGpus = availableGpus;
    }

    public void setReservedGpus(int reservedGpus) {
        this.reservedGpus = reservedGpus;
    }

    public void setUnhealthyGpus(int unhealthyGpus) {
        this.unhealthyGpus = unhealthyGpus;
    }

    public void setUtilizationPct(double utilizationPct) {
        this.utilizationPct = utilizationPct;
    }

    public void setCapturedAt(Instant capturedAt) {
        this.capturedAt = capturedAt;
    }
}