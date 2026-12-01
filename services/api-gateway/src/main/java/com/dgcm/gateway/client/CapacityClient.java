package com.dgcm.gateway.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class CapacityClient {

    private final WebClient client;

    public CapacityClient(
            WebClient.Builder builder,
            @Value("${clients.capacity.base-url:http://capacity-service:8080}")
            String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    public WebClient client() {
        return client;
    }
}