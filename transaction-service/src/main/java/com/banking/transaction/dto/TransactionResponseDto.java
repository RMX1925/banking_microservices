package com.banking.transaction.dto;

import com.banking.transaction.entity.Transaction;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionResponseDto {

    private Long id;
    private String referenceNumber;
    private Long fromAccountId;
    private Long toAccountId;
    private BigDecimal amount;
    private Transaction.TransactionType transactionType;
    private Transaction.TransactionStatus status;
    private String description;
    private String currencyCode;
    private LocalDateTime createdAt;
    private LocalDateTime processedAt;
}
