package com.dgcm.capacity.api;

import com.dgcm.capacity.domain.ProviderCluster;
import com.dgcm.capacity.inventory.ClusterInventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/capacity/clusters")
public class ClusterController {

    public record RegisterClusterRequest(
            UUID providerId,
            String clusterKey,
            String name,
            String regionCode,
            String gpuModel
    ) {}

    private final ClusterInventoryService clusterInventoryService;

    public ClusterController(ClusterInventoryService clusterInventoryService) {
        this.clusterInventoryService = clusterInventoryService;
    }

    @PostMapping
    public ResponseEntity<ProviderCluster> register(@RequestBody RegisterClusterRequest request) {
        ProviderCluster created = clusterInventoryService.registerCluster(
                request.providerId(),
                request.clusterKey(),
                request.name(),
                request.regionCode(),
                request.gpuModel()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<ProviderCluster>> list() {
        return ResponseEntity.ok(clusterInventoryService.listClusters());
    }

    @GetMapping("/{clusterId}")
    public ResponseEntity<ProviderCluster> get(@PathVariable UUID clusterId) {
        return ResponseEntity.ok(clusterInventoryService.getCluster(clusterId));
    }
}