package com.sametakbal.courirertrackingsystem.service;

import com.sametakbal.courirertrackingsystem.domain.model.CourierLocation;
import com.sametakbal.courirertrackingsystem.domain.model.CourierTravelStats;
import com.sametakbal.courirertrackingsystem.domain.model.StoreEntranceLog;
import com.sametakbal.courirertrackingsystem.dto.LocationIngestRequest;
import com.sametakbal.courirertrackingsystem.dto.LocationIngestResponse;
import com.sametakbal.courirertrackingsystem.repository.CourierLocationRepository;
import com.sametakbal.courirertrackingsystem.repository.CourierTravelStatsRepository;
import com.sametakbal.courirertrackingsystem.service.distance.DistanceCalculator;
import com.sametakbal.courirertrackingsystem.service.entrance.EntranceDetectorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LocationIngestService {

    private final CourierLocationRepository locationRepository;
    private final CourierTravelStatsRepository statsRepository;
    private final DistanceCalculator distanceCalculator;
    private final EntranceDetectorService entranceDetectorService;
    private final LocationEventPublisher eventPublisher;

    @Transactional
    public LocationIngestResponse ingestLocation(LocationIngestRequest request) {
        Instant serverTime = Instant.now();
        String courierId = request.getCourierId();
        double lat = request.getLat();
        double lng = request.getLng();
        Instant eventTimestamp = request.getTimestamp();

        log.debug("Processing location for courier {}: ({}, {}) at {}",
                courierId, lat, lng, eventTimestamp);

        saveLocation(courierId, lat, lng, eventTimestamp);

        DistanceResult distanceResult = updateTravelDistance(courierId, lat, lng, eventTimestamp);

        List<StoreEntranceLog> entrances = entranceDetectorService.detectEntrances(
                courierId, lat, lng, eventTimestamp);

        eventPublisher.publishLocationReceived(courierId, lat, lng, eventTimestamp, serverTime);

        return LocationIngestResponse.builder()
                .accepted(true)
                .serverTime(serverTime)
                .distanceAddedMeters(distanceResult.distanceAdded())
                .totalDistanceMeters(distanceResult.totalDistance())
                .entrancesCreated(entrances.stream()
                        .map(e -> LocationIngestResponse.EntranceCreated.builder()
                                .storeName(e.getStoreName())
                                .entranceTimestamp(e.getEntranceTimestamp())
                                .build())
                        .toList())
                .build();
    }

    private CourierLocation saveLocation(String courierId, double lat, double lng, Instant eventTimestamp) {
        CourierLocation location = CourierLocation.builder()
                .courierId(courierId)
                .lat(lat)
                .lng(lng)
                .eventTimestamp(eventTimestamp)
                .build();

        return locationRepository.save(location);
    }

    private DistanceResult updateTravelDistance(String courierId, double lat, double lng, Instant eventTimestamp) {
        Optional<CourierTravelStats> existingStats = statsRepository.findById(courierId);

        if (existingStats.isEmpty()) {
            CourierTravelStats stats = CourierTravelStats.builder()
                    .courierId(courierId)
                    .totalDistanceMeters(0.0)
                    .lastLat(lat)
                    .lastLng(lng)
                    .lastEventTimestamp(eventTimestamp)
                    .build();
            statsRepository.save(stats);
            log.debug("Created new stats for courier {}", courierId);
            return new DistanceResult(0.0, 0.0);
        }

        CourierTravelStats stats = existingStats.get();

        double distanceAdded = 0.0;
        if (stats.getLastLat() != null && stats.getLastLng() != null) {
            distanceAdded = distanceCalculator.calculate(
                    stats.getLastLat(), stats.getLastLng(), lat, lng);
        }

        stats.updateLocation(lat, lng, distanceAdded, eventTimestamp);
        statsRepository.save(stats);

        log.debug("Courier {} traveled {:.2f}m, total: {:.2f}m",
                courierId, distanceAdded, stats.getTotalDistanceMeters());

        return new DistanceResult(distanceAdded, stats.getTotalDistanceMeters());
    }

    public double getTotalTravelDistance(String courierId) {
        return statsRepository.findById(courierId)
                .map(CourierTravelStats::getTotalDistanceMeters)
                .orElse(0.0);
    }

    public Optional<CourierTravelStats> getCourierStats(String courierId) {
        return statsRepository.findById(courierId);
    }

    private record DistanceResult(double distanceAdded, double totalDistance) {
    }
}
