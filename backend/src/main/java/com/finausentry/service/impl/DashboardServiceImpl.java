package com.finausentry.service.impl;

import com.finausentry.dto.DashboardSummaryDto;
import com.finausentry.model.*;
import com.finausentry.repository.AlertRepository;
import com.finausentry.repository.InvestigationCaseRepository;
import com.finausentry.repository.MonitoringRuleRepository;
import com.finausentry.repository.TransactionRepository;
import com.finausentry.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Aggregates real-time transaction, alert, and investigation metrics (FR-09, FR-11).
 */
@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final TransactionRepository transactionRepository;
    private final AlertRepository alertRepository;
    private final InvestigationCaseRepository caseRepository;
    private final MonitoringRuleRepository ruleRepository;

    public DashboardServiceImpl(TransactionRepository transactionRepository,
                                AlertRepository alertRepository,
                                InvestigationCaseRepository caseRepository,
                                MonitoringRuleRepository ruleRepository) {
        this.transactionRepository = transactionRepository;
        this.alertRepository = alertRepository;
        this.caseRepository = caseRepository;
        this.ruleRepository = ruleRepository;
    }

    @Override
    public DashboardSummaryDto getDashboardSummary() {
        DashboardSummaryDto summary = new DashboardSummaryDto();
        summary.setTotalTransactions(transactionRepository.count());

        BigDecimal volume = transactionRepository.calculateTotalVolume();
        summary.setTotalVolume(volume != null ? volume : BigDecimal.ZERO);

        summary.setSuspiciousTransactions(transactionRepository.countSuspiciousTransactions());
        summary.setOpenAlerts(alertRepository.countByStatus(AlertStatus.OPEN));
        summary.setOpenCases(caseRepository.countByStatus(CaseStatus.OPEN)
                + caseRepository.countByStatus(CaseStatus.IN_PROGRESS));
        summary.setSarRecommendations(caseRepository.countBySarRecommendationTrue());
        summary.setActiveRules(ruleRepository.findByEnabledTrue().size());

        Map<String, Long> riskMap = new LinkedHashMap<>();
        for (RiskLevel level : RiskLevel.values()) {
            riskMap.put(level.name(), transactionRepository.countByRiskLevel(level));
        }
        summary.setRiskDistribution(riskMap);

        Map<String, Long> statusMap = new LinkedHashMap<>();
        for (TransactionStatus status : TransactionStatus.values()) {
            statusMap.put(status.name(), transactionRepository.countByStatus(status));
        }
        summary.setStatusDistribution(statusMap);

        summary.setRecentTransactions(transactionRepository.findTop10ByOrderByTimestampDesc());
        return summary;
    }
}
