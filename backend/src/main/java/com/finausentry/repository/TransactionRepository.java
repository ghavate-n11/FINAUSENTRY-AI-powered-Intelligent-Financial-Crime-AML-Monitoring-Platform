package com.finausentry.repository;

import com.finausentry.model.RiskLevel;
import com.finausentry.model.Transaction;
import com.finausentry.model.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByTransactionReference(String transactionReference);
    List<Transaction> findByIsSuspiciousTrue();
    List<Transaction> findByStatus(TransactionStatus status);
    List<Transaction> findByRiskLevel(RiskLevel riskLevel);
    List<Transaction> findBySourceAccount(String sourceAccount);
    List<Transaction> findByDestinationAccount(String destinationAccount);
    List<Transaction> findAllByOrderByTimestampDesc();
    List<Transaction> findTop10ByOrderByTimestampDesc();

    /** Counts recent transactions for velocity / rapid-movement checks. */
    long countBySourceAccountAndTimestampAfter(String sourceAccount, LocalDateTime since);

    long countByRiskLevel(RiskLevel riskLevel);

    long countByStatus(TransactionStatus status);

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.isSuspicious = true")
    long countSuspiciousTransactions();

    @Query("SELECT SUM(t.amount) FROM Transaction t")
    BigDecimal calculateTotalVolume();
}

