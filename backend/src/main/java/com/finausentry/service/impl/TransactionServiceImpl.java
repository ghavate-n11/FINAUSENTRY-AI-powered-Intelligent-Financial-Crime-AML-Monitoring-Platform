package com.finausentry.service.impl;

import com.finausentry.dto.TransactionDto;
import com.finausentry.model.*;
import com.finausentry.repository.AccountRepository;
import com.finausentry.repository.MonitoringRuleRepository;
import com.finausentry.repository.RiskAssessmentRepository;
import com.finausentry.repository.TransactionRepository;
import com.finausentry.service.AlertService;
import com.finausentry.service.AuditService;
import com.finausentry.service.TransactionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * ============================================================================
 * FINAUSENTRY - TRANSACTION MONITORING & AML RISK ENGINE (FR-03, FR-04, FR-05, FR-06)
 * ============================================================================
 * Every incoming transaction passes through a transparent, configurable risk
 * scoring pipeline:
 * 1. Load active {@link MonitoringRule} definitions from the database.
 * 2. Evaluate each rule (Threshold, Structuring, High-Risk Channel, Jurisdiction,
 *    and Velocity) plus Customer KYC/PEP profile checks.
 * 3. Persist the {@link Transaction} and a detailed {@link RiskAssessment}.
 * 4. Automatically raise an {@link Alert} if the transaction is flagged.
 * ============================================================================
 */
