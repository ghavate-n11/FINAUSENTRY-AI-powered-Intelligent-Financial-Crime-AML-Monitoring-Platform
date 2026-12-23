package com.finausentry.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/**
 * ============================================================================
 * FINAUSENTRY - CUSTOMER PROFILE ENTITY (KYC / AML)
 * ============================================================================
 * Stores Know-Your-Customer (KYC) profile attributes used during AML
 * screening, such as residency jurisdiction, KYC status, and PEP flag
 * (Politically Exposed Person).
 * ============================================================================
 */
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true, length = 40)
    private String customerCode;

    @NotBlank
    @Column(nullable = false, length = 120)
    private String fullName;

    @Email
    @Column(length = 120)
    private String email;

    @NotBlank
    @Column(nullable = false, length = 10)
    private String country = "US";

    /** VERIFIED, PENDING, or ENHANCED_DUE_DILIGENCE */
    @NotBlank
    @Column(nullable = false, length = 40)
    private String kycStatus = "VERIFIED";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiskLevel riskTier = RiskLevel.LOW;

    /** True if the customer is classified as a Politically Exposed Person (PEP). */
    @Column(nullable = false)
    private boolean pepFlag = false;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Customer() {
    }

    public Customer(String customerCode, String fullName, String email, String country,
                    String kycStatus, RiskLevel riskTier, boolean pepFlag) {
        this.customerCode = customerCode;
        this.fullName = fullName;
        this.email = email;
        this.country = country;
        this.kycStatus = kycStatus;
        this.riskTier = riskTier;
        this.pepFlag = pepFlag;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getKycStatus() {
        return kycStatus;
    }

    public void setKycStatus(String kycStatus) {
        this.kycStatus = kycStatus;
    }

    public RiskLevel getRiskTier() {
        return riskTier;
    }

    public void setRiskTier(RiskLevel riskTier) {
        this.riskTier = riskTier;
    }

    public boolean isPepFlag() {
        return pepFlag;
    }

    public void setPepFlag(boolean pepFlag) {
        this.pepFlag = pepFlag;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
