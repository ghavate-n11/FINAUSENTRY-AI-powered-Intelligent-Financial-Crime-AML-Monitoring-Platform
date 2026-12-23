package com.finausentry.service.impl;

import com.finausentry.dto.AiChatRequest;
import com.finausentry.dto.AiChatResponse;
import com.finausentry.model.AlertStatus;
import com.finausentry.model.Transaction;
import com.finausentry.repository.AlertRepository;
import com.finausentry.repository.TransactionRepository;
import com.finausentry.service.AiAssistantService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ============================================================================
 * FINAUSENTRY - AI FINANCIAL INTELLIGENCE ASSISTANT (FR-10)
 * ============================================================================
 * Hybrid AML Assistant:
 * 1. Grounds every response in live database metrics and transaction records.
 * 2. When `finausentry.ai.gemini-api-key` is configured, calls Google Gemini's
 *    REST API with the grounded AML context for natural-language synthesis.
 * 3. Falls back cleanly to built-in deterministic AML explanations when
 *    offline or when no API key is configured.
 * ============================================================================
 */
@Service
@Transactional(readOnly = true)
public class AiAssistantServiceImpl implements AiAssistantService {

    private static final Logger log = LoggerFactory.getLogger(AiAssistantServiceImpl.class);
    private static final Pattern TXN_REF_PATTERN = Pattern.compile("(TXN-[A-Z0-9-]+)", Pattern.CASE_INSENSITIVE);

    private final TransactionRepository transactionRepository;
    private final AlertRepository alertRepository;
    private final RestClient restClient = RestClient.create();

    @Value("${finausentry.ai.gemini-api-key:}")
    private String geminiApiKey;

    @Value("${finausentry.ai.gemini-model:gemini-2.0-flash}")
    private String geminiModel;

    public AiAssistantServiceImpl(TransactionRepository transactionRepository,
                                  AlertRepository alertRepository) {
        this.transactionRepository = transactionRepository;
        this.alertRepository = alertRepository;
    }

    @Override
    public AiChatResponse askAssistant(AiChatRequest request) {
        String query = request.getMessage().trim();
        String lower = query.toLowerCase(Locale.ROOT);
        String targetRef = resolveTransactionReference(request.getTransactionReference(), query);

        // If a live Gemini API key is configured, attempt LLM-assisted response grounded in DB facts
        if (geminiApiKey != null && !geminiApiKey.isBlank()) {
            AiChatResponse llmResponse = tryCallGemini(query, targetRef);
            if (llmResponse != null) {
                return llmResponse;
            }
        }

        // Deterministic DB-grounded fallback engine
        if (targetRef != null) {
            return explainTransaction(targetRef);
        }

        if (lower.contains("summary") || lower.contains("status") || lower.contains("suspicious")
                || lower.contains("flagged") || lower.contains("alert")) {
            return buildLiveSummaryResponse();
        }

        if (lower.contains("structuring") || lower.contains("smurfing")) {
            return new AiChatResponse(
                    "Structuring (or smurfing) occurs when a subject splits a large cash or transfer amount into multiple smaller transactions just below the $10,000 statutory reporting threshold (e.g., $9,500–$9,900) to avoid triggering a Currency Transaction Report (CTR). FINAUSENTRY detects this via the STRUCTURING rule.",
                    "AML_TYPOLOGY_STRUCTURING",
                    List.of("Amounts clustered between $8,500 and $9,999.99", "Multiple transfers across short intervals", "Recommended action: Check 30-day cumulative volume on source account")
            );
        }

        if (lower.contains("sar") || lower.contains("report")) {
            return new AiChatResponse(
                    "A Suspicious Activity Report (SAR) is a formal compliance filing submitted when an analyst and Compliance Officer identify potential money laundering, structuring, or fraud. In FINAUSENTRY, escalate an Alert into an Investigation Case, document findings, and set sarRecommendation=true for Compliance Officer sign-off.",
                    "COMPLIANCE_WORKFLOW",
                    List.of("1. Triage Alert -> UNDER_REVIEW", "2. Open Investigation Case", "3. Document evidence & set SAR Recommendation")
            );
        }

        if (lower.contains("layering") || lower.contains("wire") || lower.contains("offshore") || lower.contains("country")) {
            return new AiChatResponse(
                    "Layering involves moving funds rapidly through complex cross-border wire transfers or offshore jurisdictions to obscure the illicit origin of money. FINAUSENTRY assigns elevated risk scores when transactions use WIRE_TRANSFER channels or involve high-risk jurisdictions (e.g., KY, PA, VG).",
                    "AML_TYPOLOGY_LAYERING",
                    List.of("Cross-border wire transfers", "High-risk / offshore destination jurisdictions", "Rapid account-to-account velocity")
            );
        }

        return new AiChatResponse(
                "I am the FINAUSENTRY AML Assistant. You can ask me to: (1) explain a specific transaction reference like 'Explain TXN-20261105-0002', (2) give a live platform risk summary, or (3) explain AML typologies such as structuring, layering, wire transfer risk, or SAR workflows.",
                "GENERAL_GUIDANCE",
                List.of("Try: 'Give me a live summary'", "Try: 'Explain TXN-20261105-0002'", "Try: 'What is structuring?'")
        );
    }

