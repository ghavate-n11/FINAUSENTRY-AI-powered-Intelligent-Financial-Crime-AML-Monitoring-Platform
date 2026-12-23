package com.finausentry.controller;

import com.finausentry.dto.ApiResponse;
import com.finausentry.dto.SystemHealthResponse;
import com.finausentry.repository.TransactionRepository;
import com.finausentry.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class SystemHealthController {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    @Value("${spring.application.name:FINAUSENTRY}")
    private String applicationName;

    public SystemHealthController(UserRepository userRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getHealth() {
        Map<String, Object> health = new LinkedHashMap<>();
        health.put("status", "UP");
        health.put("service", applicationName);
        health.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(ApiResponse.ok("FINAUSENTRY AML Engine is operational", health));
    }

    @GetMapping("/system/status")
    public ResponseEntity<ApiResponse<SystemHealthResponse>> getSystemStatus() {
        SystemHealthResponse response = new SystemHealthResponse();
        response.setPlatform("FINAUSENTRY - AI-Powered Financial Crime & AML Platform");
        response.setVersion("1.0.0-SNAPSHOT");
        response.setStatus("OPERATIONAL");
        response.setEnvironment("Development / Sandbox");

        Map<String, Object> modules = new LinkedHashMap<>();
        modules.put("authenticationModule", "ACTIVE (JWT + RBAC)");
        modules.put("userManagementModule", "ACTIVE");
        modules.put("transactionModule", "ACTIVE");
        modules.put("monitoringEngine", "ACTIVE");
        modules.put("alertingModule", "ACTIVE");
        modules.put("caseManagementModule", "ACTIVE");
        modules.put("dashboardModule", "ACTIVE");
        modules.put("aiAssistantModule", "ACTIVE");
        modules.put("auditLogModule", "ACTIVE");
        response.setModules(modules);

        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("registeredUsers", userRepository.count());
        metrics.put("monitoredTransactions", transactionRepository.count());
        metrics.put("flaggedSuspicious", transactionRepository.countSuspiciousTransactions());
        metrics.put("availableProcessors", Runtime.getRuntime().availableProcessors());
        metrics.put("freeMemoryMB", Runtime.getRuntime().freeMemory() / (1024 * 1024));
        metrics.put("totalMemoryMB", Runtime.getRuntime().totalMemory() / (1024 * 1024));
        response.setMetrics(metrics);

        return ResponseEntity.ok(ApiResponse.ok("System status retrieved successfully", response));
    }
}

