package com.finausentry.controller;

import com.finausentry.dto.ApiResponse;
import com.finausentry.dto.DashboardSummaryDto;
import com.finausentry.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes executive AML monitoring and risk summary analytics (FR-09, FR-11).
 */
@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<DashboardSummaryDto>> getSummary() {
        return ResponseEntity.ok(ApiResponse.ok("Dashboard summary retrieved", dashboardService.getDashboardSummary()));
    }
}
