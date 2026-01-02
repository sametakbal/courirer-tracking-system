package com.sametakbal.courirertrackingsystem.repository;

import com.sametakbal.courirertrackingsystem.domain.model.CourierLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CourierLocationRepository extends JpaRepository<CourierLocation, UUID> {

    List<CourierLocation> findByCourierIdOrderByEventTimestampAsc(String courierId);

    List<CourierLocation> findByCourierId(String courierId);
}
