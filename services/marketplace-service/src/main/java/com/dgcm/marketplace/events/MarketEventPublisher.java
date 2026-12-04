package com.dgcm.marketplace.events;

import com.dgcm.marketplace.domain.Market;
import com.dgcm.marketplace.domain.Price;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class MarketEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(MarketEventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String marketTopic;

    public MarketEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${dgcm.kafka.topics.market-events:dgcm.market.events}") String marketTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.marketTopic = marketTopic;
    }

    public void publishPriceUpdated(Price price, Market market) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("region_code", price.regionCode());
        data.put("gpu_model", price.gpuModel());
        data.put("pricing_mode", price.tier().name());
        data.put("previous_price_per_gpu_hour", price.previousPricePerGpuHour());
        data.put("current_price_per_gpu_hour", price.currentPricePerGpuHour());
        data.put("currency", price.currency());
        data.put("utilization_pct", price.utilizationPct());
        data.put("surge_multiplier", price.surgeMultiplier());
        data.put("effective_at", price.effectiveAt().toString());

        publish("market.price.updated", market != null ? market.getId().toString() : price.gpuModel(), null, data);
    }

    public void publish(String eventType, String key, String tenantId, Map<String, Object> data) {
        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("event_id", UUID.randomUUID().toString());
        envelope.put("event_type", eventType);
        envelope.put("schema_version", "v1.0.0");
        envelope.put("occurred_at", Instant.now().toString());
        envelope.put("source_service", "marketplace-service");
        envelope.put("tenant_id", tenantId);
        envelope.put("data", data);

        try {
            String payload = objectMapper.writeValueAsString(envelope);
            if (kafkaTemplate != null) {
                kafkaTemplate.send(marketTopic, key, payload);
            }
        } catch (JsonProcessingException ex) {
            log.error("Failed to serialize market event type={} key={}", eventType, key, ex);
        }
    }
}