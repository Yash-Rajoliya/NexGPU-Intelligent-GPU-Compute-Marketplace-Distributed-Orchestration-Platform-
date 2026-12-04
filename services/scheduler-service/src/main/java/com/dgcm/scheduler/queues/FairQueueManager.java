package com.dgcm.scheduler.queues;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class FairQueueManager {

    private final Map<UUID, AtomicInteger> activeGpuAllocationByTenant = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> allocationByWorkload = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> workloadToTenant = new ConcurrentHashMap<>();
    private final Map<UUID, Double> tenantWeight = new ConcurrentHashMap<>();

    public synchronized void setTenantWeight(UUID tenantId, double weight) {
        if (tenantId != null && weight > 0.0 && Double.isFinite(weight)) {
            tenantWeight.put(tenantId, weight);
        }
    }

    public double getTenantWeight(UUID tenantId) {
        if (tenantId == null) {
            return 1.0;
        }
        double w = tenantWeight.getOrDefault(tenantId, 1.0);
        return (w > 0.0 && Double.isFinite(w)) ? w : 1.0;
    }

    public int getAllocatedGpus(UUID tenantId) {
        if (tenantId == null) {
            return 0;
        }
        AtomicInteger counter = activeGpuAllocationByTenant.get(tenantId);
        return counter != null ? Math.max(0, counter.get()) : 0;
    }

    public double getWeightedShareRatio(UUID tenantId) {
        double weight = getTenantWeight(tenantId);
        return (double) getAllocatedGpus(tenantId) / weight;
    }

    public synchronized void recordAllocation(UUID tenantId, int gpus) {
        if (tenantId != null && gpus > 0) {
            activeGpuAllocationByTenant
                    .computeIfAbsent(tenantId, id -> new AtomicInteger(0))
                    .addAndGet(gpus);
        }
    }

    public synchronized void recordWorkloadAllocation(UUID workloadId, UUID tenantId, int gpus) {
        if (workloadId == null || tenantId == null || gpus <= 0) {
            recordAllocation(tenantId, gpus);
            return;
        }
        Integer previous = allocationByWorkload.put(workloadId, gpus);
        workloadToTenant.put(workloadId, tenantId);
        int delta = gpus - (previous != null ? previous : 0);
        if (delta != 0) {
            AtomicInteger counter = activeGpuAllocationByTenant.computeIfAbsent(tenantId, id -> new AtomicInteger(0));
            counter.set(Math.max(0, counter.get() + delta));
        }
    }

    public synchronized void releaseWorkloadAllocation(UUID workloadId) {
        if (workloadId == null) {
            return;
        }
        Integer allocated = allocationByWorkload.remove(workloadId);
        UUID tenantId = workloadToTenant.remove(workloadId);
        if (allocated != null && allocated > 0 && tenantId != null) {
            releaseAllocation(tenantId, allocated);
        }
    }

    public synchronized void releaseAllocation(UUID tenantId, int gpus) {
        if (tenantId != null && gpus > 0) {
            activeGpuAllocationByTenant.computeIfPresent(tenantId, (id, counter) -> {
                int updated = Math.max(0, counter.get() - gpus);
                counter.set(updated);
                return counter;
            });
        }
    }
}