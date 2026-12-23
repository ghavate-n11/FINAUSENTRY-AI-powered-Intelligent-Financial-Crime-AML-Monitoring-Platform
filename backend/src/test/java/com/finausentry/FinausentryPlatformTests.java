package com.finausentry;

import com.finausentry.dto.AiChatRequest;
import com.finausentry.dto.AiChatResponse;
import com.finausentry.dto.DashboardSummaryDto;
import com.finausentry.dto.TransactionDto;
import com.finausentry.model.*;
import com.finausentry.repository.AlertRepository;
import com.finausentry.security.JwtService;
import com.finausentry.service.AiAssistantService;
import com.finausentry.service.DashboardService;
import com.finausentry.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class FinausentryPlatformTests {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private AlertRepository alertRepository;

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private AiAssistantService aiAssistantService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserDetailsService userDetailsService;

    @Test
    void jwtTokenGenerationAndValidationShouldSucceed() {
        UserDetails analyst = userDetailsService.loadUserByUsername("analyst1");
        String token = jwtService.generateToken(analyst);
        assertNotNull(token);
        assertEquals("analyst1", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, analyst));
    }

    @Test
    void highRiskWireTransferShouldBeFlaggedAndCreateAlert() {
        long alertsBefore = alertRepository.count();

        TransactionDto dto = new TransactionDto();
        dto.setSourceAccount("ACC-TEST-1001");
        dto.setDestinationAccount("ACC-OFFSHORE-9009");
        dto.setSourceCountry("US");
        dto.setDestinationCountry("KY");
        dto.setAmount(new BigDecimal("25000.00"));
        dto.setCurrency("USD");
        dto.setTransactionType(TransactionType.WIRE_TRANSFER);

        Transaction saved = transactionService.recordTransaction(dto);

        assertTrue(saved.isSuspicious());
        assertTrue(saved.getRiskScore() >= 60);
        assertEquals(TransactionStatus.FLAGGED, saved.getStatus());
        assertEquals(alertsBefore + 1, alertRepository.count());
    }

    @Test
    void lowValueDomesticPaymentShouldCompleteCleanly() {
        TransactionDto dto = new TransactionDto();
        dto.setSourceAccount("ACC-TEST-2001");
        dto.setDestinationAccount("ACC-TEST-2002");
        dto.setSourceCountry("US");
        dto.setDestinationCountry("US");
        dto.setAmount(new BigDecimal("150.00"));
        dto.setCurrency("USD");
        dto.setTransactionType(TransactionType.PAYMENT);

        Transaction saved = transactionService.recordTransaction(dto);

        assertFalse(saved.isSuspicious());
        assertEquals(RiskLevel.LOW, saved.getRiskLevel());
        assertEquals(TransactionStatus.COMPLETED, saved.getStatus());
    }

    @Test
    void dashboardSummaryShouldIncludeSeededMetrics() {
        DashboardSummaryDto summary = dashboardService.getDashboardSummary();
        assertTrue(summary.getTotalTransactions() >= 4);
        assertTrue(summary.getActiveRules() >= 5);
        assertNotNull(summary.getRiskDistribution());
    }

    @Test
    void aiAssistantShouldExplainSeededTransaction() {
        AiChatRequest request = new AiChatRequest();
        request.setMessage("Please explain TXN-20261105-0002");

        AiChatResponse response = aiAssistantService.askAssistant(request);

        assertEquals("TRANSACTION_RISK_EXPLANATION", response.getCategory());
        assertTrue(response.getReply().contains("TXN-20261105-0002"));
        assertNotNull(response.getDisclaimer());
        List<String> indicators = response.getKeyIndicators();
        assertFalse(indicators.isEmpty());
    }
}
