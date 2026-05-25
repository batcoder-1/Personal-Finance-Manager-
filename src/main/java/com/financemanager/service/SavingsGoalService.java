package com.financemanager.service;

import com.financemanager.dto.SavingsGoalRequest;
import com.financemanager.dto.SavingsGoalResponse;
import com.financemanager.entity.SavingsGoal;
import com.financemanager.entity.TransactionType;
import com.financemanager.entity.User;
import com.financemanager.exception.ResourceNotFoundException;
import com.financemanager.exception.UnauthorizedException;
import com.financemanager.repository.SavingsGoalRepository;
import com.financemanager.repository.TransactionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for savings goal-related operations
 */
@Slf4j
@Service
@Transactional
public class SavingsGoalService {

    private final SavingsGoalRepository savingsGoalRepository;
    private final TransactionRepository transactionRepository;
    private final UserService userService;

    public SavingsGoalService(SavingsGoalRepository savingsGoalRepository,
                            TransactionRepository transactionRepository,
                            UserService userService) {
        this.savingsGoalRepository = savingsGoalRepository;
        this.transactionRepository = transactionRepository;
        this.userService = userService;
    }

    /**
     * Create a new savings goal
     */
    public SavingsGoalResponse createSavingsGoal(SavingsGoalRequest request) {
        log.info("Creating savings goal: {}", request.getGoalName());
        User user = userService.getCurrentUserEntity();

        // Set start date to today if not provided
        LocalDate startDate = request.getStartDate() != null ? request.getStartDate() : LocalDate.now();

        SavingsGoal goal = SavingsGoal.builder()
                .goalName(request.getGoalName())
                .targetAmount(request.getTargetAmount())
                .targetDate(request.getTargetDate())
                .startDate(startDate)
                .user(user)
                .build();

        SavingsGoal savedGoal = savingsGoalRepository.save(goal);
        log.info("Savings goal created successfully with ID: {}", savedGoal.getId());

        return mapToSavingsGoalResponse(savedGoal);
    }

    /**
     * Get all savings goals for current user
     */
    public List<SavingsGoalResponse> getAllSavingsGoals() {
        log.debug("Fetching all savings goals for current user");
        User user = userService.getCurrentUserEntity();

        List<SavingsGoal> goals = savingsGoalRepository.findByUser(user);
        return goals.stream()
                .map(this::mapToSavingsGoalResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get savings goal by ID with access control and progress calculation
     */
    public SavingsGoalResponse getSavingsGoalById(Long goalId) {
        log.debug("Fetching savings goal by ID: {}", goalId);
        User user = userService.getCurrentUserEntity();

        SavingsGoal goal = savingsGoalRepository.findById(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("Savings goal not found with ID: " + goalId));

        // Verify goal belongs to current user
        if (!goal.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You don't have access to this savings goal");
        }

        return mapToSavingsGoalResponse(goal);
    }

    /**
     * Update a savings goal
     */
    public SavingsGoalResponse updateSavingsGoal(Long goalId, SavingsGoalRequest request) {
        log.info("Updating savings goal ID: {}", goalId);
        User user = userService.getCurrentUserEntity();

        SavingsGoal goal = savingsGoalRepository.findById(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("Savings goal not found with ID: " + goalId));

        // Verify goal belongs to current user
        if (!goal.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You don't have access to this savings goal");
        }

        // Update fields
        goal.setGoalName(request.getGoalName());
        goal.setTargetAmount(request.getTargetAmount());
        goal.setTargetDate(request.getTargetDate());

        SavingsGoal updatedGoal = savingsGoalRepository.save(goal);
        log.info("Savings goal updated successfully: {}", goalId);

        return mapToSavingsGoalResponse(updatedGoal);
    }

    /**
     * Delete a savings goal
     */
    public void deleteSavingsGoal(Long goalId) {
        log.info("Deleting savings goal ID: {}", goalId);
        User user = userService.getCurrentUserEntity();

        SavingsGoal goal = savingsGoalRepository.findById(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("Savings goal not found with ID: " + goalId));

        // Verify goal belongs to current user
        if (!goal.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You don't have access to this savings goal");
        }

        savingsGoalRepository.delete(goal);
        log.info("Savings goal deleted successfully: {}", goalId);
    }

    /**
     * Calculate progress for a savings goal
     */
    private BigDecimal calculateProgress(SavingsGoal goal) {
        LocalDate startDate = goal.getStartDate();
        LocalDate today = LocalDate.now();

        // Get income and expenses since goal start date
        BigDecimal totalIncome = transactionRepository.sumByUserAndTypeAndDateRange(
                goal.getUser(), TransactionType.INCOME, startDate, today
        );

        BigDecimal totalExpense = transactionRepository.sumByUserAndTypeAndDateRange(
                goal.getUser(), TransactionType.EXPENSE, startDate, today
        );

        // Progress = Income - Expenses
        return totalIncome.subtract(totalExpense);
    }

    /**
     * Map SavingsGoal entity to SavingsGoalResponse DTO with progress calculation
     */
    private SavingsGoalResponse mapToSavingsGoalResponse(SavingsGoal goal) {
        BigDecimal currentProgress = calculateProgress(goal);
        BigDecimal remainingAmount = goal.getTargetAmount().subtract(currentProgress);
        double progressPercentage = goal.getTargetAmount().compareTo(BigDecimal.ZERO) > 0 ?
                (currentProgress.doubleValue() / goal.getTargetAmount().doubleValue()) * 100 :
                0;

        return SavingsGoalResponse.builder()
                .id(goal.getId())
                .goalName(goal.getGoalName())
                .targetAmount(goal.getTargetAmount())
                .targetDate(goal.getTargetDate())
                .startDate(goal.getStartDate())
                .currentProgress(currentProgress)
                .remainingAmount(remainingAmount)
                .progressPercentage(progressPercentage)
                .createdAt(goal.getCreatedAt())
                .updatedAt(goal.getUpdatedAt())
                .build();
    }
}
