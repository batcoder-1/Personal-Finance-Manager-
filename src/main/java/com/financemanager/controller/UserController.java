package com.financemanager.controller;

import com.financemanager.dto.ApiResponse;
import com.financemanager.dto.UserResponse;
import com.financemanager.service.UserService;
import com.financemanager.util.ResponseUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for user operations
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('USER')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Get current authenticated user
     * GET /api/users/me
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse> getCurrentUser() {
        log.info("Get current user request");
        UserResponse userResponse = userService.getCurrentUser();
        return ResponseUtils.success(userResponse, "User information retrieved successfully");
    }
}
