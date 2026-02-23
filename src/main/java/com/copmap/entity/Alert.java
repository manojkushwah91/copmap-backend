package com.copmap.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "alerts")
public class Alert {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    private Operation operation;

    @ManyToOne
    private User user;

    private String type;
    private String description;
    private LocalDateTime timestamp;
}
