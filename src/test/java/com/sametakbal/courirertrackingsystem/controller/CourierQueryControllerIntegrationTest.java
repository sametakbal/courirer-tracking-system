package com.sametakbal.courirertrackingsystem.controller;

import com.sametakbal.courirertrackingsystem.dto.CourierDistanceResponse;
import com.sametakbal.courirertrackingsystem.dto.EntranceResponse;
import com.sametakbal.courirertrackingsystem.dto.LocationIngestRequest;
import com.sametakbal.courirertrackingsystem.dto.LocationIngestResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CourierQueryControllerIntegrationTest {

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
    @DisplayName("GET /api/v1/couriers/{courierId}/distance should return distance")
    void getDistance_shouldReturnDistance() {
        String courierId = "courier-query-1";

        LocationIngestRequest request1 = LocationIngestRequest.builder()
                .courierId(courierId)
                .lat(40.99)
                .lng(29.12)
                .timestamp(Instant.parse("2026-01-02T08:00:00Z"))
                .build();

        LocationIngestRequest request2 = LocationIngestRequest.builder()
                .courierId(courierId)
                .lat(40.991)
                .lng(29.121)
                .timestamp(Instant.parse("2026-01-02T08:01:00Z"))
                .build();

        restClient.post()
                .uri("/api/v1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request1)
                .retrieve()
                .body(LocationIngestResponse.class);

        restClient.post()
                .uri("/api/v1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request2)
                .retrieve()
                .body(LocationIngestResponse.class);

        CourierDistanceResponse response = restClient.get()
                .uri("/api/v1/couriers/{courierId}/distance", courierId)
                .retrieve()
                .body(CourierDistanceResponse.class);

        assertThat(response).isNotNull();
        assertThat(response.getCourierId()).isEqualTo(courierId);
        assertThat(response.getTotalDistanceMeters()).isGreaterThan(0.0);
        assertThat(response.getTotalDistanceKm()).isGreaterThan(0.0);
    }

    @Test
    @DisplayName("GET /api/v1/couriers/{courierId}/distance should return 0 for unknown courier")
    void getDistance_unknownCourier_shouldReturnZero() {
        CourierDistanceResponse response = restClient.get()
                .uri("/api/v1/couriers/{courierId}/distance", "unknown-courier")
                .retrieve()
                .body(CourierDistanceResponse.class);

        assertThat(response).isNotNull();
        assertThat(response.getCourierId()).isEqualTo("unknown-courier");
        assertThat(response.getTotalDistanceMeters()).isEqualTo(0.0);
    }

    @Test
    @DisplayName("GET /api/v1/couriers/{courierId}/entrances should return entrances")
    void getEntrances_shouldReturnEntrances() {
        String courierId = "courier-entrance-query";

        LocationIngestRequest request = LocationIngestRequest.builder()
                .courierId(courierId)
                .lat(40.9923307)
                .lng(29.1244229)
                .timestamp(Instant.parse("2026-01-02T08:00:00Z"))
                .build();

        restClient.post()
                .uri("/api/v1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(LocationIngestResponse.class);

        List<EntranceResponse> entrances = restClient.get()
                .uri("/api/v1/couriers/{courierId}/entrances", courierId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<EntranceResponse>>() {
                });

        assertThat(entrances).isNotNull();
        assertThat(entrances).hasSize(1);
        assertThat(entrances.get(0).getStoreName()).isEqualTo("Ataşehir MMM Migros");
    }

    @Test
    @DisplayName("Re-entry within 60 seconds should not create new entrance")
    void reentryWithinCooldown_shouldNotCreateNewEntrance() {
        String courierId = "courier-cooldown-test";

        LocationIngestRequest request1 = LocationIngestRequest.builder()
                .courierId(courierId)
                .lat(40.9923307)
                .lng(29.1244229)
                .timestamp(Instant.parse("2026-01-02T08:00:00Z"))
                .build();

        LocationIngestResponse response1 = restClient.post()
                .uri("/api/v1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request1)
                .retrieve()
                .body(LocationIngestResponse.class);

        assertThat(response1.getEntrancesCreated()).hasSize(1);

        LocationIngestRequest request2 = LocationIngestRequest.builder()
                .courierId(courierId)
                .lat(40.9923307)
                .lng(29.1244229)
                .timestamp(Instant.parse("2026-01-02T08:00:30Z"))
                .build();

        LocationIngestResponse response2 = restClient.post()
                .uri("/api/v1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request2)
                .retrieve()
                .body(LocationIngestResponse.class);

        assertThat(response2.getEntrancesCreated()).isEmpty();

        List<EntranceResponse> entrances = restClient.get()
                .uri("/api/v1/couriers/{courierId}/entrances", courierId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<EntranceResponse>>() {
                });

        assertThat(entrances).hasSize(1);
    }

    @Test
    @DisplayName("Re-entry after 60 seconds should create new entrance")
    void reentryAfterCooldown_shouldCreateNewEntrance() {
        String courierId = "courier-after-cooldown-test";

        LocationIngestRequest request1 = LocationIngestRequest.builder()
                .courierId(courierId)
                .lat(40.9923307)
                .lng(29.1244229)
                .timestamp(Instant.parse("2026-01-02T08:00:00Z"))
                .build();

        LocationIngestResponse response1 = restClient.post()
                .uri("/api/v1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request1)
                .retrieve()
                .body(LocationIngestResponse.class);

        assertThat(response1.getEntrancesCreated()).hasSize(1);

        LocationIngestRequest request2 = LocationIngestRequest.builder()
                .courierId(courierId)
                .lat(40.9923307)
                .lng(29.1244229)
                .timestamp(Instant.parse("2026-01-02T08:02:00Z"))
                .build();

        LocationIngestResponse response2 = restClient.post()
                .uri("/api/v1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request2)
                .retrieve()
                .body(LocationIngestResponse.class);

        assertThat(response2.getEntrancesCreated()).hasSize(1);

        List<EntranceResponse> entrances = restClient.get()
                .uri("/api/v1/couriers/{courierId}/entrances", courierId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<EntranceResponse>>() {
                });

        assertThat(entrances).hasSize(2);
    }
}
