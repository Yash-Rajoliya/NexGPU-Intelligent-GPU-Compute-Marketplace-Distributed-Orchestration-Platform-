package com.dgcm.scheduler.client;

import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class CapacityClient {
    private final RestClient client;

    public CapacityClient(RestClient.Builder builder,
            @Value("${clients.capacity.base-url}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    public boolean validateReservation(String reservationId, UUID workloadId, Instant expiresAt) {
        try {
            ValidationResponse response = client.post()
                .uri("/v1/capacity/reservations/validate")
                .body(new ValidationRequest(reservationId, workloadId, expiresAt))
                .retrieve()
                .body(ValidationResponse.class);
            return response != null && response.valid();
        } catch (RestClientException ex) {
            return false;
        }
    }

    public record ValidationRequest(String reservationId, UUID workloadId, Instant expiresAt) {}
    public record ValidationResponse(boolean valid) {}
}