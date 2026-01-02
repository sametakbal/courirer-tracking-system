package com.sametakbal.courirertrackingsystem.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "courier_travel_stats")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourierTravelStats {

    @Id
    private String courierId;

    @Column(nullable = false)
    private double totalDistanceMeters;

    private Double lastLat;

    private Double lastLng;

    private Instant lastEventTimestamp;

    public void updateLocation(double lat, double lng, double distanceAdded, Instant eventTimestamp) {
        this.totalDistanceMeters += distanceAdded;
        this.lastLat = lat;
        this.lastLng = lng;
        this.lastEventTimestamp = eventTimestamp;
    }
}
