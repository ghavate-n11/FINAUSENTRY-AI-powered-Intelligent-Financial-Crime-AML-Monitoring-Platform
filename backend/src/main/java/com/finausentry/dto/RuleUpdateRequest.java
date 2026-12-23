package com.finausentry.dto;

import java.math.BigDecimal;

public class RuleUpdateRequest {
    private Boolean enabled;
    private BigDecimal thresholdAmount;
    private Integer riskPoints;
    private String description;

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public BigDecimal getThresholdAmount() {
        return thresholdAmount;
    }

    public void setThresholdAmount(BigDecimal thresholdAmount) {
        this.thresholdAmount = thresholdAmount;
    }

    public Integer getRiskPoints() {
        return riskPoints;
    }

    public void setRiskPoints(Integer riskPoints) {
        this.riskPoints = riskPoints;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
