package com.sametakbal.courirertrackingsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationIngestResponse {

    private boolean accepted;
    private Instant serverTime;
    private double distanceAddedMeters;
    private double totalDistanceMeters;
    private List<EntranceCreated> entrancesCreated;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EntranceCreated {
        private String storeName;
        private Instant entranceTimestamp;
    }
}
