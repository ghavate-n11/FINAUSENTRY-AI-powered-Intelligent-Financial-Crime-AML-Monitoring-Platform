package com.finausentry.repository;

import com.finausentry.model.CaseStatus;
import com.finausentry.model.InvestigationCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InvestigationCaseRepository extends JpaRepository<InvestigationCase, Long> {
    Optional<InvestigationCase> findByCaseNumber(String caseNumber);
    List<InvestigationCase> findAllByOrderByCreatedAtDesc();
    List<InvestigationCase> findByStatusOrderByCreatedAtDesc(CaseStatus status);
    long countByStatus(CaseStatus status);
    long countBySarRecommendationTrue();
}
