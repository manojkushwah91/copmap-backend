package com.copmap.service;

import com.copmap.dto.LocationDTO;
import com.copmap.entity.Location;
import com.copmap.entity.Operation;
import com.copmap.entity.User;
import com.copmap.repository.LocationRepository;
import com.copmap.repository.OperationRepository;
import com.copmap.repository.UserRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class LocationService {

    private final LocationRepository locationRepository;
    private final OperationRepository operationRepository;
    private final UserRepository userRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final SimpMessagingTemplate messagingTemplate;

    public LocationService(LocationRepository locationRepository,
                           OperationRepository operationRepository,
                           UserRepository userRepository,
                           RedisTemplate<String, Object> redisTemplate,
                           SimpMessagingTemplate messagingTemplate) {
        this.locationRepository = locationRepository;
        this.operationRepository = operationRepository;
        this.userRepository = userRepository;
        this.redisTemplate = redisTemplate;
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Persist the latest location, cache it in Redis for quick access,
     * and broadcast to subscribers for the given operation.
     */
    @Async
    public void updateLocation(LocationDTO dto) {
        Operation operation = operationRepository.findById(dto.operationId())
                .orElseThrow(() -> new IllegalArgumentException("Operation not found: " + dto.operationId()));

        User user = userRepository.findById(dto.userId())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + dto.userId()));

        LocalDateTime timestamp = dto.timestamp() != null ? dto.timestamp() : LocalDateTime.now();

        Location location = new Location();
        location.setOperation(operation);
        location.setUser(user);
        location.setLatitude(dto.latitude());
        location.setLongitude(dto.longitude());
        location.setTimestamp(timestamp);

        Location saved = locationRepository.save(location);

        String cacheKey = "location:op:" + dto.operationId() + ":user:" + dto.userId();
        redisTemplate.opsForValue().set(cacheKey, saved, Duration.ofMinutes(5));

        messagingTemplate.convertAndSend("/topic/monitor/" + dto.operationId(), dto);
    }
}

