package com.finausentry.controller;

import com.finausentry.dto.ApiResponse;
import com.finausentry.dto.RuleUpdateRequest;
import com.finausentry.model.MonitoringRule;
import com.finausentry.service.MonitoringRuleService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Exposes configurable AML Monitoring Rules (FR-05).
 */
@RestController
@RequestMapping("/api/v1/rules")
public class MonitoringRuleController {

    private final MonitoringRuleService ruleService;

    public MonitoringRuleController(MonitoringRuleService ruleService) {
        this.ruleService = ruleService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MonitoringRule>>> getAllRules() {
        List<MonitoringRule> rules = ruleService.getAllRules();
        return ResponseEntity.ok(ApiResponse.ok("Retrieved " + rules.size() + " monitoring rules", rules));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MonitoringRule>> updateRule(
            @PathVariable Long id,
            @RequestBody RuleUpdateRequest request) {
        MonitoringRule updated = ruleService.updateRule(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Monitoring rule updated", updated));
    }
}
