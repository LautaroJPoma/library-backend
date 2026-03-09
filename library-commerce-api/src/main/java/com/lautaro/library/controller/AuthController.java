package com.lautaro.library.controller;

import com.lautaro.library.dto.auth.RegisterRequest;
import com.lautaro.library.dto.auth.AuthRequest;
import com.lautaro.library.dto.auth.AuthResponse;
import com.lautaro.library.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
/**
 * REST controller responsible for authentication operations.
 *
 * <p>Provides endpoints for user login and registration.</p>
 */
@RestController
@Validated
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Authenticates a user and returns a JWT token.
     *
     * @param request authentication request containing email and password
     * @return {@link AuthResponse} containing the generated JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /**
     * Registers a new user and returns a JWT token.
     *
     * <p>Creates the user, encrypts the password and generates
     * an authentication token.</p>
     *
     * @param request registration data
     * @return {@link AuthResponse} containing the generated JWT token
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(201).body(authService.register(request));
    }
}