package com.copmap.controller;

import com.copmap.dto.AlertDTO;
import com.copmap.entity.Alert;
import com.copmap.service.AlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;

@RestController
public class AlertController {

    @Autowired
    private AlertService service;

    @Operation(summary = "Create an in-field alert (OFFICER)")
    @PreAuthorize("hasRole('OFFICER')")
    @PostMapping("/alerts")
    public Alert create(@RequestBody AlertDTO dto) {
        return service.create(dto);
    }
}
