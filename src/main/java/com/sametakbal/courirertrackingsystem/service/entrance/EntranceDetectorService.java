package com.sametakbal.courirertrackingsystem.service.entrance;

import com.sametakbal.courirertrackingsystem.config.StoreConfig;
import com.sametakbal.courirertrackingsystem.domain.model.Store;
import com.sametakbal.courirertrackingsystem.domain.model.StoreEntranceLog;
import com.sametakbal.courirertrackingsystem.repository.StoreEntranceLogRepository;
import com.sametakbal.courirertrackingsystem.service.distance.DistanceCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class EntranceDetectorService {

    private static final double ENTRANCE_RADIUS_METERS = 100.0;
    private static final Duration COOLDOWN_DURATION = Duration.ofSeconds(60);

    private final StoreConfig storeConfig;
    private final DistanceCalculator distanceCalculator;
    private final StoreEntranceLogRepository entranceLogRepository;

    private final Map<String, Instant> lastEntranceCache = new ConcurrentHashMap<>();

    @Transactional
    public List<StoreEntranceLog> detectEntrances(String courierId, double lat, double lng, Instant eventTimestamp) {
        List<StoreEntranceLog> createdEntrances = new ArrayList<>();

        for (Store store : storeConfig.getStores()) {
            double distance = distanceCalculator.calculate(lat, lng, store.getLat(), store.getLng());

            if (distance <= ENTRANCE_RADIUS_METERS) {
                if (canLogEntrance(courierId, store.getName(), eventTimestamp)) {
                    StoreEntranceLog entrance = createEntranceLog(courierId, store, eventTimestamp);
                    createdEntrances.add(entrance);
                    log.info("Courier {} entered {} at {} (distance: {:.2f}m)",
                            courierId, store.getName(), eventTimestamp, distance);
                } else {
                    log.debug("Courier {} is near {} but within cooldown period",
                            courierId, store.getName());
                }
            }
        }

        return createdEntrances;
    }

    private boolean canLogEntrance(String courierId, String storeName, Instant eventTimestamp) {
        String cacheKey = buildCacheKey(courierId, storeName);
        Instant lastEntrance = lastEntranceCache.get(cacheKey);

        if (lastEntrance == null) {
            return !entranceLogRepository.existsEntranceWithinCooldown(
                    courierId, storeName, eventTimestamp.minus(COOLDOWN_DURATION));
        }

        return Duration.between(lastEntrance, eventTimestamp).compareTo(COOLDOWN_DURATION) >= 0;
    }

    private StoreEntranceLog createEntranceLog(String courierId, Store store, Instant eventTimestamp) {
        StoreEntranceLog entranceLog = StoreEntranceLog.builder()
                .courierId(courierId)
                .storeName(store.getName())
                .storeLat(store.getLat())
                .storeLng(store.getLng())
                .entranceTimestamp(eventTimestamp)
                .build();

        entranceLog = entranceLogRepository.save(entranceLog);

        String cacheKey = buildCacheKey(courierId, store.getName());
        lastEntranceCache.put(cacheKey, eventTimestamp);

        return entranceLog;
    }

    private String buildCacheKey(String courierId, String storeName) {
        return courierId + "::" + storeName;
    }

    public List<StoreEntranceLog> getEntrancesByCourier(String courierId) {
        return entranceLogRepository.findByCourierIdOrderByEntranceTimestampDesc(courierId);
    }
}
