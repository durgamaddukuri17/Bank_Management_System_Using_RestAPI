package com.bankmanagement.entity;

import java.math.BigDecimal;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "bank_users")
public class BankUserDetails
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 50, message = "Name must be 3-50 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter valid email")
    @Column(unique = true)
    private String email;

    @NotBlank(message = "Mobile is required")
    @Column(unique = true)
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Mobile must be 10 digits starting with 6-9")
    private String mobile;

    @NotBlank(message = "Aadhar is required")
    @Column(unique = true)
    @Pattern(regexp = "^[2-9]{1}[0-9]{11}$", message = "Aadhar must be exactly 12 digits starting with 2-9")
    private String aadhar;

    @NotBlank(message = "Gender is required")
    @Pattern(regexp = "MALE|FEMALE|OTHER", message = "Gender must be MALE, FEMALE or OTHER")
    private String gender;

    @NotBlank(message = "Address is required")
    private String address;

    @NotNull(message = "Balance is required")
    @DecimalMin(value = "500.00", message = "Minimum balance is ₹500")
    @Column(precision = 15, scale = 2, nullable = false)
    private BigDecimal balance;

    @Column(unique = true, nullable = false, length = 20)
    @Size(min = 10, max = 18, message = "Account number length must be 10-18 characters")
    @Pattern(regexp = "^ACC\\d{10,15}$", message = "Account number must start with ACC followed by 10-15 digits")
    private String accountNumber;

    private Boolean isActive = true;

    // Parameterized Constructor
    public BankUserDetails(String name, String email, String mobile, String aadhar, 
                    String gender, String address, BigDecimal balance) 
    {
        this.name = name;
        this.email = email;
        this.mobile = mobile;
        this.aadhar = aadhar;
        this.gender = gender;
        this.address = address;
        this.balance = balance;
        this.isActive = true;
    }

}

  