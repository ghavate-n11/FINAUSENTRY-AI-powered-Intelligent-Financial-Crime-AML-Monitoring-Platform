package com.finausentry.dto;

import com.finausentry.model.CaseStatus;
import com.finausentry.model.RiskLevel;

public class CaseUpdateRequest {

    private CaseStatus status;
    private RiskLevel priority;
    private String assignedAnalyst;
    private String reviewedByOfficer;
    private String findings;
    private Boolean sarRecommendation;

    public CaseStatus getStatus() {
        return status;
    }

    public void setStatus(CaseStatus status) {
        this.status = status;
    }

    public RiskLevel getPriority() {
        return priority;
    }

    public void setPriority(RiskLevel priority) {
        this.priority = priority;
    }

    public String getAssignedAnalyst() {
        return assignedAnalyst;
    }

    public void setAssignedAnalyst(String assignedAnalyst) {
        this.assignedAnalyst = assignedAnalyst;
    }

    public String getReviewedByOfficer() {
        return reviewedByOfficer;
    }

    public void setReviewedByOfficer(String reviewedByOfficer) {
        this.reviewedByOfficer = reviewedByOfficer;
    }

    public String getFindings() {
        return findings;
    }

    public void setFindings(String findings) {
        this.findings = findings;
    }

    public Boolean getSarRecommendation() {
        return sarRecommendation;
    }

    public void setSarRecommendation(Boolean sarRecommendation) {
        this.sarRecommendation = sarRecommendation;
    }
}
