package com.finausentry.service;

import com.finausentry.dto.TransactionDto;
import com.finausentry.model.Transaction;

import java.util.List;
import java.util.Optional;

public interface TransactionService {
    List<Transaction> getAllTransactions();
    Optional<Transaction> getTransactionById(Long id);
    Optional<Transaction> getTransactionByReference(String reference);
    List<Transaction> getSuspiciousTransactions();
    Transaction recordTransaction(TransactionDto dto);
}

