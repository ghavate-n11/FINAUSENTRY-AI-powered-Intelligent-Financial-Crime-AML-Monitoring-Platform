package com.finausentry.config;

import com.finausentry.model.*;
import com.finausentry.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ============================================================================
 * FINAUSENTRY - DEMO & DEVELOPMENT DATA INITIALIZER
 * ============================================================================
 * Seeds the local database with realistic AML starter records on first boot:
 * - Three platform roles: Administrator, Financial Analyst, Compliance Officer
 * - Sample Customer KYC profiles & linked financial Accounts
 * - Five configurable AML monitoring rules
 * - Sample transactions, RiskAssessments, Alerts, one Case, and Audit Logs
 * ============================================================================
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final MonitoringRuleRepository ruleRepository;
    private final TransactionRepository transactionRepository;
    private final RiskAssessmentRepository riskAssessmentRepository;
    private final AlertRepository alertRepository;
    private final InvestigationCaseRepository caseRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           CustomerRepository customerRepository,
                           AccountRepository accountRepository,
                           MonitoringRuleRepository ruleRepository,
                           TransactionRepository transactionRepository,
                           RiskAssessmentRepository riskAssessmentRepository,
                           AlertRepository alertRepository,
                           InvestigationCaseRepository caseRepository,
                           AuditLogRepository auditLogRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.ruleRepository = ruleRepository;
        this.transactionRepository = transactionRepository;
        this.riskAssessmentRepository = riskAssessmentRepository;
        this.alertRepository = alertRepository;
        this.caseRepository = caseRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedCustomersAndAccounts();
        seedMonitoringRules();
        seedTransactionsAlertsAndCases();
    }

    private void seedUsers() {
        if (userRepository.count() == 0) {
            log.info("Seeding initial FINAUSENTRY users...");
            userRepository.save(new User("admin", "admin@finausentry.io", passwordEncoder.encode("Admin@123"), Role.ROLE_ADMIN));
            userRepository.save(new User("analyst1", "analyst@finausentry.io", passwordEncoder.encode("Analyst@123"), Role.ROLE_FINANCIAL_ANALYST));
            userRepository.save(new User("officer1", "officer@finausentry.io", passwordEncoder.encode("Officer@123"), Role.ROLE_COMPLIANCE_OFFICER));
            auditLogRepository.save(new AuditLog("SYSTEM", "USERS_SEEDED", "User", "INIT",
                    "Initialized default Admin, Analyst, and Officer accounts"));
        }
    }

    private void seedCustomersAndAccounts() {
        if (customerRepository.count() == 0) {
            log.info("Seeding sample KYC customer profiles and financial accounts...");
            Customer c1 = customerRepository.save(new Customer(
                    "CUST-1001", "Aarav Mehta", "aarav.mehta@example.com", "US", "VERIFIED", RiskLevel.LOW, false));
            Customer c2 = customerRepository.save(new Customer(
                    "CUST-1002", "Vesper Holdings Ltd.", "ops@vesperholdings.ky", "KY", "ENHANCED_DUE_DILIGENCE", RiskLevel.HIGH, true));
            Customer c3 = customerRepository.save(new Customer(
                    "CUST-1003", "Elena Rostova", "elena.r@example.de", "DE", "VERIFIED", RiskLevel.MEDIUM, false));

            accountRepository.save(new Account("ACC-US-992140", c1, "CHECKING", "US", "USD", new BigDecimal("42500.00"), "ACTIVE"));
            accountRepository.save(new Account("ACC-KY-882310", c2, "OFFSHORE", "KY", "USD", new BigDecimal("910000.00"), "UNDER_REVIEW"));
            accountRepository.save(new Account("ACC-DE-302194", c3, "BUSINESS", "DE", "EUR", new BigDecimal("128400.00"), "ACTIVE"));
            accountRepository.save(new Account("ACC-US-551029", c1, "BUSINESS", "US", "USD", new BigDecimal("76000.00"), "ACTIVE"));
        }
    }

    private void seedMonitoringRules() {
        if (ruleRepository.count() == 0) {
            log.info("Seeding default AML monitoring rules...");
            ruleRepository.save(new MonitoringRule(
                    "RULE-CTR-10K",
                    "High-Value CTR Threshold ($10,000+)",
                    "Flags transactions meeting or exceeding the standard $10,000 Currency Transaction Report threshold.",
                    RuleType.THRESHOLD,
                    new BigDecimal("10000.00"),
                    45,
                    true
            ));
            ruleRepository.save(new MonitoringRule(
                    "RULE-STRUCTURING",
                    "Structuring / Smurfing Pattern ($8.5k - $9.99k)",
                    "Identifies amounts clustered just below $10,000 that may indicate deliberate reporting avoidance.",
                    RuleType.STRUCTURING,
                    new BigDecimal("10000.00"),
                    35,
                    true
            ));
            ruleRepository.save(new MonitoringRule(
                    "RULE-WIRE-CHANNEL",
                    "Elevated-Risk Wire / FX Channel",
                    "Adds diligence risk score to cross-border wire transfers and currency exchanges.",
                    RuleType.HIGH_RISK_CHANNEL,
                    null,
                    25,
                    true
            ));
            ruleRepository.save(new MonitoringRule(
                    "RULE-HIGH-RISK-GEO",
                    "High-Risk / Offshore Jurisdiction",
                    "Flags transfers originating from or destined to monitored offshore or high-risk jurisdictions.",
                    RuleType.HIGH_RISK_JURISDICTION,
                    null,
                    30,
                    true
            ));
            ruleRepository.save(new MonitoringRule(
                    "RULE-VELOCITY-1H",
                    "Rapid Transfer Velocity (3+ txns / 1h)",
                    "Detects unusually rapid transaction bursts from the same source account within 1 hour.",
                    RuleType.VELOCITY,
                    null,
                    25,
                    true
            ));
        }
    }

    private void seedTransactionsAlertsAndCases() {
        if (transactionRepository.count() == 0) {
            log.info("Seeding sample financial transactions, risk assessments, alerts, and investigation cases...");

            Transaction t1 = new Transaction(
                    "TXN-20261105-0001",
                    "ACC-US-992140",
                    "ACC-UK-110482",
                    new BigDecimal("1250.00"),
                    "USD",
                    TransactionType.PAYMENT,
                    TransactionStatus.COMPLETED,
                    RiskLevel.LOW,
                    15,
                    false,
                    "Normal transaction pattern",
                    LocalDateTime.now().minusHours(6)
            );
            t1.setSourceCountry("US");
            t1.setDestinationCountry("UK");

            Transaction t2 = new Transaction(
                    "TXN-20261105-0002",
                    "ACC-CH-449102",
                    "ACC-KY-882310",
                    new BigDecimal("84500.00"),
                    "USD",
                    TransactionType.WIRE_TRANSFER,
                    TransactionStatus.FLAGGED,
                    RiskLevel.CRITICAL,
                    95,
                    true,
                    "RULE-CTR-10K: High-Value CTR Threshold ($10,000+); RULE-WIRE-CHANNEL: Elevated-Risk Wire / FX Channel; RULE-HIGH-RISK-GEO: High-Risk / Offshore Jurisdiction",
                    LocalDateTime.now().minusHours(3)
            );
            t2.setSourceCountry("CH");
            t2.setDestinationCountry("KY");

            Transaction t3 = new Transaction(
                    "TXN-20261105-0003",
                    "ACC-DE-302194",
                    "ACC-FR-771203",
                    new BigDecimal("9800.00"),
                    "EUR",
                    TransactionType.TRANSFER,
                    TransactionStatus.PENDING,
                    RiskLevel.MEDIUM,
                    40,
                    false,
                    "RULE-STRUCTURING: Structuring / Smurfing Pattern ($8.5k - $9.99k)",
                    LocalDateTime.now().minusHours(1)
            );
            t3.setSourceCountry("DE");
            t3.setDestinationCountry("FR");

            Transaction t4 = new Transaction(
                    "TXN-20261105-0004",
                    "ACC-US-551029",
                    "ACC-PA-330918",
                    new BigDecimal("18200.00"),
                    "USD",
                    TransactionType.WIRE_TRANSFER,
                    TransactionStatus.UNDER_INVESTIGATION,
                    RiskLevel.CRITICAL,
                    100,
                    true,
                    "RULE-CTR-10K; RULE-WIRE-CHANNEL; RULE-HIGH-RISK-GEO (Panama)",
                    LocalDateTime.now().minusMinutes(40)
            );
            t4.setSourceCountry("US");
            t4.setDestinationCountry("PA");

            t1 = transactionRepository.save(t1);
            t2 = transactionRepository.save(t2);
            t3 = transactionRepository.save(t3);
            t4 = transactionRepository.save(t4);

            riskAssessmentRepository.save(new RiskAssessment("RISK-2026-0001", t1, 15, RiskLevel.LOW, 0,
                    "No AML rules triggered", "Cleared automatically"));
            riskAssessmentRepository.save(new RiskAssessment("RISK-2026-0002", t2, 95, RiskLevel.CRITICAL, 3,
                    t2.getFlagReason(), "Immediate freeze review & escalate to Compliance Officer"));
            riskAssessmentRepository.save(new RiskAssessment("RISK-2026-0003", t3, 40, RiskLevel.MEDIUM, 1,
                    t3.getFlagReason(), "Monitor account velocity & review supporting payment details"));
            riskAssessmentRepository.save(new RiskAssessment("RISK-2026-0004", t4, 100, RiskLevel.CRITICAL, 3,
                    t4.getFlagReason(), "Under active investigation for potential SAR filing"));

            alertRepository.save(new Alert(
                    "ALT-2026-0001",
                    t2,
                    t2.getFlagReason(),
                    t2.getRiskScore(),
                    t2.getRiskLevel(),
                    AlertStatus.OPEN
            ));

            Alert a2 = alertRepository.save(new Alert(
                    "ALT-2026-0002",
                    t4,
                    t4.getFlagReason(),
                    t4.getRiskScore(),
                    t4.getRiskLevel(),
                    AlertStatus.ESCALATED
            ));
            a2.setAssignedTo("analyst1");
            a2 = alertRepository.save(a2);

            InvestigationCase sampleCase = new InvestigationCase();
            sampleCase.setCaseNumber("CASE-2026-0001");
            sampleCase.setTitle("High-Risk Cross-Border Wire Investigation (ACC-US-551029 -> PA)");
            sampleCase.setAlert(a2);
            sampleCase.setTransaction(t4);
            sampleCase.setAssignedAnalyst("analyst1");
            sampleCase.setPriority(RiskLevel.CRITICAL);
            sampleCase.setStatus(CaseStatus.IN_PROGRESS);
            sampleCase.setFindings("Initial review shows $18,200 wire transfer to offshore Panama account without prior trade invoice.");
            sampleCase.setSarRecommendation(false);
            caseRepository.save(sampleCase);

            auditLogRepository.save(new AuditLog("SYSTEM", "DEMO_DATA_SEEDED", "System", "INIT",
                    "Seeded 3 customers, 4 accounts, 4 transactions, 4 risk assessments, 2 alerts, and 1 investigation case"));
        }
    }
}
