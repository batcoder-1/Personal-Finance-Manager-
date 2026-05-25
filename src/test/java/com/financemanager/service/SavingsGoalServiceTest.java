package com.financemanager.service;

import com.financemanager.dto.SavingsGoalRequest;
import com.financemanager.entity.SavingsGoal;
import com.financemanager.entity.User;
import com.financemanager.exception.ResourceNotFoundException;
import com.financemanager.exception.UnauthorizedException;
import com.financemanager.repository.SavingsGoalRepository;
import com.financemanager.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SavingsGoalServiceTest {

    @Mock
    private SavingsGoalRepository savingsGoalRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private SavingsGoalService savingsGoalService;

    private User testUser;
    private SavingsGoal testGoal;
    private SavingsGoalRequest goalRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .password("password")
                .fullName("Test User")
                .active(true)
                .build();

        testGoal = SavingsGoal.builder()
                .id(1L)
                .goalName("Emergency Fund")
                .targetAmount(new BigDecimal("10000.00"))
                .targetDate(LocalDate.now().plusMonths(6))
                .startDate(LocalDate.now())
                .user(testUser)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        goalRequest = SavingsGoalRequest.builder()
                .goalName("Emergency Fund")
                .targetAmount(new BigDecimal("10000.00"))
                .targetDate(LocalDate.now().plusMonths(6))
                .build();
    }

    @Test
    void testCreateSavingsGoalSuccess() {
        when(userService.getCurrentUserEntity()).thenReturn(testUser);
        when(savingsGoalRepository.save(any(SavingsGoal.class))).thenReturn(testGoal);
        when(transactionRepository.sumByUserAndTypeAndDateRange(any(), any(), any(), any()))
                .thenReturn(new BigDecimal("5000.00"));

        var response = savingsGoalService.createSavingsGoal(goalRequest);

        assertNotNull(response);
        assertEquals("Emergency Fund", response.getGoalName());
        assertEquals(new BigDecimal("10000.00"), response.getTargetAmount());
        verify(savingsGoalRepository, times(1)).save(any(SavingsGoal.class));
    }

    @Test
    void testGetAllSavingsGoalsSuccess() {
        List<SavingsGoal> goals = new ArrayList<>();
        goals.add(testGoal);

        when(userService.getCurrentUserEntity()).thenReturn(testUser);
        when(savingsGoalRepository.findByUser(testUser)).thenReturn(goals);
        when(transactionRepository.sumByUserAndTypeAndDateRange(any(), any(), any(), any()))
                .thenReturn(new BigDecimal("5000.00"));

        var responses = savingsGoalService.getAllSavingsGoals();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        verify(savingsGoalRepository, times(1)).findByUser(testUser);
    }

    @Test
    void testGetSavingsGoalByIdSuccess() {
        when(userService.getCurrentUserEntity()).thenReturn(testUser);
        when(savingsGoalRepository.findById(1L)).thenReturn(Optional.of(testGoal));
        when(transactionRepository.sumByUserAndTypeAndDateRange(any(), any(), any(), any()))
                .thenReturn(new BigDecimal("5000.00"));

        var response = savingsGoalService.getSavingsGoalById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Emergency Fund", response.getGoalName());
        verify(savingsGoalRepository, times(1)).findById(1L);
    }

    @Test
    void testGetSavingsGoalByIdUnauthorized() {
        User otherUser = User.builder()
                .id(2L)
                .email("other@example.com")
                .build();

        when(userService.getCurrentUserEntity()).thenReturn(otherUser);
        when(savingsGoalRepository.findById(1L)).thenReturn(Optional.of(testGoal));

        assertThrows(UnauthorizedException.class, () -> savingsGoalService.getSavingsGoalById(1L));
    }

    @Test
    void testDeleteSavingsGoalSuccess() {
        when(userService.getCurrentUserEntity()).thenReturn(testUser);
        when(savingsGoalRepository.findById(1L)).thenReturn(Optional.of(testGoal));

        savingsGoalService.deleteSavingsGoal(1L);

        verify(savingsGoalRepository, times(1)).delete(testGoal);
    }

    @Test
    void testDeleteSavingsGoalNotFound() {
        when(userService.getCurrentUserEntity()).thenReturn(testUser);
        when(savingsGoalRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> savingsGoalService.deleteSavingsGoal(1L));
    }
}
