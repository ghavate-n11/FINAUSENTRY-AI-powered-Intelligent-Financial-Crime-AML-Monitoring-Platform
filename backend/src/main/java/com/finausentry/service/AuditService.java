package com.finausentry.service;

import com.finausentry.model.AuditLog;
import java.util.List;

public interface AuditService {
    void recordAction(String actorUsername, String action, String entityType, String entityId, String details);
    List<AuditLog> getRecentLogs();
}
