package com.sametakbal.courirertrackingsystem.repository;

import com.sametakbal.courirertrackingsystem.domain.model.CourierTravelStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CourierTravelStatsRepository extends JpaRepository<CourierTravelStats, String> {
}
