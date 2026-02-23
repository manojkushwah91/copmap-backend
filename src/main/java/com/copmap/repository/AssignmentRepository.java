package com.copmap.repository;

import com.copmap.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AssignmentRepository extends JpaRepository<Assignment, UUID> {
    boolean existsByOperationIdAndUserId(UUID operationId, UUID userId);
    List<Assignment> findByOperationId(UUID operationId);
}
