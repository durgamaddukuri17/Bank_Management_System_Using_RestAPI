package com.bankmanagement.controller;

import com.bankmanagement.entity.Transaction;


import com.bankmanagement.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController
{
    private final TransactionService transactionService;

     // 1. Get all transactions for an account
     // GET: http://localhost:8080/api/transactions/account/ACC1000000000001
    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<List<Transaction>> getAllTransactions(@PathVariable String accountNumber) 
    {
        List<Transaction> transactions = transactionService.getTransactionsByAccountNumber(accountNumber);
        return ResponseEntity.ok(transactions);
    }

     // 2. Get recent 10 transactions
    // GET: http://localhost:8080/api/transactions/recent/ACC1000000000001
    @GetMapping("/recent/{accountNumber}")
    public ResponseEntity<List<Transaction>> getRecentTransactions(@PathVariable String accountNumber)
    {
        List<Transaction> transactions = transactionService.getRecentTransactions(accountNumber);
        return ResponseEntity.ok(transactions);
    }

    // 3. Get monthly/period statement
    // GET: http://localhost:8080/api/transactions/statement/ACC1000000000001?startDate=2026-04-01T00:00:00&endDate=2026-04-30T23:59:59
    @GetMapping("/statement/{accountNumber}")
    public ResponseEntity<Map<String, Object>> getStatement(
            @PathVariable String accountNumber,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) 
    {
        List<Transaction> transactions = transactionService.getStatementByDateRange(accountNumber, startDate, endDate);
        
        Map<String, Object> response = new HashMap<>();
        response.put("accountNumber", accountNumber);
        response.put("fromDate", startDate);
        response.put("toDate", endDate);
        response.put("totalTransactions", transactions.size());
        response.put("transactions", transactions);

        return ResponseEntity.ok(response);
    }

    // 4. Get transaction summary
    // GET: http://localhost:8080/api/transactions/summary/ACC1000000000001
    @GetMapping("/summary/{accountNumber}")
    public ResponseEntity<Map<String, Object>> getSummary(@PathVariable String accountNumber)
    {
        List<Transaction> transactions = transactionService.getTransactionsByAccountNumber(accountNumber);

        BigDecimal totalDeposits = BigDecimal.ZERO;
        BigDecimal totalWithdrawals = BigDecimal.ZERO;

        for (Transaction t : transactions) 
        {
            if (t.getType() == Transaction.TransactionType.DEPOSIT || t.getType() == Transaction.TransactionType.ACCOUNT_CREATION) 
            {
                totalDeposits = totalDeposits.add(t.getAmount());
            } 
            else if (t.getType() == Transaction.TransactionType.WITHDRAWAL)
            {
                totalWithdrawals = totalWithdrawals.add(t.getAmount());
            }
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("accountNumber", accountNumber);
        summary.put("totalDeposits", totalDeposits);
        summary.put("totalWithdrawals", totalWithdrawals);
        summary.put("netBalance", totalDeposits.subtract(totalWithdrawals));
        summary.put("totalTransactions", transactions.size());

        return ResponseEntity.ok(summary);
    }
}