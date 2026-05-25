package com.financemanager.controller;

import com.financemanager.dto.ApiResponse;
import com.financemanager.dto.TransactionRequest;
import com.financemanager.dto.TransactionResponse;
import com.financemanager.service.TransactionService;
import com.financemanager.util.ResponseUtils;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for transaction operations
 */
@Slf4j
@RestController
@RequestMapping("/api/transactions")
@PreAuthorize("hasRole('USER')")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /**
     * Create a new transaction
     * POST /api/transactions
     */
    @PostMapping
    public ResponseEntity<ApiResponse> createTransaction(@Valid @RequestBody TransactionRequest request) {
        log.info("Create transaction request with amount: {}", request.getAmount());
        TransactionResponse transactionResponse = transactionService.createTransaction(request);
        return ResponseUtils.created(transactionResponse, "Transaction created successfully");
    }

    /**
     * Get all transactions with pagination and sorting
     * GET /api/transactions?page=0&size=10&sort=date,desc
     */
    @GetMapping
    public ResponseEntity<ApiResponse> getAllTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("Get all transactions request - page: {}, size: {}", page, size);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());
        Page<TransactionResponse> transactions = transactionService.getAllTransactions(pageable);
        
        return ResponseUtils.success(buildPaginationResponse(transactions), "Transactions retrieved successfully");
    }

    /**
     * Get transactions filtered by date range
     * GET /api/transactions?startDate=2024-01-01&endDate=2024-12-31
     */
    @GetMapping(params = {"startDate", "endDate"})
    public ResponseEntity<ApiResponse> getTransactionsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("Get transactions by date range - startDate: {}, endDate: {}", startDate, endDate);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());
        Page<TransactionResponse> transactions = transactionService.getTransactionsByDateRange(startDate, endDate, pageable);
        
        return ResponseUtils.success(buildPaginationResponse(transactions), "Transactions retrieved successfully");
    }

    /**
     * Get transactions filtered by category
     * GET /api/transactions?categoryId=1
     */
    @GetMapping(params = "categoryId")
    public ResponseEntity<ApiResponse> getTransactionsByCategory(
            @RequestParam Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("Get transactions by category - categoryId: {}", categoryId);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());
        Page<TransactionResponse> transactions = transactionService.getTransactionsByCategory(categoryId, pageable);
        
        return ResponseUtils.success(buildPaginationResponse(transactions), "Transactions retrieved successfully");
    }

    /**
     * Get transaction by ID
     * GET /api/transactions/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getTransactionById(@PathVariable Long id) {
        log.info("Get transaction by ID: {}", id);
        TransactionResponse transaction = transactionService.getTransactionById(id);
        return ResponseUtils.success(transaction, "Transaction retrieved successfully");
    }

    /**
     * Update a transaction
     * PUT /api/transactions/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateTransaction(
            @PathVariable Long id,
            @Valid @RequestBody TransactionRequest request) {
        log.info("Update transaction request - ID: {}", id);
        TransactionResponse transactionResponse = transactionService.updateTransaction(id, request);
        return ResponseUtils.success(transactionResponse, "Transaction updated successfully");
    }

    /**
     * Delete a transaction
     * DELETE /api/transactions/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteTransaction(@PathVariable Long id) {
        log.info("Delete transaction request - ID: {}", id);
        transactionService.deleteTransaction(id);
        return ResponseUtils.success("Transaction deleted successfully");
    }

    /**
     * Build pagination response with metadata
     */
    private Map<String, Object> buildPaginationResponse(Page<?> page) {
        Map<String, Object> response = new HashMap<>();
        response.put("content", page.getContent());
        response.put("pageNumber", page.getNumber());
        response.put("pageSize", page.getSize());
        response.put("totalElements", page.getTotalElements());
        response.put("totalPages", page.getTotalPages());
        response.put("isLast", page.isLast());
        response.put("isFirst", page.isFirst());
        return response;
    }
}
