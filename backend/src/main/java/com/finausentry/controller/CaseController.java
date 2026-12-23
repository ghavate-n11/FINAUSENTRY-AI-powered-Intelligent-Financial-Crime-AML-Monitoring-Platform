package com.finausentry.controller;

import com.finausentry.dto.ApiResponse;
import com.finausentry.dto.CaseCreateRequest;
import com.finausentry.dto.CaseUpdateRequest;
import com.finausentry.model.CaseStatus;
import com.finausentry.model.InvestigationCase;
import com.finausentry.service.CaseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Exposes AML Investigation Case & SAR workflow endpoints (FR-08).
 */
@RestController
@RequestMapping("/api/v1/cases")
public class CaseController {

    private final CaseService caseService;

    public CaseController(CaseService caseService) {
        this.caseService = caseService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<InvestigationCase>>> getAllCases(
            @RequestParam(required = false) CaseStatus status) {
        List<InvestigationCase> cases = caseService.getAllCases(status);
        return ResponseEntity.ok(ApiResponse.ok("Retrieved " + cases.size() + " investigation cases", cases));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InvestigationCase>> getCaseById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Case found", caseService.getCaseById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCIAL_ANALYST', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<ApiResponse<InvestigationCase>> createCase(@Valid @RequestBody CaseCreateRequest request) {
        InvestigationCase created = caseService.createCase(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Investigation case created", created));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCIAL_ANALYST', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<ApiResponse<InvestigationCase>> updateCase(
            @PathVariable Long id,
            @RequestBody CaseUpdateRequest request) {
        InvestigationCase updated = caseService.updateCase(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Investigation case updated", updated));
    }
}
