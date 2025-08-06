package com.banking.account.dto;

import com.banking.account.entity.Account;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AccountCreationDto {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Account type is required")
    private Account.AccountType accountType;

    private BigDecimal initialDeposit = BigDecimal.ZERO;
    
    private String currencyCode = "USD";
}
