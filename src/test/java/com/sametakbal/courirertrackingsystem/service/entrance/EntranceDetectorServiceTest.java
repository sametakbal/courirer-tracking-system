package com.sametakbal.courirertrackingsystem.service.entrance;

import com.sametakbal.courirertrackingsystem.config.StoreConfig;
import com.sametakbal.courirertrackingsystem.domain.model.Store;
import com.sametakbal.courirertrackingsystem.domain.model.StoreEntranceLog;
import com.sametakbal.courirertrackingsystem.repository.StoreEntranceLogRepository;
import com.sametakbal.courirertrackingsystem.service.distance.DistanceCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntranceDetectorServiceTest {

    @Mock
    private StoreConfig storeConfig;

    @Mock
    private DistanceCalculator distanceCalculator;

    @Mock
    private StoreEntranceLogRepository entranceLogRepository;

    private EntranceDetectorService entranceDetectorService;

    private static final Store TEST_STORE = Store.builder()
            .name("Test Store")
            .lat(40.9923307)
            .lng(29.1244229)
            .build();

    @BeforeEach
    void setUp() {
        entranceDetectorService = new EntranceDetectorService(
                storeConfig, distanceCalculator, entranceLogRepository);
        when(storeConfig.getStores()).thenReturn(List.of(TEST_STORE));
    }

    @Test
    @DisplayName("Should log entrance when courier is within 100m of store")
    void shouldLogEntrance_whenWithin100m() {
        // Given
        String courierId = "courier-1";
        double lat = 40.9923;
        double lng = 29.1244;
        Instant timestamp = Instant.now();

        when(distanceCalculator.calculate(lat, lng, TEST_STORE.getLat(), TEST_STORE.getLng()))
                .thenReturn(50.0); // 50m from store
        when(entranceLogRepository.existsEntranceWithinCooldown(any(), any(), any()))
                .thenReturn(false);
        when(entranceLogRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        List<StoreEntranceLog> entrances = entranceDetectorService.detectEntrances(
                courierId, lat, lng, timestamp);

        // Then
        assertThat(entrances).hasSize(1);
        assertThat(entrances.get(0).getStoreName()).isEqualTo("Test Store");
        assertThat(entrances.get(0).getCourierId()).isEqualTo(courierId);
        verify(entranceLogRepository).save(any(StoreEntranceLog.class));
    }

    @Test
    @DisplayName("Should log entrance when courier is exactly at 100m")
    void shouldLogEntrance_whenExactly100m() {
        // Given
        String courierId = "courier-1";
        double lat = 40.9923;
        double lng = 29.1244;
        Instant timestamp = Instant.now();

        when(distanceCalculator.calculate(lat, lng, TEST_STORE.getLat(), TEST_STORE.getLng()))
                .thenReturn(100.0); // exactly 100m
        when(entranceLogRepository.existsEntranceWithinCooldown(any(), any(), any()))
                .thenReturn(false);
        when(entranceLogRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        List<StoreEntranceLog> entrances = entranceDetectorService.detectEntrances(
                courierId, lat, lng, timestamp);

        // Then
        assertThat(entrances).hasSize(1);
    }

    @Test
    @DisplayName("Should NOT log entrance when courier is beyond 100m")
    void shouldNotLogEntrance_whenBeyond100m() {
        // Given
        String courierId = "courier-1";
        double lat = 40.99;
        double lng = 29.12;
        Instant timestamp = Instant.now();

        when(distanceCalculator.calculate(lat, lng, TEST_STORE.getLat(), TEST_STORE.getLng()))
                .thenReturn(150.0); // 150m from store

        // When
        List<StoreEntranceLog> entrances = entranceDetectorService.detectEntrances(
                courierId, lat, lng, timestamp);

        // Then
        assertThat(entrances).isEmpty();
        verify(entranceLogRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should NOT log entrance when within 60s cooldown")
    void shouldNotLogEntrance_whenWithinCooldown() {
        // Given
        String courierId = "courier-1";
        double lat = 40.9923;
        double lng = 29.1244;
        Instant firstTimestamp = Instant.now();
        Instant secondTimestamp = firstTimestamp.plusSeconds(30); // 30 seconds later

        when(distanceCalculator.calculate(lat, lng, TEST_STORE.getLat(), TEST_STORE.getLng()))
                .thenReturn(50.0); // 50m from store
        when(entranceLogRepository.existsEntranceWithinCooldown(any(), any(), any()))
                .thenReturn(false) // First call
                .thenReturn(true); // Second call - within cooldown
        when(entranceLogRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // When - First entrance
        List<StoreEntranceLog> firstEntrances = entranceDetectorService.detectEntrances(
                courierId, lat, lng, firstTimestamp);

        // When - Second entrance (within cooldown)
        List<StoreEntranceLog> secondEntrances = entranceDetectorService.detectEntrances(
                courierId, lat, lng, secondTimestamp);

        // Then
        assertThat(firstEntrances).hasSize(1);
        assertThat(secondEntrances).isEmpty();
        verify(entranceLogRepository, times(1)).save(any(StoreEntranceLog.class));
    }

    @Test
    @DisplayName("Should log entrance after cooldown expires")
    void shouldLogEntrance_afterCooldownExpires() {
        // Given
        String courierId = "courier-1";
        double lat = 40.9923;
        double lng = 29.1244;
        Instant firstTimestamp = Instant.parse("2026-01-01T10:00:00Z");
        Instant secondTimestamp = Instant.parse("2026-01-01T10:02:00Z"); // 2 minutes later

        when(distanceCalculator.calculate(lat, lng, TEST_STORE.getLat(), TEST_STORE.getLng()))
                .thenReturn(50.0); // 50m from store
        when(entranceLogRepository.existsEntranceWithinCooldown(any(), any(), any()))
                .thenReturn(false); // Both times - cooldown expired
        when(entranceLogRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // When - First entrance
        List<StoreEntranceLog> firstEntrances = entranceDetectorService.detectEntrances(
                courierId, lat, lng, firstTimestamp);

        // When - Second entrance (after cooldown)
        List<StoreEntranceLog> secondEntrances = entranceDetectorService.detectEntrances(
                courierId, lat, lng, secondTimestamp);

        // Then
        assertThat(firstEntrances).hasSize(1);
        assertThat(secondEntrances).hasSize(1);
        verify(entranceLogRepository, times(2)).save(any(StoreEntranceLog.class));
    }

    @Test
    @DisplayName("Should detect entrances for multiple stores")
    void shouldDetectEntrances_forMultipleStores() {
        // Given
        Store store1 = Store.builder().name("Store 1").lat(40.0).lng(29.0).build();
        Store store2 = Store.builder().name("Store 2").lat(41.0).lng(30.0).build();

        when(storeConfig.getStores()).thenReturn(List.of(store1, store2));

        String courierId = "courier-1";
        double lat = 40.0;
        double lng = 29.0;
        Instant timestamp = Instant.now();

        when(distanceCalculator.calculate(lat, lng, store1.getLat(), store1.getLng()))
                .thenReturn(50.0); // Within range
        when(distanceCalculator.calculate(lat, lng, store2.getLat(), store2.getLng()))
                .thenReturn(200.0); // Out of range
        when(entranceLogRepository.existsEntranceWithinCooldown(any(), any(), any()))
                .thenReturn(false);
        when(entranceLogRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        List<StoreEntranceLog> entrances = entranceDetectorService.detectEntrances(
                courierId, lat, lng, timestamp);

        // Then
        assertThat(entrances).hasSize(1);
        assertThat(entrances.get(0).getStoreName()).isEqualTo("Store 1");
    }
}
