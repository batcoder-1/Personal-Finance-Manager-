package com.financemanager.service;

import com.financemanager.dto.TransactionRequest;
import com.financemanager.entity.Category;
import com.financemanager.entity.CategoryType;
import com.financemanager.entity.Transaction;
import com.financemanager.entity.TransactionType;
import com.financemanager.entity.User;
import com.financemanager.exception.ResourceNotFoundException;
import com.financemanager.exception.UnauthorizedException;
import com.financemanager.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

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
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserService userService;

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private TransactionService transactionService;

    private User testUser;
    private Category testCategory;
    private Transaction testTransaction;
    private TransactionRequest transactionRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .password("password")
                .fullName("Test User")
                .active(true)
                .build();

        testCategory = Category.builder()
                .id(1L)
                .name("Food")
                .type(CategoryType.EXPENSE)
                .isCustom(false)
                .user(testUser)
                .build();

        testTransaction = Transaction.builder()
                .id(1L)
                .amount(new BigDecimal("50.00"))
                .date(LocalDate.now())
                .description("Grocery shopping")
                .type(TransactionType.EXPENSE)
                .user(testUser)
                .category(testCategory)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        transactionRequest = TransactionRequest.builder()
                .amount(new BigDecimal("50.00"))
                .date(LocalDate.now())
                .description("Grocery shopping")
                .type(TransactionType.EXPENSE)
                .categoryId(1L)
                .build();
    }

    @Test
    void testCreateTransactionSuccess() {
        when(userService.getCurrentUserEntity()).thenReturn(testUser);
        when(categoryService.getCategoryEntityById(1L)).thenReturn(testCategory);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(testTransaction);

        var response = transactionService.createTransaction(transactionRequest);

        assertNotNull(response);
        assertEquals(new BigDecimal("50.00"), response.getAmount());
        assertEquals("Grocery shopping", response.getDescription());
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void testGetAllTransactionsSuccess() {
        List<Transaction> transactions = new ArrayList<>();
        transactions.add(testTransaction);
        Page<Transaction> page = new PageImpl<>(transactions, PageRequest.of(0, 10), 1);

        when(userService.getCurrentUserEntity()).thenReturn(testUser);
        when(transactionRepository.findByUserOrderByDateDesc(testUser, PageRequest.of(0, 10)))
                .thenReturn(page);

        var responses = transactionService.getAllTransactions(PageRequest.of(0, 10));

        assertNotNull(responses);
        assertEquals(1, responses.getContent().size());
        verify(transactionRepository, times(1)).findByUserOrderByDateDesc(testUser, PageRequest.of(0, 10));
    }

    @Test
    void testGetTransactionByIdSuccess() {
        when(userService.getCurrentUserEntity()).thenReturn(testUser);
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(testTransaction));

        var response = transactionService.getTransactionById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(transactionRepository, times(1)).findById(1L);
    }

    @Test
    void testGetTransactionByIdUnauthorized() {
        User otherUser = User.builder()
                .id(2L)
                .email("other@example.com")
                .build();

        when(userService.getCurrentUserEntity()).thenReturn(otherUser);
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(testTransaction));

        assertThrows(UnauthorizedException.class, () -> transactionService.getTransactionById(1L));
    }

    @Test
    void testDeleteTransactionSuccess() {
        when(userService.getCurrentUserEntity()).thenReturn(testUser);
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(testTransaction));

        transactionService.deleteTransaction(1L);

        verify(transactionRepository, times(1)).delete(testTransaction);
    }

    @Test
    void testDeleteTransactionNotFound() {
        when(userService.getCurrentUserEntity()).thenReturn(testUser);
        when(transactionRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> transactionService.deleteTransaction(1L));
    }
}