    @SuppressWarnings("unchecked")
    private AiChatResponse tryCallGemini(String userQuery, String txnRef) {
        try {
            String context = buildGroundingContext(txnRef);
            String prompt = "You are FINAUSENTRY's Anti-Money Laundering (AML) Compliance Assistant. "
                    + "Answer concisely based strictly on the provided live database context and AML best practices. "
                    + "Never make autonomous legal accusations.\n\n"
                    + "Context:\n" + context + "\n\nAnalyst Question: " + userQuery;

            Map<String, Object> body = Map.of(
                    "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt))))
            );

            String url = "https://generativelanguage.googleapis.com/v1beta/models/"
                    + geminiModel + ":generateContent?key=" + geminiApiKey.trim();

            Map<String, Object> response = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            if (response != null && response.get("candidates") instanceof List<?> candidates && !candidates.isEmpty()) {
                Map<?, ?> first = (Map<?, ?>) candidates.get(0);
                Map<?, ?> content = (Map<?, ?>) first.get("content");
                List<?> parts = (List<?>) content.get("parts");
                String text = String.valueOf(((Map<?, ?>) parts.get(0)).get("text"));
                return new AiChatResponse(text, "LLM_ASSISTED_AML_INSIGHT",
                        List.of("Powered by Gemini (" + geminiModel + ")", "Grounded in live FINAUSENTRY database metrics"));
            }
        } catch (Exception ex) {
            log.warn("Gemini API call unavailable, using built-in AML assistant fallback: {}", ex.getMessage());
        }
        return null;
    }

    private String buildGroundingContext(String txnRef) {
        long total = transactionRepository.count();
        long suspicious = transactionRepository.countSuspiciousTransactions();
        long openAlerts = alertRepository.countByStatus(AlertStatus.OPEN);
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Platform metrics: totalTransactions=%d, suspicious=%d, openAlerts=%d.%n",
                total, suspicious, openAlerts));
        if (txnRef != null) {
            transactionRepository.findByTransactionReference(txnRef).ifPresent(t -> sb.append(String.format(
                    "Referenced Transaction %s: %s %s via %s from %s (%s) to %s (%s), score=%d/100 (%s), status=%s, reason=%s.%n",
                    t.getTransactionReference(), t.getAmount(), t.getCurrency(), t.getTransactionType(),
                    t.getSourceAccount(), t.getSourceCountry(), t.getDestinationAccount(), t.getDestinationCountry(),
                    t.getRiskScore(), t.getRiskLevel(), t.getStatus(), t.getFlagReason())));
        }
        return sb.toString();
    }

    private String resolveTransactionReference(String explicitRef, String query) {
        if (explicitRef != null && !explicitRef.isBlank()) {
            return explicitRef.trim().toUpperCase(Locale.ROOT);
        }
        Matcher matcher = TXN_REF_PATTERN.matcher(query);
        if (matcher.find()) {
            return matcher.group(1).toUpperCase(Locale.ROOT);
        }
        return null;
    }

    private AiChatResponse explainTransaction(String reference) {
        Optional<Transaction> opt = transactionRepository.findByTransactionReference(reference);
        if (opt.isEmpty()) {
            return new AiChatResponse(
                    "I could not find any transaction with reference '" + reference + "'. Please verify the reference ID from the Transactions table.",
                    "TRANSACTION_LOOKUP",
                    List.of("Check exact reference format (e.g., TXN-20261105-0002)")
            );
        }

        Transaction txn = opt.get();
        String explanation = String.format(
                "Transaction %s (%s %s via %s from %s [%s] to %s [%s]) has a Risk Score of %d/100 (%s). Suspicious: %s. Indicators: %s.",
                txn.getTransactionReference(),
                txn.getAmount(),
                txn.getCurrency(),
                txn.getTransactionType(),
                txn.getSourceAccount(),
                txn.getSourceCountry(),
                txn.getDestinationAccount(),
                txn.getDestinationCountry(),
                txn.getRiskScore(),
                txn.getRiskLevel(),
                txn.isSuspicious() ? "YES" : "NO",
                txn.getFlagReason()
        );

        List<String> indicators = List.of(
                "Risk Score: " + txn.getRiskScore() + "/100 (" + txn.getRiskLevel() + ")",
                "Status: " + txn.getStatus(),
                "Recommended next step: " + (txn.isSuspicious()
                        ? "Verify source of funds and escalate alert to an Investigation Case."
                        : "No immediate AML escalation required; continue routine monitoring.")
        );

        return new AiChatResponse(explanation, "TRANSACTION_RISK_EXPLANATION", indicators);
    }

    private AiChatResponse buildLiveSummaryResponse() {
        long total = transactionRepository.count();
        long suspicious = transactionRepository.countSuspiciousTransactions();
        long openAlerts = alertRepository.countByStatus(AlertStatus.OPEN);
        BigDecimal volume = transactionRepository.calculateTotalVolume();
        BigDecimal safeVolume = volume != null ? volume : BigDecimal.ZERO;

        String reply = String.format(
                "Live FINAUSENTRY Summary: Currently monitoring %d total transactions totaling $%s. %d transactions are flagged as suspicious, with %d OPEN alerts awaiting analyst review.",
                total, safeVolume, suspicious, openAlerts
        );

        return new AiChatResponse(
                reply,
                "LIVE_MONITORING_SUMMARY",
                List.of(
                        "Total Transactions: " + total,
                        "Flagged Suspicious: " + suspicious,
                        "Open Alerts: " + openAlerts
                )
        );
    }
}
