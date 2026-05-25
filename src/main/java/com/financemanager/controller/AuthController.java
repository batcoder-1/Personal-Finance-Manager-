package com.financemanager.controller;

import com.financemanager.dto.ApiResponse;
import com.financemanager.dto.LoginRequest;
import com.financemanager.dto.RegisterRequest;
import com.financemanager.dto.UserResponse;
import com.financemanager.service.AuthService;
import com.financemanager.util.ResponseUtils;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for authentication operations
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Register a new user
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Register request for email: {}", request.getEmail());
        UserResponse userResponse = authService.register(request);
        return ResponseUtils.created(userResponse, "User registered successfully");
    }

    /**
     * Login user
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@Valid @RequestBody LoginRequest request, HttpSession session) {
        log.info("Login request for email: {}", request.getEmail());
        UserResponse userResponse = authService.login(request);
        
        // Session is automatically created by Spring Security
        log.debug("Session created for user: {}", request.getEmail());
        
        return ResponseUtils.success(userResponse, "User logged in successfully");
    }

    /**
     * Logout user
     * POST /api/auth/logout
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(HttpSession session) {
        log.info("Logout request");
        
        // Clear security context
        SecurityContextHolder.clearContext();
        
        // Invalidate session
        session.invalidate();
        
        return ResponseUtils.success("User logged out successfully");
    }
}
