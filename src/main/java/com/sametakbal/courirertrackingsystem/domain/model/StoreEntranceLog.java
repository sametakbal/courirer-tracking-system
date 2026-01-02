package com.sametakbal.courirertrackingsystem.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "store_entrance_logs", indexes = {
        @Index(name = "idx_entrance_courier_id", columnList = "courierId"),
        @Index(name = "idx_entrance_store_name", columnList = "storeName"),
        @Index(name = "idx_entrance_timestamp", columnList = "entranceTimestamp")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoreEntranceLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String courierId;

    @Column(nullable = false)
    private String storeName;

    @Column(nullable = false)
    private double storeLat;

    @Column(nullable = false)
    private double storeLng;

    @Column(nullable = false)
    private Instant entranceTimestamp;
}
