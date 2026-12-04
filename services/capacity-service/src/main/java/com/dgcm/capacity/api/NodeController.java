package com.dgcm.capacity.api;

import com.dgcm.capacity.domain.ComputeNode;
import com.dgcm.capacity.health.NodeHealthService;
import com.dgcm.capacity.inventory.NodeInventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/capacity/nodes")
public class NodeController {

    public record RegisterNodeRequest(
            UUID clusterId,
            String nodeName,
            String regionCode,
            String gpuModel,
            int gpuCount,
            int cpuCores,
            long memoryMb
    ) {}

    private final NodeInventoryService nodeInventoryService;
    private final NodeHealthService nodeHealthService;

    public NodeController(NodeInventoryService nodeInventoryService, NodeHealthService nodeHealthService) {
        this.nodeInventoryService = nodeInventoryService;
        this.nodeHealthService = nodeHealthService;
    }

    @PostMapping
    public ResponseEntity<ComputeNode> register(@RequestBody RegisterNodeRequest request) {
        ComputeNode node = nodeInventoryService.registerNode(
                request.clusterId(),
                request.nodeName(),
                request.regionCode(),
                request.gpuModel(),
                request.gpuCount(),
                request.cpuCores(),
                request.memoryMb()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(node);
    }

    @GetMapping
    public ResponseEntity<List<ComputeNode>> list(@RequestParam(value = "clusterId", required = false) UUID clusterId) {
        return ResponseEntity.ok(nodeInventoryService.listNodes(clusterId));
    }

    @GetMapping("/{nodeId}")
    public ResponseEntity<ComputeNode> get(@PathVariable UUID nodeId) {
        return ResponseEntity.ok(nodeInventoryService.getNode(nodeId));
    }

    @PostMapping("/{nodeId}/heartbeat")
    public ResponseEntity<ComputeNode> heartbeat(@PathVariable UUID nodeId) {
        return ResponseEntity.ok(nodeHealthService.recordHeartbeat(nodeId));
    }

    @PatchMapping("/{nodeId}/allocatable")
    public ResponseEntity<ComputeNode> setAllocatable(
            @PathVariable UUID nodeId,
            @RequestParam("allocatable") boolean allocatable
    ) {
        return ResponseEntity.ok(nodeHealthService.setAllocatable(nodeId, allocatable));
    }
}