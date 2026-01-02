package com.sametakbal.courirertrackingsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntranceResponse {

    private String storeName;
    private Instant entranceTimestamp;
}
