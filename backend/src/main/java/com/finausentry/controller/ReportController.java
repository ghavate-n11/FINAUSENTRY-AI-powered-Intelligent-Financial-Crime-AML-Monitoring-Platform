package com.finausentry.controller;

import com.finausentry.dto.ApiResponse;
import com.finausentry.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Exposes executive compliance summaries and CSV export downloads (FR-11).
 */
@RestController
@RequestMapping("/api/v1/reports")
@PreAuthorize("hasAnyRole('ADMIN', 'FINANCIAL_ANALYST', 'COMPLIANCE_OFFICER')")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getComplianceSummary() {
        return ResponseEntity.ok(ApiResponse.ok("Compliance report summary generated",
                reportService.generateComplianceSummary()));
    }

    @GetMapping(value = "/export/transactions.csv", produces = "text/csv")
    public ResponseEntity<byte[]> downloadTransactionsCsv() {
        byte[] csvBytes = reportService.exportTransactionsCsv().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"finausentry-transactions-report.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvBytes);
    }

    @GetMapping(value = "/export/cases.csv", produces = "text/csv")
    public ResponseEntity<byte[]> downloadCasesCsv() {
        byte[] csvBytes = reportService.exportCasesCsv().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"finausentry-cases-sar-report.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvBytes);
    }
}
