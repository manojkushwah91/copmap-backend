package com.copmap.websocket;

import com.copmap.dto.LocationDTO;
import com.copmap.service.LocationService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

@Controller
public class MonitoringHandler {

    private final LocationService locationService;

    public MonitoringHandler(LocationService locationService) {
        this.locationService = locationService;
    }

    /**
     * Officers send their latest location on /app/location.
     * Supervisors subscribe to /topic/monitor/{operationId}.
     */
    @MessageMapping("/location")
    public void updateLocation(LocationDTO dto) {
        locationService.updateLocation(dto);
    }
}

