package com.sametakbal.courirertrackingsystem.controller;

import com.sametakbal.courirertrackingsystem.domain.model.StoreEntranceLog;
import com.sametakbal.courirertrackingsystem.dto.CourierDistanceResponse;
import com.sametakbal.courirertrackingsystem.dto.EntranceResponse;
import com.sametakbal.courirertrackingsystem.service.LocationIngestService;
import com.sametakbal.courirertrackingsystem.service.entrance.EntranceDetectorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/couriers")
@RequiredArgsConstructor
public class CourierQueryController {

    private final LocationIngestService locationIngestService;
    private final EntranceDetectorService entranceDetectorService;

    @GetMapping("/{courierId}/distance")
    public ResponseEntity<CourierDistanceResponse> getTotalDistance(
            @PathVariable String courierId) {
        log.info("Getting total distance for courier: {}", courierId);

        double totalDistanceMeters = locationIngestService.getTotalTravelDistance(courierId);

        CourierDistanceResponse response = CourierDistanceResponse.builder()
                .courierId(courierId)
                .totalDistanceMeters(totalDistanceMeters)
                .totalDistanceKm(totalDistanceMeters / 1000.0)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{courierId}/entrances")
    public ResponseEntity<List<EntranceResponse>> getEntrances(
            @PathVariable String courierId) {
        log.info("Getting entrances for courier: {}", courierId);

        List<StoreEntranceLog> entrances = entranceDetectorService.getEntrancesByCourier(courierId);

        List<EntranceResponse> responses = entrances.stream()
                .map(e -> EntranceResponse.builder()
                        .storeName(e.getStoreName())
                        .entranceTimestamp(e.getEntranceTimestamp())
                        .build())
                .toList();

        return ResponseEntity.ok(responses);
    }
}
