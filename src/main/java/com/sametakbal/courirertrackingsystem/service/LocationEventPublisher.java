package com.sametakbal.courirertrackingsystem.service;

import com.sametakbal.courirertrackingsystem.domain.event.LocationReceivedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class LocationEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public void publishLocationReceived(String courierId, double lat, double lng,
            Instant eventTimestamp, Instant serverTimestamp) {
        LocationReceivedEvent event = new LocationReceivedEvent(
                this, courierId, lat, lng, eventTimestamp, serverTimestamp);

        log.debug("Publishing LocationReceivedEvent for courier {}", courierId);
        applicationEventPublisher.publishEvent(event);
    }
}
