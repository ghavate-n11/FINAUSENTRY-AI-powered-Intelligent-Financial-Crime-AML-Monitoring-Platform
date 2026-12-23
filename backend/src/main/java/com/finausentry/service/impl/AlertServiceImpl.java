package com.finausentry.service.impl;

import com.finausentry.dto.AlertUpdateRequest;
import com.finausentry.exception.ResourceNotFoundException;
import com.finausentry.model.Alert;
import com.finausentry.model.AlertStatus;
import com.finausentry.model.Transaction;
import com.finausentry.model.TransactionStatus;
import com.finausentry.repository.AlertRepository;
import com.finausentry.repository.TransactionRepository;
import com.finausentry.service.AlertService;
import com.finausentry.service.AuditService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Generates and manages Suspicious Activity Alerts for flagged transactions (FR-05, FR-07).
 */
@Service
@Transactional
public class AlertServiceImpl implements AlertService {

    private final AlertRepository alertRepository;
    private final TransactionRepository transactionRepository;
    private final AuditService auditService;

    public AlertServiceImpl(AlertRepository alertRepository,
                            TransactionRepository transactionRepository,
                            AuditService auditService) {
        this.alertRepository = alertRepository;
        this.transactionRepository = transactionRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Alert> getAllAlerts(AlertStatus status) {
        if (status != null) {
            return alertRepository.findByStatusOrderByCreatedAtDesc(status);
        }
        return alertRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Alert getAlertById(Long id) {
        return alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert", "id", id));
    }

    @Override
    public Alert createAlertForTransaction(Transaction transaction, String triggeredRules) {
        String alertCode = "ALT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Alert alert = new Alert(
                alertCode,
                transaction,
                triggeredRules,
                transaction.getRiskScore(),
                transaction.getRiskLevel(),
                AlertStatus.OPEN
        );
        Alert saved = alertRepository.save(alert);
        auditService.recordAction("AML_ENGINE", "ALERT_CREATED", "Alert", saved.getAlertCode(),
                "Flagged txn " + transaction.getTransactionReference() + " (score=" + transaction.getRiskScore() + ")");
        return saved;
    }

    @Override
    public Alert updateAlertStatus(Long id, AlertUpdateRequest request) {
        Alert alert = getAlertById(id);
        alert.setStatus(request.getStatus());

        if (request.getAssignedTo() != null) {
            alert.setAssignedTo(request.getAssignedTo());
        }
        if (request.getResolutionNotes() != null) {
            alert.setResolutionNotes(request.getResolutionNotes());
        }

        // Sync underlying transaction review status based on analyst triage decision
        Transaction txn = alert.getTransaction();
        if (txn != null) {
            if (request.getStatus() == AlertStatus.DISMISSED) {
                txn.setStatus(TransactionStatus.CLEARED);
                txn.setSuspicious(false);
            } else if (request.getStatus() == AlertStatus.ESCALATED || request.getStatus() == AlertStatus.UNDER_REVIEW) {
                txn.setStatus(TransactionStatus.UNDER_INVESTIGATION);
            }
            transactionRepository.save(txn);
        }

        Alert saved = alertRepository.save(alert);
        auditService.recordAction(null, "ALERT_TRIAGED", "Alert", saved.getAlertCode(),
                "New status=" + saved.getStatus());
        return saved;
    }
}
