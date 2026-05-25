package com.financemanager.service;

import com.financemanager.dto.MonthlyReportResponse;
import com.financemanager.dto.YearlyReportResponse;
import com.financemanager.entity.CategoryType;
import com.financemanager.entity.Transaction;
import com.financemanager.entity.TransactionType;
import com.financemanager.entity.User;
import com.financemanager.repository.TransactionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for generating financial reports and analytics
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class ReportService {

    private final TransactionRepository transactionRepository;
    private final UserService userService;

    public ReportService(TransactionRepository transactionRepository, UserService userService) {
        this.transactionRepository = transactionRepository;
        this.userService = userService;
    }

    /**
     * Generate monthly report for a specific year and month
     */
    public MonthlyReportResponse getMonthlyReport(Integer year, Integer month) {
        log.info("Generating monthly report for {}/{}", year, month);
        User user = userService.getCurrentUserEntity();

        // Get date range for the month
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        // Get all transactions for the month
        List<Transaction> transactions = transactionRepository.findByUserAndTypeAndDateRange(
                user, TransactionType.INCOME, startDate, endDate
        );
        transactions.addAll(transactionRepository.findByUserAndTypeAndDateRange(
                user, TransactionType.EXPENSE, startDate, endDate
        ));

        // Calculate totals
        BigDecimal totalIncome = transactionRepository.sumByUserAndTypeAndDateRange(
                user, TransactionType.INCOME, startDate, endDate
        );

        BigDecimal totalExpense = transactionRepository.sumByUserAndTypeAndDateRange(
                user, TransactionType.EXPENSE, startDate, endDate
        );

        BigDecimal netSavings = totalIncome.subtract(totalExpense);

        // Group by category
        Map<String, BigDecimal> incomeByCategory = transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .collect(Collectors.groupingBy(
                        t -> t.getCategory().getName(),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        Map<String, BigDecimal> expenseByCategory = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        t -> t.getCategory().getName(),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        return MonthlyReportResponse.builder()
                .year(year)
                .month(month)
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .netSavings(netSavings)
                .incomeByCategory(incomeByCategory)
                .expenseByCategory(expenseByCategory)
                .generatedAt(java.time.LocalDateTime.now())
                .build();
    }

    /**
     * Generate yearly report for a specific year
     */
    public YearlyReportResponse getYearlyReport(Integer year) {
        log.info("Generating yearly report for {}", year);
        User user = userService.getCurrentUserEntity();

        // Get date range for the year
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);

        // Get all transactions for the year
        List<Transaction> transactions = transactionRepository.findByUserAndTypeAndDateRange(
                user, TransactionType.INCOME, startDate, endDate
        );
        transactions.addAll(transactionRepository.findByUserAndTypeAndDateRange(
                user, TransactionType.EXPENSE, startDate, endDate
        ));

        // Calculate totals
        BigDecimal totalIncome = transactionRepository.sumByUserAndTypeAndDateRange(
                user, TransactionType.INCOME, startDate, endDate
        );

        BigDecimal totalExpense = transactionRepository.sumByUserAndTypeAndDateRange(
                user, TransactionType.EXPENSE, startDate, endDate
        );

        BigDecimal netSavings = totalIncome.subtract(totalExpense);

        // Group by category
        Map<String, BigDecimal> incomeByCategory = transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .collect(Collectors.groupingBy(
                        t -> t.getCategory().getName(),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        Map<String, BigDecimal> expenseByCategory = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        t -> t.getCategory().getName(),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        return YearlyReportResponse.builder()
                .year(year)
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .netSavings(netSavings)
                .incomeByCategory(incomeByCategory)
                .expenseByCategory(expenseByCategory)
                .generatedAt(java.time.LocalDateTime.now())
                .build();
    }
}
