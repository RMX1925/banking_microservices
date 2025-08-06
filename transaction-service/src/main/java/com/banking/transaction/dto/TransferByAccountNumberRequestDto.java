package com.banking.transaction.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferByAccountNumberRequestDto {

    @NotBlank(message = "From account number is required")
    @Pattern(regexp = "\\d{10}", message = "Account number must be 10 digits")
    private String fromAccountNumber;

    @NotBlank(message = "To account number is required")
    @Pattern(regexp = "\\d{10}", message = "Account number must be 10 digits")
    private String toAccountNumber;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    private String description;
    private String currencyCode = "USD";
}
