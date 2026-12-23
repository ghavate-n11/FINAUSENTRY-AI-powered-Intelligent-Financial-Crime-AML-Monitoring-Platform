package com.finausentry.service.impl;

import com.finausentry.dto.CaseCreateRequest;
import com.finausentry.dto.CaseUpdateRequest;
import com.finausentry.exception.ResourceNotFoundException;
import com.finausentry.model.*;
import com.finausentry.repository.AlertRepository;
import com.finausentry.repository.InvestigationCaseRepository;
import com.finausentry.repository.TransactionRepository;
import com.finausentry.service.AuditService;
import com.finausentry.service.CaseService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Manages formal AML Investigation Cases and SAR escalation workflows (FR-08).
 */
@Service
@Transactional
public class CaseServiceImpl implements CaseService {

    private final InvestigationCaseRepository caseRepository;
    private final AlertRepository alertRepository;
    private final TransactionRepository transactionRepository;
    private final AuditService auditService;

    public CaseServiceImpl(InvestigationCaseRepository caseRepository,
                           AlertRepository alertRepository,
                           TransactionRepository transactionRepository,
                           AuditService auditService) {
        this.caseRepository = caseRepository;
        this.alertRepository = alertRepository;
        this.transactionRepository = transactionRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvestigationCase> getAllCases(CaseStatus status) {
        if (status != null) {
            return caseRepository.findByStatusOrderByCreatedAtDesc(status);
        }
        return caseRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public InvestigationCase getCaseById(Long id) {
        return caseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("InvestigationCase", "id", id));
    }

    @Override
    public InvestigationCase createCase(CaseCreateRequest request) {
        InvestigationCase investigationCase = new InvestigationCase();
        investigationCase.setCaseNumber("CASE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        investigationCase.setTitle(request.getTitle());
        investigationCase.setAssignedAnalyst(request.getAssignedAnalyst());
        investigationCase.setPriority(request.getPriority() != null ? request.getPriority() : RiskLevel.MEDIUM);
        investigationCase.setStatus(CaseStatus.OPEN);
        investigationCase.setFindings(request.getFindings());

        if (request.getAlertId() != null) {
            Alert alert = alertRepository.findById(request.getAlertId())
                    .orElseThrow(() -> new ResourceNotFoundException("Alert", "id", request.getAlertId()));
            investigationCase.setAlert(alert);
            investigationCase.setTransaction(alert.getTransaction());
            alert.setStatus(AlertStatus.ESCALATED);
            alertRepository.save(alert);
        } else if (request.getTransactionId() != null) {
            Transaction txn = transactionRepository.findById(request.getTransactionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Transaction", "id", request.getTransactionId()));
            investigationCase.setTransaction(txn);
        }

        InvestigationCase saved = caseRepository.save(investigationCase);
        auditService.recordAction(null, "CASE_CREATED", "InvestigationCase", saved.getCaseNumber(),
                "Title: " + saved.getTitle());
        return saved;
    }

    @Override
    public InvestigationCase updateCase(Long id, CaseUpdateRequest request) {
        InvestigationCase existing = getCaseById(id);

        if (request.getStatus() != null) {
            existing.setStatus(request.getStatus());
        }
        if (request.getPriority() != null) {
            existing.setPriority(request.getPriority());
        }
        if (request.getAssignedAnalyst() != null) {
            existing.setAssignedAnalyst(request.getAssignedAnalyst());
        }
        if (request.getReviewedByOfficer() != null) {
            existing.setReviewedByOfficer(request.getReviewedByOfficer());
        }
        if (request.getFindings() != null) {
            existing.setFindings(request.getFindings());
        }
        if (request.getSarRecommendation() != null) {
            existing.setSarRecommendation(request.getSarRecommendation());
        }

        InvestigationCase saved = caseRepository.save(existing);
        auditService.recordAction(null, "CASE_UPDATED", "InvestigationCase", saved.getCaseNumber(),
                "status=" + saved.getStatus() + ", sarRecommendation=" + saved.isSarRecommendation());
        return saved;
    }
}
