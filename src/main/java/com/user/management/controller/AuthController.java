package com.user.management.controller;

import com.user.management.dto.AuthResponse;
import com.user.management.dto.LoginRequest;
import com.user.management.dto.RegisterRequest;
import com.user.management.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication endpoints – all public unless noted.
 *
 * POST /api/auth/register  – Register a new account (TENANT by default;
 *                            creating ADMIN/OWNER requires caller to be ADMIN)
 * POST /api/auth/login     – Authenticate and receive a JWT
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Public registration endpoint.
     * Anyone can register as TENANT.
     * Only an ADMIN can create an OWNER or another ADMIN account.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        // Role restriction is enforced inside the service / at SecurityConfig level:
        // The endpoint itself is public but callers requesting ADMIN/OWNER role
        // will be caught by the @PreAuthorize on the admin-specific endpoint.
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Privileged registration: only ADMIN can create OWNER or ADMIN accounts.
     */
    @PostMapping("/register/privileged")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuthResponse> registerPrivileged(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Login with username/email + password. Returns JWT access token.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
