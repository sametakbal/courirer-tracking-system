package com.sametakbal.courirertrackingsystem.controller;

import com.sametakbal.courirertrackingsystem.dto.LocationIngestRequest;
import com.sametakbal.courirertrackingsystem.dto.LocationIngestResponse;
import com.sametakbal.courirertrackingsystem.service.LocationIngestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
public class LocationController {

    private final LocationIngestService locationIngestService;

    @PostMapping
    public ResponseEntity<LocationIngestResponse> ingestLocation(
            @Valid @RequestBody LocationIngestRequest request) {
        log.info("Received location for courier: {}", request.getCourierId());

        LocationIngestResponse response = locationIngestService.ingestLocation(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/batch")
    public ResponseEntity<List<LocationIngestResponse>> ingestLocationBatch(
            @Valid @RequestBody List<@Valid LocationIngestRequest> requests) {
        log.info("Received batch of {} locations", requests.size());

        List<LocationIngestResponse> responses = requests.stream()
                .map(locationIngestService::ingestLocation)
                .toList();

        return ResponseEntity.ok(responses);
    }
}