@Service
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private static final BigDecimal DEFAULT_AML_THRESHOLD = new BigDecimal("10000.00");
    private static final BigDecimal STRUCTURING_FLOOR = new BigDecimal("8500.00");
    private static final Set<String> HIGH_RISK_COUNTRIES = Set.of("KY", "PA", "VG", "IR", "KP", "SY", "MM");

    private final TransactionRepository transactionRepository;
    private final MonitoringRuleRepository ruleRepository;
    private final AccountRepository accountRepository;
    private final RiskAssessmentRepository riskAssessmentRepository;
    private final AlertService alertService;
    private final AuditService auditService;

    public TransactionServiceImpl(TransactionRepository transactionRepository,
                                  MonitoringRuleRepository ruleRepository,
                                  AccountRepository accountRepository,
                                  RiskAssessmentRepository riskAssessmentRepository,
                                  AlertService alertService,
                                  AuditService auditService) {
        this.transactionRepository = transactionRepository;
        this.ruleRepository = ruleRepository;
        this.accountRepository = accountRepository;
        this.riskAssessmentRepository = riskAssessmentRepository;
        this.alertService = alertService;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAllByOrderByTimestampDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Transaction> getTransactionById(Long id) {
        return transactionRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Transaction> getTransactionByReference(String reference) {
        return transactionRepository.findByTransactionReference(reference);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaction> getSuspiciousTransactions() {
        return transactionRepository.findByIsSuspiciousTrue();
    }

    @Override
    public Transaction recordTransaction(TransactionDto dto) {
        Transaction transaction = new Transaction();
        String ref = dto.getTransactionReference();
        if (ref == null || ref.trim().isEmpty()) {
            ref = "TXN-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        }
        transaction.setTransactionReference(ref);
        transaction.setSourceAccount(dto.getSourceAccount());
        transaction.setDestinationAccount(dto.getDestinationAccount());
        transaction.setSourceCountry(dto.getSourceCountry() != null ? dto.getSourceCountry().toUpperCase() : "US");
        transaction.setDestinationCountry(dto.getDestinationCountry() != null ? dto.getDestinationCountry().toUpperCase() : "US");
        transaction.setAmount(dto.getAmount());
        transaction.setCurrency(dto.getCurrency() != null ? dto.getCurrency().toUpperCase() : "USD");
        transaction.setTransactionType(dto.getTransactionType());
        transaction.setTimestamp(dto.getTimestamp() != null ? dto.getTimestamp() : LocalDateTime.now());

        // Screen transaction against active AML rules & customer KYC profile
        List<String> triggeredRuleLabels = evaluateRisk(transaction);
        Transaction saved = transactionRepository.save(transaction);

        // Persist a formal RiskAssessment record for auditability (FR-06)
        saveRiskAssessment(saved, triggeredRuleLabels);

        // Automatically generate an Alert for analyst triage if suspicious
        if (saved.isSuspicious()) {
            String summary = triggeredRuleLabels.isEmpty()
                    ? saved.getFlagReason()
                    : String.join("; ", triggeredRuleLabels);
            alertService.createAlertForTransaction(saved, summary);
        }

        auditService.recordAction(null, "TRANSACTION_SCREENED", "Transaction", saved.getTransactionReference(),
                "amount=" + saved.getAmount() + " " + saved.getCurrency()
                        + ", riskScore=" + saved.getRiskScore()
                        + ", suspicious=" + saved.isSuspicious());
        return saved;
    }

    private List<String> evaluateRisk(Transaction txn) {
        int score = 5; // Baseline transaction score
        List<String> reasons = new ArrayList<>();
        List<MonitoringRule> activeRules = ruleRepository.findByEnabledTrue();

        if (activeRules.isEmpty()) {
            score = evaluateFallbackRules(txn, score, reasons);
        } else {
            for (MonitoringRule rule : activeRules) {
                if (matchesRule(txn, rule)) {
                    score += rule.getRiskPoints();
                    reasons.add(rule.getRuleCode() + ": " + rule.getName());
                }
            }
        }

        // KYC / PEP Customer Profile Check
        score += evaluateAccountProfileRisk(txn.getSourceAccount(), "Source", reasons);
        score += evaluateAccountProfileRisk(txn.getDestinationAccount(), "Destination", reasons);

        // Cap score at 100
        score = Math.min(score, 100);

        RiskLevel level;
        boolean suspicious = false;
        if (score >= 80) {
            level = RiskLevel.CRITICAL;
            suspicious = true;
            txn.setStatus(TransactionStatus.FLAGGED);
        } else if (score >= 60) {
            level = RiskLevel.HIGH;
            suspicious = true;
            txn.setStatus(TransactionStatus.FLAGGED);
        } else if (score >= 35) {
            level = RiskLevel.MEDIUM;
            txn.setStatus(TransactionStatus.PENDING);
        } else {
            level = RiskLevel.LOW;
            txn.setStatus(TransactionStatus.COMPLETED);
        }

        txn.setRiskScore(score);
        txn.setRiskLevel(level);
        txn.setSuspicious(suspicious);
        txn.setFlagReason(reasons.isEmpty() ? "Normal transaction pattern" : String.join("; ", reasons));
        return reasons;
    }

    private int evaluateAccountProfileRisk(String accountNumber, String side, List<String> reasons) {
        return accountRepository.findByAccountNumber(accountNumber)
                .map(account -> {
                    int bonus = 0;
                    Customer customer = account.getCustomer();
                    if (customer != null && customer.isPepFlag()) {
                        bonus += 20;
                        reasons.add("KYC-PEP: " + side + " account belongs to a Politically Exposed Person");
                    }
                    if ("FROZEN".equalsIgnoreCase(account.getStatus()) || "UNDER_REVIEW".equalsIgnoreCase(account.getStatus())) {
                        bonus += 25;
                        reasons.add("ACC-STATUS: " + side + " account is " + account.getStatus());
                    }
                    return bonus;
                })
                .orElse(0);
    }

    private void saveRiskAssessment(Transaction saved, List<String> triggeredRuleLabels) {
        String code = "RISK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String recommendedAction = switch (saved.getRiskLevel()) {
            case CRITICAL -> "Immediate freeze review & escalate to Compliance Officer for SAR consideration";
            case HIGH -> "Assign to Financial Analyst for Enhanced Due Diligence (EDD)";
            case MEDIUM -> "Monitor account velocity & review supporting payment details";
            case LOW -> "Cleared automatically under standard risk tolerance";
        };

        RiskAssessment assessment = new RiskAssessment(
                code,
                saved,
                saved.getRiskScore(),
                saved.getRiskLevel(),
                triggeredRuleLabels.size(),
                triggeredRuleLabels.isEmpty() ? "No AML rules triggered" : String.join(" | ", triggeredRuleLabels),
                recommendedAction
        );
        riskAssessmentRepository.save(assessment);
    }

    private boolean matchesRule(Transaction txn, MonitoringRule rule) {
        BigDecimal threshold = rule.getThresholdAmount() != null ? rule.getThresholdAmount() : DEFAULT_AML_THRESHOLD;
        return switch (rule.getRuleType()) {
            case THRESHOLD -> txn.getAmount().compareTo(threshold) >= 0;
            case STRUCTURING -> txn.getAmount().compareTo(STRUCTURING_FLOOR) >= 0
                    && txn.getAmount().compareTo(threshold) < 0;
            case HIGH_RISK_CHANNEL -> txn.getTransactionType() == TransactionType.WIRE_TRANSFER
                    || txn.getTransactionType() == TransactionType.CURRENCY_EXCHANGE;
            case HIGH_RISK_JURISDICTION -> HIGH_RISK_COUNTRIES.contains(txn.getDestinationCountry())
                    || HIGH_RISK_COUNTRIES.contains(txn.getSourceCountry());
            case VELOCITY -> {
                LocalDateTime windowStart = txn.getTimestamp().minusHours(1);
                long recentCount = transactionRepository.countBySourceAccountAndTimestampAfter(
                        txn.getSourceAccount(), windowStart);
                yield recentCount >= 3;
            }
        };
    }

    private int evaluateFallbackRules(Transaction txn, int score, List<String> reasons) {
        if (txn.getAmount().compareTo(DEFAULT_AML_THRESHOLD) >= 0) {
            score += 45;
            reasons.add("Exceeds AML reporting threshold ($10,000)");
        }
        if (txn.getTransactionType() == TransactionType.WIRE_TRANSFER) {
            score += 25;
            reasons.add("High-risk wire transfer channel");
        }
        return score;
    }
}
