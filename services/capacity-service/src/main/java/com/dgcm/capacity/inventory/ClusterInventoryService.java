package com.dgcm.capacity.inventory;

import com.dgcm.capacity.domain.ProviderCluster;
import com.dgcm.capacity.repository.ClusterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

@Service
public class ClusterInventoryService {

    private final ClusterRepository clusterRepository;

    public ClusterInventoryService(ClusterRepository clusterRepository) {
        this.clusterRepository = clusterRepository;
    }

    @Transactional
    public ProviderCluster registerCluster(
            UUID providerId,
            String clusterKey,
            String name,
            String regionCode,
            String gpuModel
    ) {
        Objects.requireNonNull(providerId, "providerId is required");
        String normalizedKey = Objects.requireNonNull(clusterKey, "clusterKey is required")
                .trim()
                .toLowerCase(Locale.ROOT);

        return clusterRepository.findByClusterKey(normalizedKey)
                .map(existing -> {
                    if (name != null && !name.isBlank()) {
                        existing.setName(name.trim());
                    }
                    if (regionCode != null && !regionCode.isBlank()) {
                        existing.setRegionCode(regionCode.trim().toLowerCase(Locale.ROOT));
                    }
                    if (gpuModel != null && !gpuModel.isBlank()) {
                        existing.setGpuModel(gpuModel.trim());
                    }
                    return clusterRepository.save(existing);
                })
                .orElseGet(() -> {
                    ProviderCluster cluster = new ProviderCluster();
                    cluster.setProviderId(providerId);
                    cluster.setClusterKey(normalizedKey);
                    cluster.setName(name != null && !name.isBlank() ? name.trim() : normalizedKey);
                    cluster.setRegionCode(regionCode != null ? regionCode.trim().toLowerCase(Locale.ROOT) : "us-east-1");
                    cluster.setGpuModel(gpuModel != null ? gpuModel.trim() : "H100-SXM5");
                    cluster.setStatus("ACTIVE");
                    return clusterRepository.save(cluster);
                });
    }

    @Transactional(readOnly = true)
    public List<ProviderCluster> listClusters() {
        return clusterRepository.findAll();
    }

    @Transactional(readOnly = true)
    public ProviderCluster getCluster(UUID clusterId) {
        return clusterRepository.findById(clusterId)
                .orElseThrow(() -> new NoSuchElementException("Cluster not found: " + clusterId));
    }
}