package com.dgcm.billing.events;

import com.dgcm.billing.domain.Invoice;
import com.dgcm.billing.domain.Transaction;
import com.dgcm.billing.domain.UsageRecord;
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
public class BillingEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(BillingEventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String billingTopic;

    public BillingEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${dgcm.kafka.topics.billing-events:dgcm.billing.events}") String billingTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.billingTopic = billingTopic;
    }

    public void publishUsageMetered(UsageRecord usage) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("usage_id", usage.getId().toString());
        data.put("workload_id", usage.getWorkloadId().toString());
        data.put("gpu_model", usage.getGpuModel());
        data.put("gpu_count", usage.getGpuCount());
        data.put("gpu_hours", usage.getGpuHours());
        data.put("computed_cost", usage.getComputedCost());
        data.put("currency", usage.getCurrency());
        send("billing.usage.metered", usage.getTenantId().toString(), usage.getTenantId().toString(), data);
    }

    public void publishLedgerPosted(Transaction tx) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("transaction_id", tx.transactionId().toString());
        data.put("account_id", tx.accountId().toString());
        data.put("reference_key", tx.referenceKey());
        data.put("transaction_type", tx.transactionType());
        data.put("amount", tx.amount());
        data.put("currency", tx.currency());
        send("billing.ledger.posted", tx.tenantId().toString(), tx.tenantId().toString(), data);
    }

    public void publishInvoiceIssued(Invoice invoice) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("invoice_id", invoice.getId().toString());
        data.put("invoice_number", invoice.getInvoiceNumber());
        data.put("total_gpu_hours", invoice.getTotalGpuHours());
        data.put("subtotal", invoice.getSubtotal());
        data.put("tax_amount", invoice.getTaxAmount());
        data.put("total_amount", invoice.getTotalAmount());
        data.put("currency", invoice.getCurrency());
        data.put("status", invoice.getStatus());
        send("billing.invoice.issued", invoice.getTenantId().toString(), invoice.getTenantId().toString(), data);
    }

    private void send(String eventType, String key, String tenantId, Map<String, Object> data) {
        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("event_id", UUID.randomUUID().toString());
        envelope.put("event_type", eventType);
        envelope.put("schema_version", "v1.0.0");
        envelope.put("occurred_at", Instant.now().toString());
        envelope.put("source_service", "billing-service");
        envelope.put("tenant_id", tenantId);
        envelope.put("data", data);

        try {
            String json = objectMapper.writeValueAsString(envelope);
            if (kafkaTemplate != null) {
                kafkaTemplate.send(billingTopic, key, json);
            }
        } catch (JsonProcessingException ex) {
            log.error("Failed to publish billing event type={} key={}", eventType, key, ex);
        }
    }
}