package com.dgcm.marketplace.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class MarketplaceEventPublisher {
    private static final Logger log =
            LoggerFactory.getLogger(MarketplaceEventPublisher.class);

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper objectMapper;
    private final String topic;

    public MarketplaceEventPublisher(
            KafkaTemplate<String, String> kafka,
            ObjectMapper objectMapper,
            @Value("${marketplace.events.topic:marketplace.events.v1}") String topic) {
        this.kafka = kafka;
        this.objectMapper = objectMapper;
        this.topic = topic;
    }

    public void publish(String type, UUID aggregateId, UUID tenantId,
                        Map<String, ?> payload) {
        Map<String, Object> event = Map.of(
                "eventId", UUID.randomUUID().toString(),
                "eventType", type,
                "aggregateId", aggregateId.toString(),
                "tenantId", tenantId.toString(),
                "occurredAt", Instant.now().toString(),
                "schemaVersion", 1,
                "payload", payload);

        try {
            String json = objectMapper.writeValueAsString(event);
            kafka.send(topic, aggregateId.toString(), json)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.error("Failed to publish event type={} aggregateId={}",
                                    type, aggregateId, error);
                        }
                    });
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize marketplace event", e);
        }
    }
}