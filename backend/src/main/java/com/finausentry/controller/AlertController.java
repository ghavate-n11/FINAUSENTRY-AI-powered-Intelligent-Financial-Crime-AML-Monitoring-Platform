package com.finausentry.controller;

import com.finausentry.dto.AlertUpdateRequest;
import com.finausentry.dto.ApiResponse;
import com.finausentry.model.Alert;
import com.finausentry.model.AlertStatus;
import com.finausentry.service.AlertService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Exposes Suspicious Activity Alert triage endpoints (FR-05, FR-07).
 */
@RestController
@RequestMapping("/api/v1/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Alert>>> getAllAlerts(
            @RequestParam(required = false) AlertStatus status) {
        List<Alert> alerts = alertService.getAllAlerts(status);
        return ResponseEntity.ok(ApiResponse.ok("Retrieved " + alerts.size() + " alerts", alerts));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Alert>> getAlertById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Alert found", alertService.getAlertById(id)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCIAL_ANALYST', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<ApiResponse<Alert>> updateAlertStatus(
            @PathVariable Long id,
            @Valid @RequestBody AlertUpdateRequest request) {
        Alert updated = alertService.updateAlertStatus(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Alert status updated", updated));
    }
}
