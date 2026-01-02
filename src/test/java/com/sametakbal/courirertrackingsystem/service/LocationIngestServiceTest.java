package com.sametakbal.courirertrackingsystem.service;

import com.sametakbal.courirertrackingsystem.domain.model.CourierTravelStats;
import com.sametakbal.courirertrackingsystem.domain.model.StoreEntranceLog;
import com.sametakbal.courirertrackingsystem.dto.LocationIngestRequest;
import com.sametakbal.courirertrackingsystem.dto.LocationIngestResponse;
import com.sametakbal.courirertrackingsystem.repository.CourierLocationRepository;
import com.sametakbal.courirertrackingsystem.repository.CourierTravelStatsRepository;
import com.sametakbal.courirertrackingsystem.service.distance.DistanceCalculator;
import com.sametakbal.courirertrackingsystem.service.entrance.EntranceDetectorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocationIngestServiceTest {

    @Mock
    private CourierLocationRepository locationRepository;

    @Mock
    private CourierTravelStatsRepository statsRepository;

    @Mock
    private DistanceCalculator distanceCalculator;

    @Mock
    private EntranceDetectorService entranceDetectorService;

    @Mock
    private LocationEventPublisher eventPublisher;

    private LocationIngestService locationIngestService;

    @BeforeEach
    void setUp() {
        locationIngestService = new LocationIngestService(
                locationRepository, statsRepository, distanceCalculator,
                entranceDetectorService, eventPublisher);
    }

    @Test
    @DisplayName("First location should add 0 distance")
    void firstLocation_shouldAddZeroDistance() {
        // Given
        LocationIngestRequest request = LocationIngestRequest.builder()
                .courierId("courier-1")
                .lat(40.9923)
                .lng(29.1244)
                .timestamp(Instant.now())
                .build();

        when(statsRepository.findById("courier-1")).thenReturn(Optional.empty());
        when(locationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(statsRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(entranceDetectorService.detectEntrances(any(), anyDouble(), anyDouble(), any()))
                .thenReturn(Collections.emptyList());

        // When
        LocationIngestResponse response = locationIngestService.ingestLocation(request);

        // Then
        assertThat(response.isAccepted()).isTrue();
        assertThat(response.getDistanceAddedMeters()).isEqualTo(0.0);
        assertThat(response.getTotalDistanceMeters()).isEqualTo(0.0);
    }

    @Test
    @DisplayName("Second location should add calculated distance")
    void secondLocation_shouldAddCalculatedDistance() {
        // Given
        String courierId = "courier-1";
        double lat1 = 40.9923;
        double lng1 = 29.1244;
        double lat2 = 40.9933;
        double lng2 = 29.1254;
        Instant timestamp = Instant.now();

        CourierTravelStats existingStats = CourierTravelStats.builder()
                .courierId(courierId)
                .totalDistanceMeters(0.0)
                .lastLat(lat1)
                .lastLng(lng1)
                .lastEventTimestamp(timestamp.minusSeconds(60))
                .build();

        LocationIngestRequest request = LocationIngestRequest.builder()
                .courierId(courierId)
                .lat(lat2)
                .lng(lng2)
                .timestamp(timestamp)
                .build();

        when(statsRepository.findById(courierId)).thenReturn(Optional.of(existingStats));
        when(distanceCalculator.calculate(lat1, lng1, lat2, lng2)).thenReturn(150.0);
        when(locationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(statsRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(entranceDetectorService.detectEntrances(any(), anyDouble(), anyDouble(), any()))
                .thenReturn(Collections.emptyList());

        // When
        LocationIngestResponse response = locationIngestService.ingestLocation(request);

        // Then
        assertThat(response.isAccepted()).isTrue();
        assertThat(response.getDistanceAddedMeters()).isEqualTo(150.0);
        assertThat(response.getTotalDistanceMeters()).isEqualTo(150.0);
    }

    @Test
    @DisplayName("Response should include created entrances")
    void response_shouldIncludeCreatedEntrances() {
        // Given
        String courierId = "courier-1";
        Instant timestamp = Instant.now();

        LocationIngestRequest request = LocationIngestRequest.builder()
                .courierId(courierId)
                .lat(40.9923)
                .lng(29.1244)
                .timestamp(timestamp)
                .build();

        StoreEntranceLog entrance = StoreEntranceLog.builder()
                .courierId(courierId)
                .storeName("Test Store")
                .entranceTimestamp(timestamp)
                .build();

        when(statsRepository.findById(courierId)).thenReturn(Optional.empty());
        when(locationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(statsRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(entranceDetectorService.detectEntrances(any(), anyDouble(), anyDouble(), any()))
                .thenReturn(java.util.List.of(entrance));

        // When
        LocationIngestResponse response = locationIngestService.ingestLocation(request);

        // Then
        assertThat(response.isAccepted()).isTrue();
        assertThat(response.getEntrancesCreated()).hasSize(1);
        assertThat(response.getEntrancesCreated().get(0).getStoreName()).isEqualTo("Test Store");
    }

    @Test
    @DisplayName("Event should be published after processing")
    void event_shouldBePublishedAfterProcessing() {
        // Given
        String courierId = "courier-1";
        double lat = 40.9923;
        double lng = 29.1244;
        Instant timestamp = Instant.now();

        LocationIngestRequest request = LocationIngestRequest.builder()
                .courierId(courierId)
                .lat(lat)
                .lng(lng)
                .timestamp(timestamp)
                .build();

        when(statsRepository.findById(courierId)).thenReturn(Optional.empty());
        when(locationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(statsRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(entranceDetectorService.detectEntrances(any(), anyDouble(), anyDouble(), any()))
                .thenReturn(Collections.emptyList());

        // When
        locationIngestService.ingestLocation(request);

        // Then
        verify(eventPublisher).publishLocationReceived(eq(courierId), eq(lat), eq(lng), eq(timestamp), any());
    }

    @Test
    @DisplayName("Get total travel distance should return correct value")
    void getTotalTravelDistance_shouldReturnCorrectValue() {
        // Given
        String courierId = "courier-1";
        CourierTravelStats stats = CourierTravelStats.builder()
                .courierId(courierId)
                .totalDistanceMeters(1500.0)
                .build();

        when(statsRepository.findById(courierId)).thenReturn(Optional.of(stats));

        // When
        double distance = locationIngestService.getTotalTravelDistance(courierId);

        // Then
        assertThat(distance).isEqualTo(1500.0);
    }

    @Test
    @DisplayName("Get total travel distance for unknown courier should return 0")
    void getTotalTravelDistance_unknownCourier_shouldReturnZero() {
        // Given
        when(statsRepository.findById("unknown")).thenReturn(Optional.empty());

        // When
        double distance = locationIngestService.getTotalTravelDistance("unknown");

        // Then
        assertThat(distance).isEqualTo(0.0);
    }
}
