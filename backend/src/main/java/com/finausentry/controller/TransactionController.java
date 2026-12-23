package com.finausentry.controller;

import com.finausentry.dto.ApiResponse;
import com.finausentry.dto.TransactionDto;
import com.finausentry.model.Transaction;
import com.finausentry.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Transaction>>> getAllTransactions() {
        List<Transaction> transactions = transactionService.getAllTransactions();
        return ResponseEntity.ok(ApiResponse.ok("Retrieved " + transactions.size() + " transactions", transactions));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Transaction>> getTransactionById(@PathVariable Long id) {
        return transactionService.getTransactionById(id)
                .map(txn -> ResponseEntity.ok(ApiResponse.ok("Transaction found", txn)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Transaction not found with ID: " + id)));
    }

    @GetMapping("/suspicious")
    public ResponseEntity<ApiResponse<List<Transaction>>> getSuspiciousTransactions() {
        List<Transaction> suspicious = transactionService.getSuspiciousTransactions();
        return ResponseEntity.ok(ApiResponse.ok("Retrieved " + suspicious.size() + " suspicious transactions", suspicious));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Transaction>> createTransaction(@Valid @RequestBody TransactionDto dto) {
        Transaction recorded = transactionService.recordTransaction(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Transaction successfully recorded and screened", recorded));
    }
}

