package com.copmap.controller;

import com.copmap.entity.User;
import com.copmap.service.JwtService;
import com.copmap.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;

@RestController
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserService userService;

    @Operation(summary = "Register a new user (OFFICER/PLANNER/SUPERVISOR)")
    @PostMapping("/auth/register")
    public User register(@RequestBody User user) {
        return userService.save(user);
    }

    @Operation(summary = "Login and obtain JWT token")
    @PostMapping("/auth/login")
    public ResponseEntity<String> login(@RequestBody User user) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword()));
        String token = jwtService.generateToken(authentication.getPrincipal());
        return ResponseEntity.ok(token);
    }
}
