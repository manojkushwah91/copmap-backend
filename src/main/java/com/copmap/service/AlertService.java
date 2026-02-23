package com.copmap.service;

import com.copmap.dto.AlertDTO;
import com.copmap.entity.Alert;
import com.copmap.entity.Operation;
import com.copmap.entity.User;
import com.copmap.repository.AlertRepository;
import com.copmap.repository.OperationRepository;
import com.copmap.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AlertService {

    @Autowired
    private AlertRepository repository;

    @Autowired
    private OperationRepository operationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StringRedisTemplate redisTemplate;

    public Alert create(AlertDTO dto) {
        Alert alert = new Alert();
        Operation operation = operationRepository.findById(dto.operationId())
                .orElseThrow(() -> new IllegalArgumentException("Operation not found: " + dto.operationId()));
        User user = userRepository.findById(dto.userId())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + dto.userId()));

        alert.setOperation(operation);
        alert.setUser(user);
        alert.setType(dto.type());
        alert.setDescription(dto.description());
        alert.setTimestamp(dto.timestamp() != null ? dto.timestamp() : LocalDateTime.now());

        Alert saved = repository.save(alert);
        // Publish a simple message to Redis; NotificationService will mock email/FCM.
        String message = "Alert[" + saved.getId() + "] type=" + saved.getType() +
                " opId=" + operation.getId() + " user=" + user.getUsername();
        redisTemplate.convertAndSend("alerts", message);
        return saved;
    }
}
