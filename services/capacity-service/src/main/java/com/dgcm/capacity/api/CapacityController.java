package com.dgcm.capacity.api;

import com.dgcm.capacity.aggregation.CapacityAggregator;
import com.dgcm.capacity.aggregation.RegionCapacityAggregator;
import com.dgcm.capacity.domain.CapacitySnapshot;
import com.dgcm.capacity.inventory.CapacityInventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/capacity")
public class CapacityController {

    private final CapacityInventoryService capacityInventoryService;
    private final RegionCapacityAggregator regionCapacityAggregator;

    public CapacityController(
            CapacityInventoryService capacityInventoryService,
            RegionCapacityAggregator regionCapacityAggregator
    ) {
        this.capacityInventoryService = capacityInventoryService;
        this.regionCapacityAggregator = regionCapacityAggregator;
    }

    @GetMapping("/summary")
    public ResponseEntity> summary() {
        return ResponseEntity.ok(regionCapacityAggregator.aggregateByRegion());
    }

    @PostMapping("/snapshots")
    public ResponseEntity<CapacitySnapshot> captureSnapshot(
            @RequestParam(value = "regionCode", defaultValue = "us-east-1") String regionCode,
            @RequestParam(value = "gpuModel", defaultValue = "H100-SXM5") String gpuModel
    ) {
        return ResponseEntity.ok(capacityInventoryService.captureSnapshot(regionCode, gpuModel));
    }
}