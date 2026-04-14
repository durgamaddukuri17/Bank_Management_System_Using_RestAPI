package com.bankmanagement.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bankmanagement.entity.BankUserDetails;

@Repository
public interface BankUserRepository extends JpaRepository<BankUserDetails, Long> 
{
    // Find by email
    Optional<BankUserDetails> findByEmail(String email);

    // Find by account number
    Optional<BankUserDetails> findByAccountNumber(String accountNumber);

    // Check if email exists
    boolean existsByEmail(String email);

    // Check if mobile exists
    boolean existsByMobile(String mobile);

    // Check if aadhar exists
    boolean existsByAadhar(String aadhar);
    
    // Check if account number exists
    boolean existsByAccountNumber(String accountNumber);
}