package com.dgcm.capacity.service;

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
public class CapacityEventPublisher {
    private static final Logger log =
            LoggerFactory.getLogger(CapacityEventPublisher.class);

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper objectMapper;
    private final String topic;

    public CapacityEventPublisher(
            KafkaTemplate<String, String> kafka,
            ObjectMapper objectMapper,
            @Value("${capacity.events.topic:capacity.events.v1}") String topic) {
        this.kafka = kafka;
        this.objectMapper = objectMapper;
        this.topic = topic;
    }

    public void publish(String eventType, UUID aggregateId,
                        Map<String, ?> payload) {
        Map<String, Object> envelope = Map.of(
                "eventId", UUID.randomUUID().toString(),
                "eventType", eventType,
                "aggregateId", aggregateId.toString(),
                "schemaVersion", 1,
                "occurredAt", Instant.now().toString(),
                "payload", payload);

        try {
            String json = objectMapper.writeValueAsString(envelope);
            kafka.send(topic, aggregateId.toString(), json)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.error("Capacity event publication failed: type={}, id={}",
                                    eventType, aggregateId, error);
                        }
                    });
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Cannot serialize capacity event", ex);
        }
    }
}