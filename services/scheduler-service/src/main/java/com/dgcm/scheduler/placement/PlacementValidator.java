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
        // Per-GPU memory fit check
        if (constraints.minGpuMemoryMb() > 0 && node.gpuMemoryMb() < constraints.minGpuMemoryMb()) {
            return false;
        }
        // Host CPU and system RAM fit checks
        if (constraints.requiredCpuMillicores() > 0 && node.availableCpuMillicores() < constraints.requiredCpuMillicores()) {
            return false;
        }
        if (constraints.requiredMemoryMb() > 0 && node.availableMemoryMb() < constraints.requiredMemoryMb()) {
            return false;
        }
        // Region topology check
        if (constraints.preferredRegion() != null && node.regionCode() != null
                && !constraints.preferredRegion().equalsIgnoreCase(node.regionCode())) {
            return false;
        }
        // Interconnect topology check
        if (constraints.requiredInterconnect() != null) {
            if (node.interconnect() == null
                    || !constraints.requiredInterconnect().equalsIgnoreCase(node.interconnect())) {
                return false;
            }
        }
        // Price cap check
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
                if (constraints.minGpuMemoryMb() > 0 && candidate.gpuMemoryMb() < constraints.minGpuMemoryMb()) {
                    return ValidationResult.invalid(
                            "Node GPU memory (" + candidate.gpuMemoryMb() + "MB) below required ("
                                    + constraints.minGpuMemoryMb() + "MB) on " + alloc.nodeId()
                    );
                }
            }
        }

        if (constraints.gangRequired() && !decision.allocations().isEmpty()) {
            long distinctClusters = decision.allocations().stream()
                    .map(PlacementDecision.NodeAllocation::clusterId)
                    .distinct()
                    .count();
            if (distinctClusters > 1) {
                return ValidationResult.invalid("Gang-scheduled workload cannot span multiple clusters");
            }

            if (constraints.requiresRackLocality() && nodes != null) {
                Set<String> racks = new HashSet<>();
                for (PlacementDecision.NodeAllocation alloc : decision.allocations()) {
                    nodes.stream()
                            .filter(n -> n.nodeId().equals(alloc.nodeId()))
                            .findFirst()
                            .ifPresent(n -> racks.add(n.rackId() != null ? n.rackId() : "default"));
                }
                if (racks.size() > 1) {
                    return ValidationResult.invalid("Rack-local gang workload cannot span multiple racks");
                }
            }
        }

        return ValidationResult.ok();
    }
}