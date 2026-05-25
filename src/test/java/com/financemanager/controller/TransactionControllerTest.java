package com.financemanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.financemanager.dto.TransactionRequest;
import com.financemanager.dto.TransactionResponse;
import com.financemanager.entity.TransactionType;
import com.financemanager.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

import org.mockito.ArgumentMatchers;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(TransactionController.class)
@WithMockUser(username = "test@example.com", roles = "USER")
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TransactionService transactionService;

    private TransactionRequest transactionRequest;
    private TransactionResponse transactionResponse;

    @BeforeEach
    void setUp() {
        transactionRequest = TransactionRequest.builder()
                .amount(new BigDecimal("50.00"))
                .date(LocalDate.now())
                .description("Grocery shopping")
                .type(TransactionType.EXPENSE)
                .categoryId(1L)
                .build();

        transactionResponse = TransactionResponse.builder()
                .id(1L)
                .amount(new BigDecimal("50.00"))
                .date(LocalDate.now())
                .description("Grocery shopping")
                .type(TransactionType.EXPENSE)
                .categoryId(1L)
                .categoryName("Food")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testCreateTransactionSuccess() throws Exception {
        when(transactionService.createTransaction(ArgumentMatchers.any(TransactionRequest.class)))
                .thenReturn(transactionResponse);

        mockMvc.perform(post("/api/transactions")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transactionRequest)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.amount", is(50.0)))
                .andExpect(jsonPath("$.data.categoryName", is("Food")));
    }

    @Test
    void testCreateTransactionInvalidAmount() throws Exception {
        transactionRequest.setAmount(new BigDecimal("-10.00"));

        mockMvc.perform(post("/api/transactions")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transactionRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)));
    }

    @Test
    void testGetAllTransactionsSuccess() throws Exception {
        Page<TransactionResponse> page = new PageImpl<>(Arrays.asList(transactionResponse));
        when(transactionService.getAllTransactions(ArgumentMatchers.any(PageRequest.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/transactions"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.pageNumber", is(0)))
                .andExpect(jsonPath("$.data.totalElements", is(1)));
    }

    @Test
    void testGetTransactionByIdSuccess() throws Exception {
        when(transactionService.getTransactionById(1L)).thenReturn(transactionResponse);

        mockMvc.perform(get("/api/transactions/{id}", 1L))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.id", is(1)))
                .andExpect(jsonPath("$.data.description", is("Grocery shopping")));
    }

    @Test
    void testUpdateTransactionSuccess() throws Exception {
        when(transactionService.updateTransaction(eq(1L), ArgumentMatchers.any(TransactionRequest.class)))
                .thenReturn(transactionResponse);

        mockMvc.perform(put("/api/transactions/{id}", 1L)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transactionRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.id", is(1)));
    }

    @Test
    void testDeleteTransactionSuccess() throws Exception {
        mockMvc.perform(delete("/api/transactions/{id}", 1L)
                .with(csrf()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", containsString("deleted")));
    }
}
