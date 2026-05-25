package com.financemanager.controller;

import com.financemanager.dto.ApiResponse;
import com.financemanager.dto.SavingsGoalRequest;
import com.financemanager.dto.SavingsGoalResponse;
import com.financemanager.service.SavingsGoalService;
import com.financemanager.util.ResponseUtils;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for savings goal operations
 */
@Slf4j
@RestController
@RequestMapping("/api/goals")
@PreAuthorize("hasRole('USER')")
public class SavingsGoalController {

    private final SavingsGoalService savingsGoalService;

    public SavingsGoalController(SavingsGoalService savingsGoalService) {
        this.savingsGoalService = savingsGoalService;
    }

    /**
     * Create a new savings goal
     * POST /api/goals
     */
    @PostMapping
    public ResponseEntity<ApiResponse> createSavingsGoal(@Valid @RequestBody SavingsGoalRequest request) {
        log.info("Create savings goal request: {}", request.getGoalName());
        SavingsGoalResponse goalResponse = savingsGoalService.createSavingsGoal(request);
        return ResponseUtils.created(goalResponse, "Savings goal created successfully");
    }

    /**
     * Get all savings goals
     * GET /api/goals
     */
    @GetMapping
    public ResponseEntity<ApiResponse> getAllSavingsGoals() {
        log.info("Get all savings goals request");
        List<SavingsGoalResponse> goals = savingsGoalService.getAllSavingsGoals();
        return ResponseUtils.success(goals, "Savings goals retrieved successfully");
    }

    /**
     * Get savings goal by ID with progress
     * GET /api/goals/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getSavingsGoalById(@PathVariable Long id) {
        log.info("Get savings goal by ID: {}", id);
        SavingsGoalResponse goal = savingsGoalService.getSavingsGoalById(id);
        return ResponseUtils.success(goal, "Savings goal retrieved successfully");
    }

    /**
     * Update a savings goal
     * PUT /api/goals/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateSavingsGoal(
            @PathVariable Long id,
            @Valid @RequestBody SavingsGoalRequest request) {
        log.info("Update savings goal request - ID: {}", id);
        SavingsGoalResponse goalResponse = savingsGoalService.updateSavingsGoal(id, request);
        return ResponseUtils.success(goalResponse, "Savings goal updated successfully");
    }

    /**
     * Delete a savings goal
     * DELETE /api/goals/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteSavingsGoal(@PathVariable Long id) {
        log.info("Delete savings goal request - ID: {}", id);
        savingsGoalService.deleteSavingsGoal(id);
        return ResponseUtils.success("Savings goal deleted successfully");
    }
}
