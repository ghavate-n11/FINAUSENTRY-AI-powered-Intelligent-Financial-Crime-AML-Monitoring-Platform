package com.finausentry.repository;

import com.finausentry.model.Alert;
import com.finausentry.model.AlertStatus;
import com.finausentry.model.RiskLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    Optional<Alert> findByAlertCode(String alertCode);
    List<Alert> findAllByOrderByCreatedAtDesc();
    List<Alert> findByStatusOrderByCreatedAtDesc(AlertStatus status);
    List<Alert> findBySeverityOrderByCreatedAtDesc(RiskLevel severity);
    long countByStatus(AlertStatus status);
}
