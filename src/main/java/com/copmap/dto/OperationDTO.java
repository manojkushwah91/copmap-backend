package com.copmap.dto;

import com.copmap.entity.OperationType;

import java.time.LocalDateTime;

public record OperationDTO(OperationType type, String area, LocalDateTime startTime, LocalDateTime endTime) {}
