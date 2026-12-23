package com.finausentry.repository;

import com.finausentry.model.RiskAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RiskAssessmentRepository extends JpaRepository<RiskAssessment, Long> {
    Optional<RiskAssessment> findByTransactionId(Long transactionId);
    List<RiskAssessment> findAllByOrderByAssessedAtDesc();
}
