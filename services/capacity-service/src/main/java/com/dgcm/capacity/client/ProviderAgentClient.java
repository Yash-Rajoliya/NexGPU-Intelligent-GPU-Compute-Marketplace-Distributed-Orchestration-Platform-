package com.dgcm.capacity.client;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ProviderAgentClient {
    private final RestClient client;

    public ProviderAgentClient(
            RestClient.Builder builder,
            @Value("${provider-agent.base-url:http://provider-agent:8081}")
            String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.client = builder
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    public AgentHealth getHealth(UUID providerId) {
        try {
            AgentHealth response = client.get()
                    .uri("/v1/agent/health")
                    .header("X-Provider-ID", providerId.toString())
                    .retrieve()
                    .body(AgentHealth.class);
            if (response == null) {
                throw new IllegalStateException("Provider agent returned an empty response");
            }
            return response;
        } catch (RestClientException ex) {
            throw new IllegalStateException(
                    "Provider agent is unreachable for provider " + providerId, ex);
        }
    }

    public record AgentHealth(
            String status,
            String agentVersion,
            Map<String, Object> metrics) {}
}