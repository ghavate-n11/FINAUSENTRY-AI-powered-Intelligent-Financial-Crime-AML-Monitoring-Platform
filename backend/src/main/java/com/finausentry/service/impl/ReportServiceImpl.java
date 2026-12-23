package com.finausentry.service.impl;

import com.finausentry.model.AlertStatus;
import com.finausentry.model.CaseStatus;
import com.finausentry.model.InvestigationCase;
import com.finausentry.model.Transaction;
import com.finausentry.repository.AlertRepository;
import com.finausentry.repository.InvestigationCaseRepository;
import com.finausentry.repository.TransactionRepository;
import com.finausentry.service.AuditService;
import com.finausentry.service.ReportService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ============================================================================
 * FINAUSENTRY - COMPLIANCE REPORTING SERVICE (FR-11)
 * ============================================================================
 * Generates executive AML compliance summaries and CSV regulatory export files
 * for transactions, alerts, and SAR investigation cases.
 * ============================================================================
 */
@Service
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private final TransactionRepository transactionRepository;
    private final AlertRepository alertRepository;
    private final InvestigationCaseRepository caseRepository;
    private final AuditService auditService;

    public ReportServiceImpl(TransactionRepository transactionRepository,
                             AlertRepository alertRepository,
                             InvestigationCaseRepository caseRepository,
                             AuditService auditService) {
        this.transactionRepository = transactionRepository;
        this.alertRepository = alertRepository;
        this.caseRepository = caseRepository;
        this.auditService = auditService;
    }

    @Override
    public Map<String, Object> generateComplianceSummary() {
        BigDecimal volume = transactionRepository.calculateTotalVolume();
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("generatedAt", LocalDateTime.now());
        report.put("totalTransactions", transactionRepository.count());
        report.put("totalVolume", volume != null ? volume : BigDecimal.ZERO);
        report.put("suspiciousTransactions", transactionRepository.countSuspiciousTransactions());
        report.put("openAlerts", alertRepository.countByStatus(AlertStatus.OPEN));
        report.put("escalatedAlerts", alertRepository.countByStatus(AlertStatus.ESCALATED));
        report.put("totalCases", caseRepository.count());
        report.put("sarRecommendedCases", caseRepository.countBySarRecommendationTrue());
        report.put("sarFiledCases", caseRepository.countByStatus(CaseStatus.SAR_FILED));
        return report;
    }

    @Override
    @Transactional
    public String exportTransactionsCsv() {
        List<Transaction> transactions = transactionRepository.findAllByOrderByTimestampDesc();
        StringBuilder csv = new StringBuilder();
        csv.append("Reference,SourceAccount,SourceCountry,DestinationAccount,DestinationCountry,Amount,Currency,Type,RiskScore,RiskLevel,Suspicious,Status,FlagReason,Timestamp\n");

        for (Transaction t : transactions) {
            csv.append(escapeCsv(t.getTransactionReference())).append(',')
                    .append(escapeCsv(t.getSourceAccount())).append(',')
                    .append(escapeCsv(t.getSourceCountry())).append(',')
                    .append(escapeCsv(t.getDestinationAccount())).append(',')
                    .append(escapeCsv(t.getDestinationCountry())).append(',')
                    .append(t.getAmount()).append(',')
                    .append(escapeCsv(t.getCurrency())).append(',')
                    .append(t.getTransactionType()).append(',')
                    .append(t.getRiskScore()).append(',')
                    .append(t.getRiskLevel()).append(',')
                    .append(t.isSuspicious()).append(',')
                    .append(t.getStatus()).append(',')
                    .append(escapeCsv(t.getFlagReason())).append(',')
                    .append(t.getTimestamp()).append('\n');
        }

        auditService.recordAction(null, "REPORT_EXPORTED", "TransactionReport", "CSV",
                "Exported " + transactions.size() + " transactions");
        return csv.toString();
    }

    @Override
    @Transactional
    public String exportCasesCsv() {
        List<InvestigationCase> cases = caseRepository.findAllByOrderByCreatedAtDesc();
        StringBuilder csv = new StringBuilder();
        csv.append("CaseNumber,Title,Priority,Status,AssignedAnalyst,ReviewedByOfficer,SarRecommended,TransactionRef,Findings,CreatedAt\n");

        for (InvestigationCase c : cases) {
            String txnRef = c.getTransaction() != null ? c.getTransaction().getTransactionReference() : "";
            csv.append(escapeCsv(c.getCaseNumber())).append(',')
                    .append(escapeCsv(c.getTitle())).append(',')
                    .append(c.getPriority()).append(',')
                    .append(c.getStatus()).append(',')
                    .append(escapeCsv(c.getAssignedAnalyst())).append(',')
                    .append(escapeCsv(c.getReviewedByOfficer())).append(',')
                    .append(c.isSarRecommendation()).append(',')
                    .append(escapeCsv(txnRef)).append(',')
                    .append(escapeCsv(c.getFindings())).append(',')
                    .append(c.getCreatedAt()).append('\n');
        }

        auditService.recordAction(null, "REPORT_EXPORTED", "CaseSarReport", "CSV",
                "Exported " + cases.size() + " investigation cases");
        return csv.toString();
    }

    private String escapeCsv(String value) {
        if (value == null) return "\"\"";
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
