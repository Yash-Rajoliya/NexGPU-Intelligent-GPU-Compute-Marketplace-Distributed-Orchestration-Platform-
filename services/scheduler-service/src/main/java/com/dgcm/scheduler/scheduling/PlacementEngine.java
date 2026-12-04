package com.dgcm.scheduler.scheduling;

import com.dgcm.scheduler.placement.PlacementConstraints;
import com.dgcm.scheduler.placement.PlacementDecision;
import com.dgcm.scheduler.placement.PlacementValidator;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PlacementEngine {

    private final PlacementValidator placementValidator;
    private final BinPackingEngine binPackingEngine;
    private final GangScheduler gangScheduler;
    private final PreemptionManager preemptionManager;

    public PlacementEngine(
            PlacementValidator placementValidator,
            BinPackingEngine binPackingEngine,
            GangScheduler gangScheduler,
            PreemptionManager preemptionManager
    ) {
        this.placementValidator = placementValidator;
        this.binPackingEngine = binPackingEngine;
        this.gangScheduler = gangScheduler;
        this.preemptionManager = preemptionManager;
    }

    public PlacementDecision place(
            PlacementConstraints constraints,
            List<PlacementConstraints.NodeCandidate> candidates
    ) {
        PlacementValidator.ValidationResult check = placementValidator.validateConstraints(constraints);
        if (!check.valid()) {
            return PlacementDecision.unschedulable(
                    constraints != null ? constraints.workloadId() : null,
                    constraints != null ? constraints.tenantId() : null,
                    "VALIDATION",
                    check.reason()
            );
        }

        List<PlacementConstraints.NodeCandidate> eligible = candidates == null ? List.of() : candidates.stream()
                .filter(n -> placementValidator.isNodeEligible(constraints, n))
                .toList();

        String strategy = constraints.gangRequired() ? "GANG_BIN_PACK" : "BEST_FIT_BIN_PACK";
        List<PlacementDecision.NodeAllocation> allocations = constraints.gangRequired()
                ? gangScheduler.scheduleGang(constraints, eligible)
                : binPackingEngine.pack(constraints, eligible);

        if (!allocations.isEmpty()) {
            double avgScore = allocations.stream()
                    .mapToDouble(PlacementDecision.NodeAllocation::nodeScore)
                    .average()
                    .orElse(0.0);
            PlacementDecision decision = PlacementDecision.placed(
                    constraints.workloadId(),
                    constraints.tenantId(),
                    strategy,
                    allocations,
                    List.of(),
                    avgScore
            );
            PlacementValidator.ValidationResult validDecision =
                    placementValidator.validateDecision(constraints, decision, eligible);
            if (validDecision.valid()) {
                return decision;
            }
        }

        // Attempt priority preemption when direct capacity is insufficient
        List<PlacementConstraints.NodeCandidate> modelCompatibleNodes = candidates == null ? List.of() : candidates.stream()
                .filter(n -> n.healthy() && n.allocatable())
                .filter(n -> constraints.gpuModel().equalsIgnoreCase(n.gpuModel()))
                .filter(n -> constraints.preferredRegion() == null || constraints.preferredRegion().equalsIgnoreCase(n.regionCode()))
                .toList();

        PreemptionManager.PreemptionPlan plan = preemptionManager.planPreemption(constraints, modelCompatibleNodes);
        if (!plan.victimWorkloadIds().isEmpty() && !plan.augmentedNodes().isEmpty()) {
            List<PlacementDecision.NodeAllocation> afterPreemption = constraints.gangRequired()
                    ? gangScheduler.scheduleGang(constraints, plan.augmentedNodes())
                    : binPackingEngine.pack(constraints, plan.augmentedNodes());

            if (!afterPreemption.isEmpty()) {
                double avgScore = afterPreemption.stream()
                        .mapToDouble(PlacementDecision.NodeAllocation::nodeScore)
                        .average()
                        .orElse(0.0);
                return PlacementDecision.placed(
                        constraints.workloadId(),
                        constraints.tenantId(),
                        strategy + "+PREEMPTION",
                        afterPreemption,
                        plan.victimWorkloadIds(),
                        avgScore
                );
            }
        }

        return PlacementDecision.unschedulable(
                constraints.workloadId(),
                constraints.tenantId(),
                strategy,
                "Insufficient eligible GPU capacity for model=" + constraints.gpuModel() + ", count=" + constraints.requiredGpus()
        );
    }
}