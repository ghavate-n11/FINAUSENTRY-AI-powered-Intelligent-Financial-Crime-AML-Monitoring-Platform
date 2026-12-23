package com.finausentry.dto;

import com.finausentry.model.Transaction;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Aggregated AML & Risk Analytics snapshot returned to the Dashboard UI (FR-09, FR-11).
 */
public class DashboardSummaryDto {

    private long totalTransactions;
    private BigDecimal totalVolume;
    private long suspiciousTransactions;
    private long openAlerts;
    private long openCases;
    private long sarRecommendations;
    private long activeRules;
    private Map<String, Long> riskDistribution;
    private Map<String, Long> statusDistribution;
    private List<Transaction> recentTransactions;

    public long getTotalTransactions() {
        return totalTransactions;
    }

    public void setTotalTransactions(long totalTransactions) {
        this.totalTransactions = totalTransactions;
    }

    public BigDecimal getTotalVolume() {
        return totalVolume;
    }

    public void setTotalVolume(BigDecimal totalVolume) {
        this.totalVolume = totalVolume;
    }

    public long getSuspiciousTransactions() {
        return suspiciousTransactions;
    }

    public void setSuspiciousTransactions(long suspiciousTransactions) {
        this.suspiciousTransactions = suspiciousTransactions;
    }

    public long getOpenAlerts() {
        return openAlerts;
    }

    public void setOpenAlerts(long openAlerts) {
        this.openAlerts = openAlerts;
    }

    public long getOpenCases() {
        return openCases;
    }

    public void setOpenCases(long openCases) {
        this.openCases = openCases;
    }

    public long getSarRecommendations() {
        return sarRecommendations;
    }

    public void setSarRecommendations(long sarRecommendations) {
        this.sarRecommendations = sarRecommendations;
    }

    public long getActiveRules() {
        return activeRules;
    }

    public void setActiveRules(long activeRules) {
        this.activeRules = activeRules;
    }

    public Map<String, Long> getRiskDistribution() {
        return riskDistribution;
    }

    public void setRiskDistribution(Map<String, Long> riskDistribution) {
        this.riskDistribution = riskDistribution;
    }

    public Map<String, Long> getStatusDistribution() {
        return statusDistribution;
    }

    public void setStatusDistribution(Map<String, Long> statusDistribution) {
        this.statusDistribution = statusDistribution;
    }

    public List<Transaction> getRecentTransactions() {
        return recentTransactions;
    }

    public void setRecentTransactions(List<Transaction> recentTransactions) {
        this.recentTransactions = recentTransactions;
    }
}
