package com.finausentry.service.impl;

import com.finausentry.dto.RuleUpdateRequest;
import com.finausentry.exception.ResourceNotFoundException;
import com.finausentry.model.MonitoringRule;
import com.finausentry.repository.MonitoringRuleRepository;
import com.finausentry.service.AuditService;
import com.finausentry.service.MonitoringRuleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Manages configurable AML monitoring rules used by the Risk Engine.
 */
@Service
@Transactional
public class MonitoringRuleServiceImpl implements MonitoringRuleService {

    private final MonitoringRuleRepository ruleRepository;
    private final AuditService auditService;

    public MonitoringRuleServiceImpl(MonitoringRuleRepository ruleRepository, AuditService auditService) {
        this.ruleRepository = ruleRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MonitoringRule> getAllRules() {
        return ruleRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MonitoringRule> getEnabledRules() {
        return ruleRepository.findByEnabledTrue();
    }

    @Override
    public MonitoringRule updateRule(Long id, RuleUpdateRequest request) {
        MonitoringRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MonitoringRule", "id", id));

        if (request.getEnabled() != null) {
            rule.setEnabled(request.getEnabled());
        }
        if (request.getThresholdAmount() != null) {
            rule.setThresholdAmount(request.getThresholdAmount());
        }
        if (request.getRiskPoints() != null) {
            rule.setRiskPoints(request.getRiskPoints());
        }
        if (request.getDescription() != null) {
            rule.setDescription(request.getDescription());
        }

        MonitoringRule saved = ruleRepository.save(rule);
        auditService.recordAction(null, "RULE_UPDATED", "MonitoringRule", saved.getRuleCode(),
                "enabled=" + saved.isEnabled() + ", riskPoints=" + saved.getRiskPoints());
        return saved;
    }
}
