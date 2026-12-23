package com.finausentry.service;

import com.finausentry.dto.AlertUpdateRequest;
import com.finausentry.model.Alert;
import com.finausentry.model.AlertStatus;
import com.finausentry.model.Transaction;
import java.util.List;

public interface AlertService {
    List<Alert> getAllAlerts(AlertStatus status);
    Alert getAlertById(Long id);
    Alert createAlertForTransaction(Transaction transaction, String triggeredRules);
    Alert updateAlertStatus(Long id, AlertUpdateRequest request);
}
