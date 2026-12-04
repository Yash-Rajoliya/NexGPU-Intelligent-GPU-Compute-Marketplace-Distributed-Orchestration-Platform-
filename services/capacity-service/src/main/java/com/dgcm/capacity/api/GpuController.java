package com.dgcm.capacity.api;

import com.dgcm.capacity.domain.GpuDevice;
import com.dgcm.capacity.health.GpuHealthService;
import com.dgcm.capacity.inventory.GpuInventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/capacity/gpus")
public class GpuController {

    public record AttachGpusRequest(
            UUID nodeId,
            int count,
            String gpuModel,
            Long memoryMb
    ) {}

    public record GpuTelemetryRequest(
            Double temperatureCelsius,
            Double powerWatts,
            Long eccErrors
    ) {}

    private final GpuInventoryService gpuInventoryService;
    private final GpuHealthService gpuHealthService;

    public GpuController(GpuInventoryService gpuInventoryService, GpuHealthService gpuHealthService) {
        this.gpuInventoryService = gpuInventoryService;
        this.gpuHealthService = gpuHealthService;
    }

    @PostMapping
    public ResponseEntity<List<GpuDevice>> attach(@RequestBody AttachGpusRequest request) {
        List<GpuDevice> created = gpuInventoryService.attachGpusToNode(
                request.nodeId(),
                request.count(),
                request.gpuModel(),
                request.memoryMb()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<GpuDevice>> list(@RequestParam(value = "nodeId", required = false) UUID nodeId) {
        return ResponseEntity.ok(gpuInventoryService.listGpus(nodeId));
    }

    @PostMapping("/{gpuId}/telemetry")
    public ResponseEntity<GpuDevice> telemetry(
            @PathVariable UUID gpuId,
            @RequestBody GpuTelemetryRequest request
    ) {
        return ResponseEntity.ok(gpuHealthService.reportTelemetry(
                gpuId,
                request.temperatureCelsius(),
                request.powerWatts(),
                request.eccErrors()
        ));
    }

    @PostMapping("/{gpuId}/reserve")
    public ResponseEntity<GpuDevice> reserve(
            @PathVariable UUID gpuId,
            @RequestParam(value = "workloadId", required = false) UUID workloadId
    ) {
        return ResponseEntity.ok(gpuInventoryService.reserveGpu(gpuId, workloadId));
    }

    @PostMapping("/{gpuId}/release")
    public ResponseEntity<GpuDevice> release(@PathVariable UUID gpuId) {
        return ResponseEntity.ok(gpuInventoryService.releaseGpu(gpuId));
    }
}