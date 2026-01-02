package com.sametakbal.courirertrackingsystem.repository;

import com.sametakbal.courirertrackingsystem.domain.model.StoreEntranceLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StoreEntranceLogRepository extends JpaRepository<StoreEntranceLog, UUID> {

    List<StoreEntranceLog> findByCourierIdOrderByEntranceTimestampDesc(String courierId);

    @Query("SELECT s FROM StoreEntranceLog s WHERE s.courierId = :courierId AND s.storeName = :storeName ORDER BY s.entranceTimestamp DESC LIMIT 1")
    Optional<StoreEntranceLog> findLastEntranceByCourierAndStore(
            @Param("courierId") String courierId,
            @Param("storeName") String storeName);

    @Query("SELECT COUNT(s) > 0 FROM StoreEntranceLog s WHERE s.courierId = :courierId AND s.storeName = :storeName AND s.entranceTimestamp > :since")
    boolean existsEntranceWithinCooldown(
            @Param("courierId") String courierId,
            @Param("storeName") String storeName,
            @Param("since") Instant since);
}
