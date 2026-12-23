package com.finausentry.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * ============================================================================
 * FINAUSENTRY - RISK ASSESSMENT ENTITY (FR-06)
 * ============================================================================
 * Persists a detailed risk evaluation snapshot for every screened transaction,
 * recording score, risk tier, triggered rule count, rule breakdown, and
 * recommended compliance action.
 * ============================================================================
 */
@Entity
@Table(name = "risk_assessments")
public class RiskAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true, length = 64)
    private String assessmentCode;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "transaction_id", nullable = false)
    private Transaction transaction;

    @Column(nullable = false)
    private Integer overallScore;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiskLevel riskLevel;

    @Column(nullable = false)
    private Integer triggeredRuleCount;

    @Column(length = 1000)
    private String ruleBreakdown;

    @Column(length = 300)
    private String recommendedAction;

    @Column(nullable = false, updatable = false)
    private LocalDateTime assessedAt;

    public RiskAssessment() {
    }

    public RiskAssessment(String assessmentCode, Transaction transaction, Integer overallScore,
                          RiskLevel riskLevel, Integer triggeredRuleCount,
                          String ruleBreakdown, String recommendedAction) {
        this.assessmentCode = assessmentCode;
        this.transaction = transaction;
        this.overallScore = overallScore;
        this.riskLevel = riskLevel;
        this.triggeredRuleCount = triggeredRuleCount;
        this.ruleBreakdown = ruleBreakdown;
        this.recommendedAction = recommendedAction;
    }

    @PrePersist
    protected void onCreate() {
        this.assessedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getAssessmentCode() {
        return assessmentCode;
    }

    public void setAssessmentCode(String assessmentCode) {
        this.assessmentCode = assessmentCode;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    public void setTransaction(Transaction transaction) {
        this.transaction = transaction;
    }

    public Integer getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(Integer overallScore) {
        this.overallScore = overallScore;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }

    public Integer getTriggeredRuleCount() {
        return triggeredRuleCount;
    }

    public void setTriggeredRuleCount(Integer triggeredRuleCount) {
        this.triggeredRuleCount = triggeredRuleCount;
    }

    public String getRuleBreakdown() {
        return ruleBreakdown;
    }

    public void setRuleBreakdown(String ruleBreakdown) {
        this.ruleBreakdown = ruleBreakdown;
    }

    public String getRecommendedAction() {
        return recommendedAction;
    }

    public void setRecommendedAction(String recommendedAction) {
        this.recommendedAction = recommendedAction;
    }

    public LocalDateTime getAssessedAt() {
        return assessedAt;
    }
}
