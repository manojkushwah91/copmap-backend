package com.copmap.service;

import com.copmap.entity.ActionType;
import com.copmap.entity.Audit;
import com.copmap.repository.AuditRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuditService {

    private final AuditRepository auditRepository;

    public AuditService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    /**
     * Persist a simple audit trail entry for important lifecycle events.
     */
    @Async
    public void logAction(ActionType actionType, UUID userId, UUID operationId, String details) {
        Audit audit = new Audit();
        audit.setActionType(actionType);
        audit.setTimestamp(LocalDateTime.now());
        audit.setUserId(userId);
        audit.setOperationId(operationId);
        audit.setDetails(details);
        auditRepository.save(audit);
    }
}

