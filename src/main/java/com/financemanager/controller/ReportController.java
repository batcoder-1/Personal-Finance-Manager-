package com.financemanager.controller;

import com.financemanager.dto.ApiResponse;
import com.financemanager.dto.MonthlyReportResponse;
import com.financemanager.dto.YearlyReportResponse;
import com.financemanager.service.ReportService;
import com.financemanager.util.ResponseUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for report and analytics operations
 */
@Slf4j
@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasRole('USER')")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * Get monthly report
     * GET /api/reports/monthly/{year}/{month}
     */
    @GetMapping("/monthly/{year}/{month}")
    public ResponseEntity<ApiResponse> getMonthlyReport(
            @PathVariable Integer year,
            @PathVariable Integer month) {
        log.info("Get monthly report request - year: {}, month: {}", year, month);
        MonthlyReportResponse report = reportService.getMonthlyReport(year, month);
        return ResponseUtils.success(report, "Monthly report generated successfully");
    }

    /**
     * Get yearly report
     * GET /api/reports/yearly/{year}
     */
    @GetMapping("/yearly/{year}")
    public ResponseEntity<ApiResponse> getYearlyReport(@PathVariable Integer year) {
        log.info("Get yearly report request - year: {}", year);
        YearlyReportResponse report = reportService.getYearlyReport(year);
        return ResponseUtils.success(report, "Yearly report generated successfully");
    }
}
