package com.copmap.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "audits")
public class Audit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    private ActionType actionType;

    private LocalDateTime timestamp;

    /**
     * User who performed the action (planner/supervisor/officer).
     */
    private UUID userId;

    /**
     * Operation impacted by the action.
     */
    private UUID operationId;

    /**
     * Free-form details (e.g. assigned user, notes).
     */
    @Column(length = 1000)
    private String details;
}

public enum ActionType {
    CREATE,
    ASSIGN,
    CLOSE
}

