package com.sametakbal.courirertrackingsystem.controller;

import com.sametakbal.courirertrackingsystem.dto.StoreResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StoreControllerIntegrationTest {

    @LocalServerPort
    private int port;

    private RestClient restClient;

    @BeforeEach
    void setUp() {
        restClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @Test
    @DisplayName("GET /api/v1/stores should return all stores")
    void getAllStores_shouldReturnAllStores() {
        List<StoreResponse> stores = restClient.get()
                .uri("/api/v1/stores")
                .retrieve()
                .body(new ParameterizedTypeReference<List<StoreResponse>>() {
                });

        assertThat(stores).isNotNull();
        assertThat(stores).hasSize(5);

        List<String> storeNames = stores.stream()
                .map(StoreResponse::getName)
                .toList();

        assertThat(storeNames).contains(
                "Ataşehir MMM Migros",
                "Novada MMM Migros",
                "Beylikdüzü 5M Migros",
                "Ortaköy MMM Migros",
                "Caddebostan MMM Migros");
    }

    @Test
    @DisplayName("GET /api/v1/stores should return stores with coordinates")
    void getAllStores_shouldReturnStoresWithCoordinates() {
        List<StoreResponse> stores = restClient.get()
                .uri("/api/v1/stores")
                .retrieve()
                .body(new ParameterizedTypeReference<List<StoreResponse>>() {
                });

        assertThat(stores).isNotNull();
        assertThat(stores.get(0).getLat()).isNotNull();
        assertThat(stores.get(0).getLng()).isNotNull();
        assertThat(stores.get(0).getName()).isNotNull();
    }
}
