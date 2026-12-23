package com.finausentry.dto;

import com.finausentry.model.RiskLevel;
import jakarta.validation.constraints.NotBlank;

public class CaseCreateRequest {

    @NotBlank(message = "Case title is required")
    private String title;

    private Long alertId;
    private Long transactionId;
    private String assignedAnalyst;
    private RiskLevel priority = RiskLevel.MEDIUM;
    private String findings;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Long getAlertId() {
        return alertId;
    }

    public void setAlertId(Long alertId) {
        this.alertId = alertId;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public String getAssignedAnalyst() {
        return assignedAnalyst;
    }

    public void setAssignedAnalyst(String assignedAnalyst) {
        this.assignedAnalyst = assignedAnalyst;
    }

    public RiskLevel getPriority() {
        return priority;
    }

    public void setPriority(RiskLevel priority) {
        this.priority = priority;
    }

    public String getFindings() {
        return findings;
    }

    public void setFindings(String findings) {
        this.findings = findings;
    }
}
