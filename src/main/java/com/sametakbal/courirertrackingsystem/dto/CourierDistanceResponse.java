package com.sametakbal.courirertrackingsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourierDistanceResponse {

    private String courierId;
    private double totalDistanceMeters;
    private double totalDistanceKm;
}
