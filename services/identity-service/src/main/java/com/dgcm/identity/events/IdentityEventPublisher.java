package com.dgcm.identity.api.events;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class IdentityEventPublisher {

    public static final String USER_CREATED = "identity.user-created.v1";
    public static final String USER_UPDATED = "identity.user-updated.v1";
    public static final String TENANT_CREATED = "identity.tenant-created.v1";
    public static final String API_KEY_CREATED = "identity.api-key-created.v1";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public IdentityEventPublisher(
            KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishUserCreated(
            UUID tenantId,
            UUID userId,
            String email) {

        publish(
            USER_CREATED,
            userId.toString(),
            Map.of(
                "eventType", USER_CREATED,
                "eventId", UUID.randomUUID().toString(),
                "occurredAt", Instant.now().toString(),
                "tenantId", tenantId.toString(),
                "userId", userId.toString(),
                "email", email
            )
        );
    }

    public void publishUserUpdated(
            UUID tenantId,
            UUID userId) {

        publish(
            USER_UPDATED,
            userId.toString(),
            Map.of(
                "eventType", USER_UPDATED,
                "eventId", UUID.randomUUID().toString(),
                "occurredAt", Instant.now().toString(),
                "tenantId", tenantId.toString(),
                "userId", userId.toString()
            )
        );
    }

    public void publishTenantCreated(UUID tenantId) {
        publish(
            TENANT_CREATED,
            tenantId.toString(),
            Map.of(
                "eventType", TENANT_CREATED,
                "eventId", UUID.randomUUID().toString(),
                "occurredAt", Instant.now().toString(),
                "tenantId", tenantId.toString()
            )
        );
    }

    public void publishApiKeyCreated(
            UUID tenantId,
            UUID userId,
            String prefix) {

        publish(
            API_KEY_CREATED,
            userId.toString(),
            Map.of(
                "eventType", API_KEY_CREATED,
                "eventId", UUID.randomUUID().toString(),
                "occurredAt", Instant.now().toString(),
                "tenantId", tenantId.toString(),
                "userId", userId.toString(),
                "keyPrefix", prefix
            )
        );
    }

    private void publish(
            String topic,
            String key,
            Object payload) {

        kafkaTemplate.send(topic, key, payload);
    }
}