package com.dgcm.marketplace.pricing;

import com.dgcm.marketplace.domain.Price;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PriceHistoryService {

    private static final int MAX_HISTORY_PER_KEY = 200;
    private final Map<String, List<Price>> historyByKey = new ConcurrentHashMap<>();

    public void record(Price price) {
        if (price == null) {
            return;
        }
        String key = buildKey(price.gpuModel(), price.regionCode());
        historyByKey.compute(key, (k, existing) -> {
            List<Price> list = existing != null ? new ArrayList<>(existing) : new ArrayList<>();
            list.add(price);
            if (list.size() > MAX_HISTORY_PER_KEY) {
                list.remove(0);
            }
            return Collections.unmodifiableList(list);
        });
    }

    public List<Price> getHistory(String gpuModel, String regionCode, int limit) {
        String key = buildKey(gpuModel, regionCode);
        List<Price> list = historyByKey.getOrDefault(key, List.of());
        int effectiveLimit = Math.max(1, Math.min(limit, list.size()));
        if (list.isEmpty()) {
            return List.of();
        }
        return list.subList(list.size() - effectiveLimit, list.size());
    }

    public Instant getLatestTimestamp(String gpuModel, String regionCode) {
        List<Price> list = getHistory(gpuModel, regionCode, 1);
        return list.isEmpty() ? null : list.get(0).effectiveAt();
    }

    private String buildKey(String gpuModel, String regionCode) {
        String model = gpuModel != null ? gpuModel.trim().toLowerCase() : "any";
        String region = (regionCode != null && !regionCode.isBlank()) ? regionCode.trim().toLowerCase() : "global";
        return model + "::" + region;
    }
}