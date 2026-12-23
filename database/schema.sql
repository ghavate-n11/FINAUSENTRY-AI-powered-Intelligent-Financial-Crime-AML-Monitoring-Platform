-- ============================================================================
-- FINAUSENTRY - Intelligent Financial Crime & AML Monitoring Platform
-- MySQL 8.0+ Reference Schema (Aligned with all JPA Entities)
-- ============================================================================
-- Note:
--   During local development with H2, Hibernate auto-generates these tables
--   via `spring.jpa.hibernate.ddl-auto=update`.
--   Use this script when deploying to a dedicated MySQL database.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS finausentry_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE finausentry_db;

-- 1. Application Users & Role-Based Access Control (FR-01, FR-02)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL, -- ROLE_ADMIN, ROLE_FINANCIAL_ANALYST, ROLE_COMPLIANCE_OFFICER
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 2. Customer KYC Profiles
CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_code VARCHAR(40) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120),
    country VARCHAR(10) NOT NULL DEFAULT 'US',
    kyc_status VARCHAR(40) NOT NULL DEFAULT 'VERIFIED',
    risk_tier VARCHAR(20) NOT NULL DEFAULT 'LOW',
    pep_flag BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3. Financial Accounts
CREATE TABLE IF NOT EXISTS accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(64) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    account_type VARCHAR(30) NOT NULL DEFAULT 'CHECKING',
    country VARCHAR(10) NOT NULL DEFAULT 'US',
    currency VARCHAR(10) NOT NULL DEFAULT 'USD',
    balance DECIMAL(18, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_account_customer FOREIGN KEY (customer_id) REFERENCES customers (id)
);

-- 4. Configurable AML Monitoring Rules (FR-05)
CREATE TABLE IF NOT EXISTS monitoring_rules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rule_code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(500),
    rule_type VARCHAR(40) NOT NULL, -- THRESHOLD, STRUCTURING, VELOCITY, HIGH_RISK_JURISDICTION, HIGH_RISK_CHANNEL
    threshold_amount DECIMAL(18, 2),
    risk_points INT NOT NULL DEFAULT 25,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 5. Financial Transactions (FR-03, FR-04, FR-06)
CREATE TABLE IF NOT EXISTS transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_reference VARCHAR(64) NOT NULL UNIQUE,
    source_account VARCHAR(64) NOT NULL,
    destination_account VARCHAR(64) NOT NULL,
    source_country VARCHAR(10) DEFAULT 'US',
    destination_country VARCHAR(10) DEFAULT 'US',
    amount DECIMAL(18, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'USD',
    transaction_type VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    risk_level VARCHAR(20) NOT NULL DEFAULT 'LOW',
    risk_score INT NOT NULL DEFAULT 0,
    is_suspicious BOOLEAN NOT NULL DEFAULT FALSE,
    flag_reason VARCHAR(500),
    timestamp DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_txn_ref (transaction_reference),
    INDEX idx_txn_status (status),
    INDEX idx_txn_suspicious (is_suspicious),
    INDEX idx_txn_source_acc (source_account)
);

-- 6. Transaction Risk Assessments (FR-06)
CREATE TABLE IF NOT EXISTS risk_assessments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    assessment_code VARCHAR(64) NOT NULL UNIQUE,
    transaction_id BIGINT NOT NULL,
    overall_score INT NOT NULL,
    risk_level VARCHAR(20) NOT NULL,
    triggered_rule_count INT NOT NULL,
    rule_breakdown VARCHAR(1000),
    recommended_action VARCHAR(300),
    assessed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_risk_txn FOREIGN KEY (transaction_id) REFERENCES transactions (id)
);

-- 7. Suspicious Activity Alerts (FR-05, FR-07)
CREATE TABLE IF NOT EXISTS alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    alert_code VARCHAR(64) NOT NULL UNIQUE,
    transaction_id BIGINT NOT NULL,
    triggered_rules VARCHAR(500) NOT NULL,
    risk_score INT NOT NULL,
    severity VARCHAR(20) NOT NULL, -- LOW, MEDIUM, HIGH, CRITICAL
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN', -- OPEN, UNDER_REVIEW, ESCALATED, DISMISSED, CLOSED
    assigned_to VARCHAR(50),
    resolution_notes VARCHAR(1000),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_alert_txn FOREIGN KEY (transaction_id) REFERENCES transactions (id)
);

-- 8. AML Investigation Cases (FR-08)
CREATE TABLE IF NOT EXISTS investigation_cases (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    case_number VARCHAR(64) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    alert_id BIGINT,
    transaction_id BIGINT,
    assigned_analyst VARCHAR(50),
    reviewed_by_officer VARCHAR(50),
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN', -- OPEN, IN_PROGRESS, ESCALATED, SAR_FILED, CLOSED
    findings TEXT,
    sar_recommendation BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_case_alert FOREIGN KEY (alert_id) REFERENCES alerts (id),
    CONSTRAINT fk_case_txn FOREIGN KEY (transaction_id) REFERENCES transactions (id)
);

-- 9. Audit Logs for Compliance Traceability (NFR Auditability)
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor_username VARCHAR(50) NOT NULL,
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id VARCHAR(64),
    details VARCHAR(1000),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_actor (actor_username),
    INDEX idx_audit_action (action)
);
