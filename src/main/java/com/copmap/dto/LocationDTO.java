package com.copmap.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO sent over WebSocket for live location updates.
 */
public record LocationDTO(
        UUID operationId,
        UUID userId,
        double latitude,
        double longitude,
        LocalDateTime timestamp
) {
}

