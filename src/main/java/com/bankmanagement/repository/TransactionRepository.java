package com.bankmanagement.repository;

import com.bankmanagement.entity.Transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long>
{
    // Get all transactions for an account (latest first)
    List<Transaction> findByAccountNumberOrderByTransactionTimeDesc(String accountNumber);

    // Get all transactions for a user
    List<Transaction> findByUserIdOrderByTransactionTimeDesc(Long userId);

    // Get transactions between dates 
    List<Transaction> findByAccountNumberAndTransactionTimeBetweenOrderByTransactionTimeDesc(
    	    String accountNumber,
    	    LocalDateTime startDate,
    	    LocalDateTime endDate
    	);

    // Get last N transactions
    List<Transaction> findTop10ByAccountNumberOrderByTransactionTimeDesc(String accountNumber);
}