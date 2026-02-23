package com.copmap.controller;

import com.copmap.dto.OperationDTO;
import com.copmap.entity.Operation;
import com.copmap.service.OperationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@io.swagger.v3.oas.annotations.Operation(
    summary = "Create a new operation (PATROL/BANDOBAST)"
)

@RestController
@RequestMapping("/operations")
public class OperationController {

    @Autowired
    private OperationService service;

    @Operation(summary = "Create a new operation (PATROL/BANDOBAST)")
    @PreAuthorize("hasRole('PLANNER')")
    @PostMapping
    public Operation create(@RequestBody OperationDTO dto) {
        return service.create(dto);
    }

    @Operation(summary = "Assign an officer to an operation")
    @PreAuthorize("hasRole('PLANNER')")
    @PostMapping("/{id}/assign/{userId}")
    public void assign(@PathVariable UUID id, @PathVariable UUID userId) {
        service.assign(id, userId);
    }

    @Operation(summary = "Close an operation and stop monitoring")
    @PreAuthorize("hasRole('SUPERVISOR')")
    @PostMapping("/{id}/close")
    public void close(@PathVariable UUID id) {
        service.close(id);
    }

    @Operation(summary = "Generate PDF report for an operation")
    @GetMapping("/{id}/report")
    public byte[] getReport(@PathVariable UUID id) {
        return service.generateReport(id);
    }
}
