package com.dgcm.scheduler.placement;

import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Component
public class PlacementValidator {

    public record ValidationResult(boolean valid, String reason) {
        public static ValidationResult ok() {
            return new ValidationResult(true, null);
        }

        public static ValidationResult invalid(String reason) {
            return new ValidationResult(false, reason);
        }
    }

    public ValidationResult validateConstraints(PlacementConstraints constraints) {
        if (constraints == null) {
            return ValidationResult.invalid("Placement constraints must not be null");
        }
        if (constraints.workloadId() == null) {
            return ValidationResult.invalid("workloadId is required");
        }
        if (constraints.tenantId() == null) {
            return ValidationResult.invalid("tenantId is required");
        }
        if (constraints.requiredGpus() <= 0 || constraints.requiredGpus() > 256) {
            return ValidationResult.invalid("requiredGpus must be between 1 and 256");
        }
        if (constraints.minGpuMemoryMb() < 0) {
            return ValidationResult.invalid("minGpuMemoryMb cannot be negative");
        }
        if (constraints.requiredCpuMillicores() < 0 || constraints.requiredMemoryMb() < 0) {
            return ValidationResult.invalid("CPU and memory requirements must be non-negative");
        }
        return ValidationResult.ok();
    }

    public boolean isNodeEligible(PlacementConstraints constraints, PlacementConstraints.NodeCandidate node) {
        if (constraints == null || node == null) {
            return false;
        }
        if (!node.healthy() || !node.allocatable() || node.availableGpus() <= 0) {
            return false;
        }
        if (constraints.gpuModel() != null && node.gpuModel() != null
                && !constraints.gpuModel().equalsIgnoreCase(node.gpuModel())) {
            return false;
        }
        if (constraints.minGpuMemoryMb() > 0 && node.gpuMemoryMb() < constraints.minGpuMemoryMb()) {
            return false;
        }
        if (constraints.preferredRegion() != null && node.regionCode() != null
                && !constraints.preferredRegion().equalsIgnoreCase(node.regionCode())) {
            return false;
        }
        if (constraints.requiredInterconnect() != null) {
            if (node.interconnect() == null
                    || !constraints.requiredInterconnect().equalsIgnoreCase(node.interconnect())) {
                return false;
            }
        }
        if (constraints.maxPricePerGpuHour() != null && node.hourlyPricePerGpu() != null
                && node.hourlyPricePerGpu().compareTo(constraints.maxPricePerGpuHour()) > 0) {
            return false;
        }
        return true;
    }

    public ValidationResult validateDecision(
            PlacementConstraints constraints,
            PlacementDecision decision,
            List<PlacementConstraints.NodeCandidate> nodes
    ) {
        ValidationResult base = validateConstraints(constraints);
        if (!base.valid()) {
            return base;
        }
        if (decision == null || !decision.isPlaced()) {
            return ValidationResult.invalid("Decision is not in PLACED status");
        }
        if (decision.totalAssignedGpus() != constraints.requiredGpus()) {
            return ValidationResult.invalid(
                    "Assigned GPUs (" + decision.totalAssignedGpus() + ") != required (" + constraints.requiredGpus() + ")"
            );
        }

        Set<UUID> seenNodes = new HashSet<>();
        for (PlacementDecision.NodeAllocation alloc : decision.allocations()) {
            if (alloc.gpuCount() <= 0) {
                return ValidationResult.invalid("Allocation gpuCount must be positive");
            }
            if (!seenNodes.add(alloc.nodeId())) {
                return ValidationResult.invalid("Duplicate node allocation for nodeId=" + alloc.nodeId());
            }
            if (nodes != null) {
                PlacementConstraints.NodeCandidate candidate = nodes.stream()
                        .filter(n -> n.nodeId().equals(alloc.nodeId()))
                        .findFirst()
                        .orElse(null);
                if (candidate == null) {
                    return ValidationResult.invalid("Allocated node not found: " + alloc.nodeId());
                }
                if (alloc.gpuCount() > candidate.totalGpus()) {
                    return ValidationResult.invalid("Allocation exceeds total node GPUs on " + alloc.nodeId());
                }
            }
        }

        if (constraints.gangRequired() && decision.allocations().size() > 1) {
            long distinctClusters = decision.allocations().stream()
                    .map(PlacementDecision.NodeAllocation::clusterId)
                    .distinct()
                    .count();
            if (distinctClusters > 1) {
                return ValidationResult.invalid("Gang-scheduled workload cannot span multiple clusters");
            }
        }

        return ValidationResult.ok();
    }
}