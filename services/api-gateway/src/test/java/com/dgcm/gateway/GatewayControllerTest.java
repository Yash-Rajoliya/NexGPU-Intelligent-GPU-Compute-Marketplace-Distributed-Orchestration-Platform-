package com.dgcm.gateway;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.dgcm.gateway.controller.GatewayController;
import com.dgcm.gateway.controller.HealthController;

@WebFluxTest(controllers = {
    GatewayController.class,
    HealthController.class
})
class GatewayControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void healthEndpointReturnsUp() {
        webTestClient
            .get()
            .uri("/api/v1/health")
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.status").isEqualTo("UP")
            .jsonPath("$.service").isEqualTo("api-gateway");
    }

    @Test
    void gatewayEndpointReturnsVersion() {
        webTestClient
            .get()
            .uri("/api/v1")
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.version").isEqualTo("v1");
    }
}