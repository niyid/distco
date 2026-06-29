package com.techducat.ibedc.controller;

import com.techducat.ibedc.dto.AuthResponse;
import com.techducat.ibedc.service.AgentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthController {

    private final AgentService agentService;

    @Data
    static class LoginRequest {
        @NotBlank String username;
        @NotBlank String password;
    }

    @Operation(summary = "Authenticate agent or operator and receive JWT")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest req) {
        AuthResponse response = agentService.login(req.getUsername(), req.getPassword());
        return ResponseEntity.ok(response);
    }
}
