package com.dgcm.scheduler.client;

import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class MarketplaceClient {
    private final RestClient client;

    public MarketplaceClient(RestClient.Builder builder,
            @Value("${clients.marketplace.base-url}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    public PriceQuote quote(UUID workloadId, String gpuModel, int gpuCount, String region) {
        try {
            return client.get()
                .uri(uri -> uri.path("/v1/market/quote")
                    .queryParam("workloadId", workloadId)
                    .queryParam("gpuModel", gpuModel)
                    .queryParam("gpuCount", gpuCount)
                    .queryParam("region", region)
                    .build())
                .retrieve()
                .body(PriceQuote.class);
        } catch (RestClientException ex) {
            throw new IllegalStateException("Marketplace quote unavailable", ex);
        }
    }

    public record PriceQuote(UUID quoteId, BigDecimal hourlyPrice, String currency) {}
}