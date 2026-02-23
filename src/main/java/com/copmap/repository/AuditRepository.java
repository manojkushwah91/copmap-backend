package com.copmap.repository;

import com.copmap.entity.Audit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AuditRepository extends JpaRepository<Audit, UUID> {

    List<Audit> findByOperationIdOrderByTimestampAsc(UUID operationId);
}

