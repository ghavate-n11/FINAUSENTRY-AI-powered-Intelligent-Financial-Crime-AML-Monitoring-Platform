package com.finausentry.service;

import com.finausentry.dto.RuleUpdateRequest;
import com.finausentry.model.MonitoringRule;
import java.util.List;

public interface MonitoringRuleService {
    List<MonitoringRule> getAllRules();
    List<MonitoringRule> getEnabledRules();
    MonitoringRule updateRule(Long id, RuleUpdateRequest request);
}
