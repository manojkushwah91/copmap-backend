package com.copmap;

import com.copmap.entity.ActionType;
import com.copmap.entity.Audit;
import com.copmap.repository.AuditRepository;
import com.copmap.service.AuditService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock
    private AuditRepository auditRepository;

    @InjectMocks
    private AuditService auditService;

    @Test
    void logAction_persistsAuditEntry() {
        UUID userId = UUID.randomUUID();
        UUID opId = UUID.randomUUID();

        auditService.logAction(ActionType.CREATE, userId, opId, "Created op");

        ArgumentCaptor<Audit> captor = ArgumentCaptor.forClass(Audit.class);
        verify(auditRepository).save(captor.capture());
        Audit saved = captor.getValue();
        assertThat(saved.getActionType()).isEqualTo(ActionType.CREATE);
        assertThat(saved.getUserId()).isEqualTo(userId);
        assertThat(saved.getOperationId()).isEqualTo(opId);
        assertThat(saved.getTimestamp()).isNotNull();
    }
}

