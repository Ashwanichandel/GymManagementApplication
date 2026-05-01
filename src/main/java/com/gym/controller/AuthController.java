package com.gym.controller;

import com.gym.dto.AuthRequest;
import com.gym.entity.User;
import com.gym.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Login, Register, Change Password")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Login and get JWT token")
    public ResponseEntity<AuthRequest.AuthResponse> login(
            @Valid @RequestBody AuthRequest.LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new staff/admin user")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuthRequest.AuthResponse> register(
            @Valid @RequestBody AuthRequest.RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/change-password")
    @Operation(summary = "Change current user's password")
    public ResponseEntity<String> changePassword(
            Authentication authentication,
            @Valid @RequestBody AuthRequest.ChangePasswordRequest request) {
        authService.changePassword(authentication.getName(), request);
        return ResponseEntity.ok("Password changed successfully");
    }

    @GetMapping("/me")
    @Operation(summary = "Get currently authenticated user info")
    public ResponseEntity<User> getCurrentUser(Authentication authentication) {
        User user = authService.getCurrentUser(authentication.getName());
        user.setPassword(null); // Don't expose password hash
        return ResponseEntity.ok(user);
    }
}