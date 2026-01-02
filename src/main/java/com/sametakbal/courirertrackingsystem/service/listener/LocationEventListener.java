package com.sametakbal.courirertrackingsystem.service.listener;

import com.sametakbal.courirertrackingsystem.domain.event.LocationReceivedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LocationEventListener {

    @EventListener
    public void handleLocationReceived(LocationReceivedEvent event) {
        log.debug("Location event received - Courier: {}, Position: ({}, {}), Time: {}",
                event.getCourierId(),
                event.getLat(),
                event.getLng(),
                event.getEventTimestamp());
    }
}
