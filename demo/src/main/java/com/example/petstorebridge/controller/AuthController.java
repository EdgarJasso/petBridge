package com.example.petstorebridge.controller;

import com.example.petstorebridge.dto.request.LoginRequest;
import com.example.petstorebridge.dto.response.ApiResponse;
import com.example.petstorebridge.dto.response.AuthResponse;
import com.example.petstorebridge.service.AuthService;
import com.example.petstorebridge.util.TransactionIdGenerator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "JWT Authentication endpoints")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Login and obtain JWT token",
               description = "Credentials: admin / admin123")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        AuthResponse authResponse = authService.login(loginRequest);
        return ResponseEntity.ok(ApiResponse.<AuthResponse>builder()
                .transactionId(TransactionIdGenerator.generate())
                .dateCreated(LocalDateTime.now())
                .message("Login successful")
                .data(authResponse)
                .build());
    }
}
