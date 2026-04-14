package com.bankmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BankManagementSystemByUsingRestApi1Application
{
    public static void main(String[] args) 
    {
        SpringApplication.run(BankManagementSystemByUsingRestApi1Application.class, args);
        
        System.out.println("=====================================");
        System.out.println("  Bank Management System Started!");
        System.out.println("=====================================");
        System.out.println("  Users:");
        System.out.println("  - user / user123 (USER role)");
        System.out.println("  - admin / admin123 (ADMIN role)");
        System.out.println("=====================================");
    }
}