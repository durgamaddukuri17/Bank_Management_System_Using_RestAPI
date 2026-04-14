package com.bankmanagement.service;

import com.bankmanagement.entity.Transaction;


import com.bankmanagement.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService 
{
    private final TransactionRepository transactionRepository;

    // Get all transactions for an account
    public List<Transaction> getTransactionsByAccountNumber(String accountNumber) 
    {
        return transactionRepository.findByAccountNumberOrderByTransactionTimeDesc(accountNumber);
    }

    // Get last 10 transactions
    public List<Transaction> getRecentTransactions(String accountNumber)
    {
        return transactionRepository.findTop10ByAccountNumberOrderByTransactionTimeDesc(accountNumber);
    }

    // Get transactions between two dates
    public List<Transaction> getStatementByDateRange(String accountNumber, LocalDateTime start, LocalDateTime end) 
    {
        return transactionRepository.findByAccountNumberAndTransactionTimeBetweenOrderByTransactionTimeDesc(accountNumber, start, end);
    }

    // Get all transactions for a user
    public List<Transaction> getTransactionsByUserId(Long userId) 
    {
        return transactionRepository.findByUserIdOrderByTransactionTimeDesc(userId);
    }
}