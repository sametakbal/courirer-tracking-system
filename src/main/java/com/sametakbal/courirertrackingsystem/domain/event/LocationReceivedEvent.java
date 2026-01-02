package com.sametakbal.courirertrackingsystem.domain.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.time.Instant;

@Getter
public class LocationReceivedEvent extends ApplicationEvent {

    private final String courierId;
    private final double lat;
    private final double lng;
    private final Instant eventTimestamp;
    private final Instant serverTimestamp;

    public LocationReceivedEvent(Object source, String courierId, double lat, double lng,
            Instant eventTimestamp, Instant serverTimestamp) {
        super(source);
        this.courierId = courierId;
        this.lat = lat;
        this.lng = lng;
        this.eventTimestamp = eventTimestamp;
        this.serverTimestamp = serverTimestamp;
    }
}
