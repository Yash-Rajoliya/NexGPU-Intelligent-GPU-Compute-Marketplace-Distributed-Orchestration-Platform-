package com.dgcm.gateway.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class BillingClient {

    private final WebClient client;

    public BillingClient(
            WebClient.Builder builder,
            @Value("${clients.billing.base-url:http://billing-service:8080}")
            String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    public WebClient client() {
        return client;
    }
}