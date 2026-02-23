package com.copmap.service;

import com.copmap.entity.Assignment;
import com.copmap.entity.Operation;
import com.copmap.entity.Status;
import com.copmap.entity.User;
import com.copmap.repository.AssignmentRepository;
import com.copmap.repository.OperationRepository;
import com.copmap.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final OperationRepository operationRepository;
    private final UserRepository userRepository;

    public AssignmentService(AssignmentRepository assignmentRepository,
                             OperationRepository operationRepository,
                             UserRepository userRepository) {
        this.assignmentRepository = assignmentRepository;
        this.operationRepository = operationRepository;
        this.userRepository = userRepository;
    }

    /**
     * Assigns a user to an operation if they are available.
     * Availability is currently defined as "not already assigned to this operation"
     * and the operation not being closed.
     */
    @Transactional
    public Assignment assignToOperation(UUID operationId, UUID userId) {
        Operation operation = operationRepository.findById(operationId)
                .orElseThrow(() -> new IllegalArgumentException("Operation not found: " + operationId));

        if (operation.getStatus() == Status.CLOSED) {
            throw new IllegalStateException("Cannot assign user to a closed operation");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        boolean alreadyAssigned = assignmentRepository.existsByOperationIdAndUserId(operationId, userId);
        if (alreadyAssigned) {
            throw new IllegalStateException("User is already assigned to this operation");
        }

        Assignment assignment = new Assignment();
        assignment.setOperation(operation);
        assignment.setUser(user);
        assignment.setAssignedTime(LocalDateTime.now());

        return assignmentRepository.save(assignment);
    }
}

