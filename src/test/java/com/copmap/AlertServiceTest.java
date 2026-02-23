package com.copmap;

import com.copmap.dto.AlertDTO;
import com.copmap.entity.Alert;
import com.copmap.entity.Operation;
import com.copmap.entity.User;
import com.copmap.repository.AlertRepository;
import com.copmap.repository.OperationRepository;
import com.copmap.repository.UserRepository;
import com.copmap.service.AlertService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlertServiceTest {

    @Mock
    private AlertRepository alertRepository;
    @Mock
    private OperationRepository operationRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private StringRedisTemplate redisTemplate;

    @InjectMocks
    private AlertService alertService;

    @Test
    void create_publishesToRedisAndPersists() {
        UUID opId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Operation op = new Operation();
        op.setId(opId);
        User user = new User();
        user.setId(userId);
        user.setUsername("officer1");

        when(operationRepository.findById(opId)).thenReturn(Optional.of(op));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(alertRepository.save(any(Alert.class))).thenAnswer(inv -> {
            Alert a = inv.getArgument(0);
            a.setId(UUID.randomUUID());
            return a;
        });

        AlertDTO dto = new AlertDTO(opId, userId, "SUSPICIOUS_ACTIVITY", "Vehicle loitering", LocalDateTime.now());
        Alert result = alertService.create(dto);

        assertThat(result.getId()).isNotNull();
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(redisTemplate).convertAndSend(eq("alerts"), messageCaptor.capture());
        assertThat(messageCaptor.getValue()).contains("SUSPICIOUS_ACTIVITY");
    }
}

