package com.bankmanagement.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bankmanagement.entity.BankUserDetails;
import com.bankmanagement.entity.Transaction;
import com.bankmanagement.entity.Transaction.TransactionType;
import com.bankmanagement.exception.UserNotFoundException;
import com.bankmanagement.repository.BankUserRepository;
import com.bankmanagement.repository.TransactionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BankUserService 
{
    private final BankUserRepository bankUserRepository;
    private final TransactionRepository transactionRepository;
    
    // Thread-safe counter for account numbers (starts from 13-digit number)
    private static final AtomicLong accountCounter = new AtomicLong(1_000_000_000_000L);

    // ==================== CREATE ACCOUNT ====================
    @Transactional
    public BankUserDetails createAccount(BankUserDetails user) 
    {       
        // Check if email already exists
        if (bankUserRepository.existsByEmail(user.getEmail()))
        {
            throw new RuntimeException("Email already exists: " + user.getEmail());
        }

        // Check if mobile already exists
        if (bankUserRepository.existsByMobile(user.getMobile())) 
        {
            throw new RuntimeException("Mobile already exists: " + user.getMobile());
        }

        // Check if aadhar already exists
        if (bankUserRepository.existsByAadhar(user.getAadhar()))
        {
            throw new RuntimeException("Aadhar already exists: " + user.getAadhar());
        }

        // Generate account number
        String accountNumber = generateAccountNumber();
        user.setAccountNumber(accountNumber);
        user.setIsActive(true);

        // Set minimum balance if not provided or too low
        if (user.getBalance() == null || user.getBalance().compareTo(BigDecimal.valueOf(500)) < 0)
        {
            user.setBalance(BigDecimal.valueOf(500.00));
        }
        
        // Save user
        BankUserDetails savedUser = bankUserRepository.save(user);

        // Create account creation transaction record
        Transaction transaction = Transaction.builder()
                .userId(savedUser.getId())
                .userName(savedUser.getName())
                .accountNumber(savedUser.getAccountNumber())
                .type(TransactionType.ACCOUNT_CREATION)
                .amount(savedUser.getBalance())
                .balanceBefore(BigDecimal.ZERO)
                .balanceAfter(savedUser.getBalance())
                .transactionTime(LocalDateTime.now())
                .remarks("Account created with initial balance")
                .build();
        
        transactionRepository.save(transaction);
        
        return savedUser;
    }

    private String generateAccountNumber() 
    {
        long seq = accountCounter.getAndIncrement();
        return "ACC" + String.format("%013d", seq);   // Example: ACC0000000001234
    }

    // ==================== GET ALL ACCOUNTS ====================
    public List<BankUserDetails> getAllAccounts()
    {
        return bankUserRepository.findAll();
    }

    // ==================== GET ACCOUNT BY ID ====================
    public BankUserDetails getAccountById(Long id) 
    {
        return bankUserRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));
    }

    // ==================== GET ACCOUNT BY ACCOUNT-NUMBER ====================
    public BankUserDetails getAccountByAccountNumber(String accountNumber) 
    {
        return bankUserRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new UserNotFoundException("Account not found: " + accountNumber));
    }

    // ==================== DEPOSIT MONEY ====================
    @Transactional
    public BankUserDetails deposit(Long id, BigDecimal amount) 
    {        
        // Validate amount
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) 
        {
            throw new RuntimeException("Deposit Amount must be greater than 0");
        }

        // Find user
        BankUserDetails user = getAccountById(id);

        // Check if account is active
        if (Boolean.FALSE.equals(user.getIsActive())) 
        {
            throw new RuntimeException("Account is inactive!");
        }

        // Store balance before transaction
        BigDecimal balanceBefore = user.getBalance();

        // Add amount to balance
        BigDecimal newBalance = user.getBalance().add(amount);
        user.setBalance(newBalance);

        // Save updated user
        BankUserDetails savedUser = bankUserRepository.save(user);

        // Create transaction history record
        Transaction transaction = Transaction.builder()
                .userId(savedUser.getId())
                .userName(savedUser.getName())
                .accountNumber(savedUser.getAccountNumber())
                .type(TransactionType.DEPOSIT)
                .amount(amount)
                .balanceBefore(balanceBefore)
                .balanceAfter(newBalance)
                .transactionTime(LocalDateTime.now())
                .remarks("Deposit of ₹" + amount)
                .build();
        
        transactionRepository.save(transaction);

        return savedUser;
    }

    // ==================== WITHDRAW MONEY ====================
    @Transactional
    public BankUserDetails withdraw(Long id, BigDecimal amount)
    {        
        // Validate amount
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) 
        {
            throw new RuntimeException("Withdrawal Amount must be greater than 0");
        }

        // Find user
        BankUserDetails user = getAccountById(id);

        // Check if account is active
        if (Boolean.FALSE.equals(user.getIsActive()))
        {
            throw new RuntimeException("Account is inactive!");
        }

        // Check sufficient balance
        if (user.getBalance().compareTo(amount) < 0)
        {
            throw new RuntimeException("Insufficient balance! Available: ₹" + user.getBalance());
        }

        // Check minimum balance after withdrawal
        BigDecimal newBalance = user.getBalance().subtract(amount);
        if (newBalance.compareTo(BigDecimal.valueOf(500)) < 0) 
        {
            throw new RuntimeException("Cannot withdraw! Minimum balance of ₹500 required");
        }

        // Store balance before transaction
        BigDecimal balanceBefore = user.getBalance();

        // Update balance
        user.setBalance(newBalance);

        // Save updated user
        BankUserDetails savedUser = bankUserRepository.save(user);

        // Create transaction history record
        Transaction transaction = Transaction.builder()
                .userId(savedUser.getId())
                .userName(savedUser.getName())
                .accountNumber(savedUser.getAccountNumber())
                .type(TransactionType.WITHDRAWAL)
                .amount(amount)
                .balanceBefore(balanceBefore)
                .balanceAfter(newBalance)
                .transactionTime(LocalDateTime.now())
                .remarks("Withdrawal of ₹" + amount)
                .build();
        
        transactionRepository.save(transaction);

        return savedUser;
    }

    // ==================== UPDATE ACCOUNT ====================
    @Transactional
    public BankUserDetails updateAccount(Long id, BankUserDetails updatedUser) 
    {       
        BankUserDetails existingUser = getAccountById(id);

        // Update fields
        existingUser.setName(updatedUser.getName());
        existingUser.setMobile(updatedUser.getMobile());
        existingUser.setAddress(updatedUser.getAddress());
        existingUser.setGender(updatedUser.getGender());

        return bankUserRepository.save(existingUser);
    }

    // ==================== DEACTIVATE ACCOUNT (Soft Delete) ====================
    @Transactional
    public String deactivateAccount(Long id) 
    {
        BankUserDetails user = getAccountById(id);
        user.setIsActive(false);
        bankUserRepository.save(user);
        return "Account deactivated successfully!";
    }

    // ==================== ACTIVATE ACCOUNT ====================
    @Transactional
    public String activateAccount(Long id)
    {
        BankUserDetails user = getAccountById(id);
        user.setIsActive(true);
        bankUserRepository.save(user);
        return "Account activated successfully!";
    }

    // ==================== DELETE ACCOUNT (Hard Delete) ====================
    @Transactional
    public String deleteAccount(Long id)
    {
        BankUserDetails user = getAccountById(id);
        bankUserRepository.delete(user);
        return "Account deleted successfully!";
    }
}