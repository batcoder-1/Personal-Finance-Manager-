package com.financemanager.service;

import com.financemanager.dto.TransactionRequest;
import com.financemanager.dto.TransactionResponse;
import com.financemanager.entity.Category;
import com.financemanager.entity.Transaction;
import com.financemanager.entity.User;
import com.financemanager.exception.ResourceNotFoundException;
import com.financemanager.exception.UnauthorizedException;
import com.financemanager.repository.TransactionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Service for transaction-related operations
 */
@Slf4j
@Service
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserService userService;
    private final CategoryService categoryService;

    public TransactionService(TransactionRepository transactionRepository,
                            UserService userService,
                            CategoryService categoryService) {
        this.transactionRepository = transactionRepository;
        this.userService = userService;
        this.categoryService = categoryService;
    }

    /**
     * Create a new transaction
     */
    public TransactionResponse createTransaction(TransactionRequest request) {
        log.info("Creating transaction with amount: {} and type: {}", request.getAmount(), request.getType());
        User user = userService.getCurrentUserEntity();

        // Validate category exists and belongs to user
        Category category = categoryService.getCategoryEntityById(request.getCategoryId());

        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .date(request.getDate())
                .description(request.getDescription())
                .type(request.getType())
                .user(user)
                .category(category)
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Transaction created successfully with ID: {}", savedTransaction.getId());

        return mapToTransactionResponse(savedTransaction);
    }

    /**
     * Get all transactions for current user (paginated)
     */
    public Page<TransactionResponse> getAllTransactions(Pageable pageable) {
        log.debug("Fetching all transactions for current user with pagination");
        User user = userService.getCurrentUserEntity();

        return transactionRepository.findByUserOrderByDateDesc(user, pageable)
                .map(this::mapToTransactionResponse);
    }

    /**
     * Get transactions filtered by date range (paginated)
     */
    public Page<TransactionResponse> getTransactionsByDateRange(
            LocalDate startDate, LocalDate endDate, Pageable pageable) {
        log.debug("Fetching transactions for date range: {} to {}", startDate, endDate);
        User user = userService.getCurrentUserEntity();

        return transactionRepository.findByUserAndDateRange(user, startDate, endDate, pageable)
                .map(this::mapToTransactionResponse);
    }

    /**
     * Get transactions filtered by category (paginated)
     */
    public Page<TransactionResponse> getTransactionsByCategory(Long categoryId, Pageable pageable) {
        log.debug("Fetching transactions for category ID: {}", categoryId);
        User user = userService.getCurrentUserEntity();

        // Verify category belongs to user
        categoryService.getCategoryById(categoryId);

        return transactionRepository.findByUserAndCategory(user, categoryId, pageable)
                .map(this::mapToTransactionResponse);
    }

    /**
     * Get transaction by ID with access control
     */
    public TransactionResponse getTransactionById(Long transactionId) {
        log.debug("Fetching transaction by ID: {}", transactionId);
        User user = userService.getCurrentUserEntity();

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with ID: " + transactionId));

        // Verify transaction belongs to current user
        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You don't have access to this transaction");
        }

        return mapToTransactionResponse(transaction);
    }

    /**
     * Update a transaction
     */
    public TransactionResponse updateTransaction(Long transactionId, TransactionRequest request) {
        log.info("Updating transaction ID: {}", transactionId);
        User user = userService.getCurrentUserEntity();

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with ID: " + transactionId));

        // Verify transaction belongs to current user
        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You don't have access to this transaction");
        }

        // Date cannot be updated
        if (!request.getDate().equals(transaction.getDate())) {
            throw new com.financemanager.exception.InvalidOperationException("Cannot update transaction date");
        }

        // Update transaction fields
        Category category = categoryService.getCategoryEntityById(request.getCategoryId());
        transaction.setAmount(request.getAmount());
        transaction.setDescription(request.getDescription());
        transaction.setType(request.getType());
        transaction.setCategory(category);

        Transaction updatedTransaction = transactionRepository.save(transaction);
        log.info("Transaction updated successfully: {}", transactionId);

        return mapToTransactionResponse(updatedTransaction);
    }

    /**
     * Delete a transaction
     */
    public void deleteTransaction(Long transactionId) {
        log.info("Deleting transaction ID: {}", transactionId);
        User user = userService.getCurrentUserEntity();

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with ID: " + transactionId));

        // Verify transaction belongs to current user
        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You don't have access to this transaction");
        }

        transactionRepository.delete(transaction);
        log.info("Transaction deleted successfully: {}", transactionId);
    }

    /**
     * Map Transaction entity to TransactionResponse DTO
     */
    private TransactionResponse mapToTransactionResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .amount(transaction.getAmount())
                .date(transaction.getDate())
                .description(transaction.getDescription())
                .type(transaction.getType())
                .categoryId(transaction.getCategory().getId())
                .categoryName(transaction.getCategory().getName())
                .createdAt(transaction.getCreatedAt())
                .updatedAt(transaction.getUpdatedAt())
                .build();
    }
}
