package com.copmap.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record AlertDTO(
        UUID operationId,
        UUID userId,
        String type,
        String description,
        LocalDateTime timestamp
) {}
