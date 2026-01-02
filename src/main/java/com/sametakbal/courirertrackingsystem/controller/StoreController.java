package com.sametakbal.courirertrackingsystem.controller;

import com.sametakbal.courirertrackingsystem.config.StoreConfig;
import com.sametakbal.courirertrackingsystem.dto.StoreResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreConfig storeConfig;

    @GetMapping
    public ResponseEntity<List<StoreResponse>> getAllStores() {
        log.info("Getting all stores");

        List<StoreResponse> responses = storeConfig.getStores().stream()
                .map(s -> StoreResponse.builder()
                        .name(s.getName())
                        .lat(s.getLat())
                        .lng(s.getLng())
                        .build())
                .toList();

        return ResponseEntity.ok(responses);
    }
}
