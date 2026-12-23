package com.finausentry.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ============================================================================
 * FINAUSENTRY - MONITORING RULE ENTITY (FR-05)
 * ============================================================================
 * Represents a configurable Anti-Money Laundering (AML) rule evaluated
 * automatically on every incoming financial transaction.
 *
 * Administrators can enable, disable, or tune threshold amounts and risk
 * weights without changing application code.
 * ============================================================================
 */
@Entity
@Table(name = "monitoring_rules")
public class MonitoringRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true, length = 40)
    private String ruleCode;

    @NotBlank
    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 500)
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private RuleType ruleType;

    /** Monetary threshold used by THRESHOLD and STRUCTURING rules (nullable for non-monetary rules). */
    @Column(precision = 18, scale = 2)
    private BigDecimal thresholdAmount;

    /** Points added to the transaction's cumulative risk score (0-100) when triggered. */
    @Column(nullable = false)
    private Integer riskPoints = 25;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public MonitoringRule() {
    }

    public MonitoringRule(String ruleCode, String name, String description,
                          RuleType ruleType, BigDecimal thresholdAmount,
                          Integer riskPoints, boolean enabled) {
        this.ruleCode = ruleCode;
        this.name = name;
        this.description = description;
        this.ruleType = ruleType;
        this.thresholdAmount = thresholdAmount;
        this.riskPoints = riskPoints;
        this.enabled = enabled;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRuleCode() {
        return ruleCode;
    }

    public void setRuleCode(String ruleCode) {
        this.ruleCode = ruleCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public RuleType getRuleType() {
        return ruleType;
    }

    public void setRuleType(RuleType ruleType) {
        this.ruleType = ruleType;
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

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
