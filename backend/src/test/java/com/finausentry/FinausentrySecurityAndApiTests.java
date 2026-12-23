package com.finausentry;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finausentry.dto.TransactionDto;
import com.finausentry.model.Transaction;
import com.finausentry.model.TransactionType;
import com.finausentry.repository.RiskAssessmentRepository;
import com.finausentry.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end MockMvc integration tests covering JWT authentication, RBAC
 * permissions, CSV reporting, and KYC/RiskAssessment persistence.
 */
@SpringBootTest
@AutoConfigureMockMvc
class FinausentrySecurityAndApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private RiskAssessmentRepository riskAssessmentRepository;

    private String loginAndGetToken(String username, String password) throws Exception {
        String body = String.format("{\"username\":\"%s\",\"password\":\"%s\"}", username, password);
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.path("data").path("token").asText();
    }

    @Test
    void unauthenticatedRequestsToProtectedEndpointsShouldReturn401() throws Exception {
        mockMvc.perform(get("/api/v1/alerts"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/reports/summary"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void analystShouldBeDeniedAdminUserManagementWith403() throws Exception {
        String analystToken = loginAndGetToken("analyst1", "Analyst@123");

        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", "Bearer " + analystToken))
                .andExpect(status().isForbidden());

        // Analyst CAN access alerts and customers
        mockMvc.perform(get("/api/v1/alerts")
                        .header("Authorization", "Bearer " + analystToken))
                .andExpect(status().isOk());
    }

    @Test
    void adminShouldAccessGovernanceAndExportComplianceCsvReports() throws Exception {
        String adminToken = loginAndGetToken("admin", "Admin@123");

        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get("/api/v1/audit")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/reports/export/transactions.csv")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Reference,SourceAccount,SourceCountry")));

        mockMvc.perform(get("/api/v1/reports/export/cases.csv")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CaseNumber,Title,Priority,Status")));
    }

    @Test
    void screeningTransactionWithPepAccountShouldPersistRiskAssessment() {
        long riskCountBefore = riskAssessmentRepository.count();

        TransactionDto dto = new TransactionDto();
        dto.setSourceAccount("ACC-US-992140");
        dto.setDestinationAccount("ACC-KY-882310"); // Seeded PEP + UNDER_REVIEW offshore account
        dto.setSourceCountry("US");
        dto.setDestinationCountry("KY");
        dto.setAmount(new BigDecimal("5000.00"));
        dto.setCurrency("USD");
        dto.setTransactionType(TransactionType.TRANSFER);

        Transaction saved = transactionService.recordTransaction(dto);

        assertTrue(saved.getFlagReason().contains("KYC-PEP"));
        assertTrue(saved.isSuspicious());
        assertEquals(riskCountBefore + 1, riskAssessmentRepository.count());
        assertTrue(riskAssessmentRepository.findByTransactionId(saved.getId()).isPresent());
    }
}
