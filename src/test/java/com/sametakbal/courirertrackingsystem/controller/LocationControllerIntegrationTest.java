package com.sametakbal.courirertrackingsystem.controller;

import com.sametakbal.courirertrackingsystem.dto.LocationIngestRequest;
import com.sametakbal.courirertrackingsystem.dto.LocationIngestResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LocationControllerIntegrationTest {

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
    @DisplayName("POST /api/v1/locations should accept valid location")
    void ingestLocation_shouldAcceptValidLocation() {
        LocationIngestRequest request = LocationIngestRequest.builder()
                .courierId("courier-integration-1")
                .lat(40.9923307)
                .lng(29.1244229)
                .timestamp(Instant.parse("2026-01-02T08:00:00Z"))
                .build();

        LocationIngestResponse response = restClient.post()
                .uri("/api/v1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(LocationIngestResponse.class);

        assertThat(response).isNotNull();
        assertThat(response.isAccepted()).isTrue();
        assertThat(response.getServerTime()).isNotNull();
    }

    @Test
    @DisplayName("POST /api/v1/locations should detect store entrance")
    void ingestLocation_shouldDetectStoreEntrance() {
        LocationIngestRequest request = LocationIngestRequest.builder()
                .courierId("courier-integration-2")
                .lat(40.9923307)
                .lng(29.1244229)
                .timestamp(Instant.parse("2026-01-02T08:00:00Z"))
                .build();

        LocationIngestResponse response = restClient.post()
                .uri("/api/v1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(LocationIngestResponse.class);

        assertThat(response).isNotNull();
        assertThat(response.isAccepted()).isTrue();
        assertThat(response.getEntrancesCreated()).hasSize(1);
        assertThat(response.getEntrancesCreated().get(0).getStoreName())
                .isEqualTo("Ataşehir MMM Migros");
    }

    @Test
    @DisplayName("Distance should accumulate over multiple locations")
    void distance_shouldAccumulateOverMultipleLocations() {
        String courierId = "courier-distance-test";

        LocationIngestRequest request1 = LocationIngestRequest.builder()
                .courierId(courierId)
                .lat(40.99)
                .lng(29.12)
                .timestamp(Instant.parse("2026-01-02T08:00:00Z"))
                .build();

        LocationIngestResponse response1 = restClient.post()
                .uri("/api/v1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request1)
                .retrieve()
                .body(LocationIngestResponse.class);

        assertThat(response1.getDistanceAddedMeters()).isEqualTo(0.0);

        LocationIngestRequest request2 = LocationIngestRequest.builder()
                .courierId(courierId)
                .lat(40.991)
                .lng(29.121)
                .timestamp(Instant.parse("2026-01-02T08:01:00Z"))
                .build();

        LocationIngestResponse response2 = restClient.post()
                .uri("/api/v1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request2)
                .retrieve()
                .body(LocationIngestResponse.class);

        assertThat(response2.getDistanceAddedMeters()).isGreaterThan(0.0);
        assertThat(response2.getTotalDistanceMeters()).isGreaterThan(0.0);
    }
}
