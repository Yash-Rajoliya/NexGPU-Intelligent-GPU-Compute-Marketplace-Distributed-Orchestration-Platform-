package com.dgcm.marketplace.client;

import com.dgcm.marketplace.service.BidService.CapacityClientFacade;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class CapacityClient implements CapacityClientFacade {
    private final RestClient client;

    public CapacityClient(
            RestClient.Builder builder,
            @Value("${clients.capacity.base-url:http://capacity-service:8080}")
            String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    @Override
    public boolean validateAuctionCapacity(
            String gpuModel, String region, int count) {
        try {
            CapacityValidationResponse response = client.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/capacity/validate")
                            .queryParam("gpuModel", gpuModel)
                            .queryParam("region", region)
                            .queryParam("count", count)
                            .build())
                    .retrieve()
                    .body(CapacityValidationResponse.class);
            return response != null && response.available();
        } catch (RestClientException ex) {
            throw new IllegalStateException(
                    "Capacity service validation request failed", ex);
        }
    }

    public record CapacityValidationResponse(boolean available, Map<String, Object> details) {}
}