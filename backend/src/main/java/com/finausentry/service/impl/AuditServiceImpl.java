package com.finausentry.service.impl;

import com.finausentry.model.AuditLog;
import com.finausentry.repository.AuditLogRepository;
import com.finausentry.service.AuditService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Records traceable compliance events for every sensitive AML action.
 */
@Service
@Transactional
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public void recordAction(String actorUsername, String action, String entityType, String entityId, String details) {
        String resolvedActor = actorUsername;
        if (resolvedActor == null || resolvedActor.isBlank()) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            resolvedActor = (auth != null && auth.isAuthenticated()) ? auth.getName() : "SYSTEM";
        }
        AuditLog logEntry = new AuditLog(resolvedActor, action, entityType, entityId, details);
        auditLogRepository.save(logEntry);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getRecentLogs() {
        return auditLogRepository.findTop50ByOrderByCreatedAtDesc();
    }
}
