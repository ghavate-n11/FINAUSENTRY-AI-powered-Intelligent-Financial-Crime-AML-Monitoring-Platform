package com.finausentry.controller;

import com.finausentry.dto.ApiResponse;
import com.finausentry.exception.ResourceNotFoundException;
import com.finausentry.model.Account;
import com.finausentry.model.Customer;
import com.finausentry.model.RiskAssessment;
import com.finausentry.model.RiskLevel;
import com.finausentry.repository.AccountRepository;
import com.finausentry.repository.CustomerRepository;
import com.finausentry.repository.RiskAssessmentRepository;
import com.finausentry.service.AuditService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Exposes KYC Customer Profiles, Financial Accounts, and RiskAssessment audit trails.
 */
@RestController
@RequestMapping("/api/v1")
public class CustomerAccountController {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final RiskAssessmentRepository riskAssessmentRepository;
    private final AuditService auditService;

    public CustomerAccountController(CustomerRepository customerRepository,
                                     AccountRepository accountRepository,
                                     RiskAssessmentRepository riskAssessmentRepository,
                                     AuditService auditService) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.riskAssessmentRepository = riskAssessmentRepository;
        this.auditService = auditService;
    }

    @GetMapping("/customers")
    public ResponseEntity<ApiResponse<List<Customer>>> getAllCustomers() {
        return ResponseEntity.ok(ApiResponse.ok("Retrieved customer KYC profiles", customerRepository.findAll()));
    }

    @PostMapping("/customers")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCIAL_ANALYST')")
    public ResponseEntity<ApiResponse<Customer>> createCustomer(@Valid @RequestBody Customer customer) {
        if (customer.getCustomerCode() == null || customer.getCustomerCode().isBlank()) {
            customer.setCustomerCode("CUST-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        }
        Customer saved = customerRepository.save(customer);
        auditService.recordAction(null, "CUSTOMER_CREATED", "Customer", saved.getCustomerCode(), saved.getFullName());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Customer created", saved));
    }

    @GetMapping("/accounts")
    public ResponseEntity<ApiResponse<List<Account>>> getAllAccounts() {
        return ResponseEntity.ok(ApiResponse.ok("Retrieved financial accounts", accountRepository.findAll()));
    }

    @PostMapping("/accounts")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCIAL_ANALYST')")
    public ResponseEntity<ApiResponse<Account>> createAccount(@RequestBody Map<String, Object> body) {
        Long customerId = Long.valueOf(String.valueOf(body.get("customerId")));
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", customerId));

        String accountNumber = String.valueOf(body.getOrDefault("accountNumber",
                "ACC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()));
        String accountType = String.valueOf(body.getOrDefault("accountType", "CHECKING"));
        String country = String.valueOf(body.getOrDefault("country", customer.getCountry()));
        String currency = String.valueOf(body.getOrDefault("currency", "USD"));
        BigDecimal balance = new BigDecimal(String.valueOf(body.getOrDefault("balance", "0.00")));
        String status = String.valueOf(body.getOrDefault("status", "ACTIVE"));

        Account saved = accountRepository.save(
                new Account(accountNumber, customer, accountType, country, currency, balance, status));
        auditService.recordAction(null, "ACCOUNT_CREATED", "Account", saved.getAccountNumber(),
                "Customer=" + customer.getCustomerCode());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Account created", saved));
    }

    @PatchMapping("/accounts/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<ApiResponse<Account>> updateAccountStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "id", id));
        String newStatus = body.get("status");
        account.setStatus(newStatus);
        if ("FROZEN".equalsIgnoreCase(newStatus)) {
            account.getCustomer().setRiskTier(RiskLevel.HIGH);
            customerRepository.save(account.getCustomer());
        }
        Account saved = accountRepository.save(account);
        auditService.recordAction(null, "ACCOUNT_STATUS_UPDATED", "Account", saved.getAccountNumber(),
                "status=" + newStatus);
        return ResponseEntity.ok(ApiResponse.ok("Account status updated", saved));
    }

    @GetMapping("/risk-assessments")
    public ResponseEntity<ApiResponse<List<RiskAssessment>>> getAllRiskAssessments() {
        return ResponseEntity.ok(ApiResponse.ok("Retrieved risk assessments",
                riskAssessmentRepository.findAllByOrderByAssessedAtDesc()));
    }
}
