package com.bankmanagement.controller;

import java.math.BigDecimal;


import java.util.HashMap;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bankmanagement.entity.BankUserDetails;
import com.bankmanagement.service.BankUserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/bank")
@RequiredArgsConstructor
public class BankController 
{

    private final BankUserService bankUserService;

    // ==================== 1. CREATE ACCOUNT ====================
    // POST: http://localhost:8080/api/bank/createaccount
    @PostMapping("/createaccount")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<BankUserDetails> createAccount(@Valid @RequestBody BankUserDetails user) 
    {
        BankUserDetails savedUser = bankUserService.createAccount(user);
        
        return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
    }

    // ==================== 2. GET ALL ACCOUNTS ====================
    // GET: http://localhost:8080/api/bank/list
    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<BankUserDetails>> getAllAccounts() 
    {
        List<BankUserDetails> users = bankUserService.getAllAccounts();
        
        return ResponseEntity.ok(users);
    }

    // ==================== 3. GET ACCOUNT BY ID ====================
    // GET: http://localhost:8080/api/bank/account/id/1
    @GetMapping("/account/id/{id}")
    public ResponseEntity<BankUserDetails> getAccountById(@PathVariable Long id) 
    {
        BankUserDetails user = bankUserService.getAccountById(id);
        
        return ResponseEntity.ok(user);
    }

    // ==================== 4. GET ACCOUNT BY ACCOUNT NUMBER ====================
    // GET: http://localhost:8080/api/bank/accountnumber/ACC123456789
    @GetMapping("/accountnumber/{accountNumber}")
    public ResponseEntity<BankUserDetails> getByAccountNumber(@PathVariable String accountNumber) 
    {
        BankUserDetails user = bankUserService.getAccountByAccountNumber(accountNumber);
        
        return ResponseEntity.ok(user);
    }

    // ==================== 5. DEPOSIT MONEY ====================
    // PUT: http://localhost:8080/api/bank/deposit/id/1?amount=1000
    @PutMapping("/deposit/id/{id}")
    public ResponseEntity<Map<String, Object>> deposit(@PathVariable Long id, 
                                                        @RequestParam BigDecimal amount) 
    {
        BankUserDetails user = bankUserService.deposit(id, amount);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Deposit successful!");
        response.put("depositedAmount", amount);
        response.put("newBalance", user.getBalance());
        response.put("accountNumber", user.getAccountNumber());
        
        return ResponseEntity.ok(response);
    }

    // ==================== 6. WITHDRAW MONEY ====================
    // PUT: http://localhost:8080/api/bank/withdraw/id/1?amount=500
    @PutMapping("/withdraw/id/{id}")
    public ResponseEntity<Map<String, Object>> withdraw(@PathVariable Long id, 
                                                         @RequestParam BigDecimal amount) 
    {
        BankUserDetails user = bankUserService.withdraw(id, amount);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Withdrawal successful!");
        response.put("withdrawnAmount", amount);
        response.put("remainingBalance", user.getBalance());
        response.put("accountNumber", user.getAccountNumber());
        response.put("userName", user.getName());
        
        return ResponseEntity.ok(response);
    }

    // ==================== 7. CHECK BALANCE ====================
    // GET: http://localhost:8080/api/bank/balance/id/1
    @GetMapping("/balance/id/{id}")
    public ResponseEntity<Map<String, Object>> checkBalance(@PathVariable Long id) 
    {
        BankUserDetails user = bankUserService.getAccountById(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("accountNumber", user.getAccountNumber());
        response.put("name", user.getName());
        response.put("balance", user.getBalance());
        
        return ResponseEntity.ok(response);
    }

    // ==================== 8. UPDATE ACCOUNT ====================
    // PUT: http://localhost:8080/api/bank/update/id/1
    @PutMapping("/update/id/{id}")
    public ResponseEntity<BankUserDetails> updateAccount(@PathVariable Long id, 
                                                   @RequestBody BankUserDetails user)
    {
        BankUserDetails updatedUser = bankUserService.updateAccount(id, user);
        
        return  ResponseEntity.ok(updatedUser);
    }

    // ==================== 9. DEACTIVATE ACCOUNT ====================
    // PUT: http://localhost:8080/api/bank/deactivate/id/1
    @PutMapping("/deactivate/id/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deactivateAccount(@PathVariable Long id) 
    {
        String message = bankUserService.deactivateAccount(id);
        
        Map<String, String> response = Map.of("message", message);
        
        return ResponseEntity.ok(response);
    }

    // ==================== 10. ACTIVATE ACCOUNT ====================
    // PUT: http://localhost:8080/api/bank/activate/id/1
    @PutMapping("/activate/id/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> activateAccount(@PathVariable Long id)
    {
        String message = bankUserService.activateAccount(id);
        
        Map<String, String> response = Map.of("message", message);
        
        return  ResponseEntity.ok(response);
    }

    // ==================== 11. DELETE ACCOUNT ====================
    // DELETE: http://localhost:8080/api/bank/delete/id/1
    @DeleteMapping("/delete/id/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deleteAccount(@PathVariable Long id) 
    {
        String message = bankUserService.deleteAccount(id);
        
        Map<String, String> response = Map.of("message", message);
        
        return  ResponseEntity.ok(response);
    }
}