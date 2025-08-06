package com.banking.transaction.controller;

import com.banking.transaction.dto.*;
import com.banking.transaction.service.TransactionService;
import com.banking.transaction.util.AppLogger;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 🎓 SIMPLIFIED TRANSACTION CONTROLLER FOR FRESHERS
 * 
 * This controller handles HTTP requests for transaction operations.
 * No complex logging dependencies - just simple, clear logging!
 */
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transaction Management", description = "Transaction processing APIs")
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * 🎓 SIMPLE VERSION: Process deposit
     * Clean, simple logging for freshers to understand
     */
    @PostMapping("/deposit")
    @Operation(summary = "Process deposit", description = "Deposit money to an account")
    @ApiResponse(responseCode = "201", description = "Deposit processed successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input or processing error")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<TransactionResponseDto> deposit(@Valid @RequestBody DepositRequestDto depositRequest) {
        AppLogger.info("HTTP Request: POST /api/transactions/deposit - Account: " + depositRequest.getAccountId() +
                ", Amount: " + AppLogger.maskSensitiveData(depositRequest.getAmount().toString()));

        try {
            TransactionResponseDto transaction = transactionService.deposit(depositRequest);
            AppLogger
                    .info("HTTP Response: 201 CREATED - Deposit successful, Transaction ID: " + transaction.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Deposit failed for account " + depositRequest.getAccountId()
                    + ": " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Process withdrawal
     */
    @PostMapping("/withdraw")
    @Operation(summary = "Process withdrawal", description = "Withdraw money from an account")
    @ApiResponse(responseCode = "201", description = "Withdrawal processed successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input or insufficient funds")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<TransactionResponseDto> withdraw(@Valid @RequestBody WithdrawalRequestDto withdrawalRequest) {
        AppLogger
                .info("HTTP Request: POST /api/transactions/withdraw - Account: " + withdrawalRequest.getAccountId() +
                        ", Amount: " + AppLogger.maskSensitiveData(withdrawalRequest.getAmount().toString()));

        try {
            TransactionResponseDto transaction = transactionService.withdraw(withdrawalRequest);
            AppLogger
                    .info("HTTP Response: 201 CREATED - Withdrawal successful, Transaction ID: " + transaction.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Withdrawal failed for account "
                    + withdrawalRequest.getAccountId() + ": " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Process transfer between accounts by ID
     */
    @PostMapping("/transfer")
    @Operation(summary = "Process transfer", description = "Transfer money between accounts")
    @ApiResponse(responseCode = "201", description = "Transfer processed successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input or processing error")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<TransactionResponseDto> transfer(@Valid @RequestBody TransferRequestDto transferRequest) {
        AppLogger
                .info("HTTP Request: POST /api/transactions/transfer - From: " + transferRequest.getFromAccountId() +
                        " to: " + transferRequest.getToAccountId() +
                        ", Amount: " + AppLogger.maskSensitiveData(transferRequest.getAmount().toString()));

        try {
            TransactionResponseDto transaction = transactionService.transfer(transferRequest);
            AppLogger
                    .info("HTTP Response: 201 CREATED - Transfer successful, Transaction ID: " + transaction.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Transfer failed from " + transferRequest.getFromAccountId() +
                    " to " + transferRequest.getToAccountId() + ": " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Process transfer by account numbers (recommended)
     */
    @PostMapping("/transfer-by-account-number")
    @Operation(summary = "Process transfer using account numbers", description = "Transfer money between accounts using account numbers (recommended)")
    @ApiResponse(responseCode = "201", description = "Transfer processed successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input or processing error")
    @ApiResponse(responseCode = "404", description = "Account not found")
    public ResponseEntity<TransactionResponseDto> transferByAccountNumber(
            @Valid @RequestBody TransferByAccountNumberRequestDto transferRequest) {
        AppLogger.info("HTTP Request: POST /api/transactions/transfer-by-account-number - From: " +
                AppLogger.maskSensitiveData(transferRequest.getFromAccountNumber()) +
                " to: " + AppLogger.maskSensitiveData(transferRequest.getToAccountNumber()) +
                ", Amount: " + AppLogger.maskSensitiveData(transferRequest.getAmount().toString()));

        try {
            TransactionResponseDto transaction = transactionService.transferByAccountNumber(transferRequest);
            AppLogger.info("HTTP Response: 201 CREATED - Transfer by account number successful, Transaction ID: "
                    + transaction.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Transfer by account number failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Get transaction by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get transaction by ID", description = "Retrieve transaction information by ID")
    @ApiResponse(responseCode = "200", description = "Transaction found")
    @ApiResponse(responseCode = "404", description = "Transaction not found")
    public ResponseEntity<TransactionResponseDto> getTransactionById(@PathVariable Long id) {
        AppLogger.info("HTTP Request: GET /api/transactions/" + id);

        try {
            TransactionResponseDto transaction = transactionService.getTransactionById(id);
            AppLogger.info("HTTP Response: 200 OK - Transaction retrieved successfully");
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Failed to get transaction: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Get transaction by reference number
     */
    @GetMapping("/reference/{referenceNumber}")
    @Operation(summary = "Get transaction by reference", description = "Retrieve transaction by reference number")
    @ApiResponse(responseCode = "200", description = "Transaction found")
    @ApiResponse(responseCode = "404", description = "Transaction not found")
    public ResponseEntity<TransactionResponseDto> getTransactionByReference(@PathVariable String referenceNumber) {
        AppLogger.info(
                "HTTP Request: GET /api/transactions/reference/" + AppLogger.maskSensitiveData(referenceNumber));

        try {
            TransactionResponseDto transaction = transactionService.getTransactionByReference(referenceNumber);
            AppLogger.info("HTTP Response: 200 OK - Transaction retrieved by reference successfully");
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Failed to get transaction by reference: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Get transactions by account ID
     */
    @GetMapping("/account/{accountId}")
    @Operation(summary = "Get transactions by account", description = "Retrieve transactions for a specific account")
    @ApiResponse(responseCode = "200", description = "Transactions retrieved successfully")
    public ResponseEntity<Page<TransactionResponseDto>> getTransactionsByAccountId(
            @PathVariable Long accountId, Pageable pageable) {
        AppLogger.info("HTTP Request: GET /api/transactions/account/" + accountId);

        try {
            Page<TransactionResponseDto> transactions = transactionService.getTransactionsByAccountId(accountId,
                    pageable);
            AppLogger.info("HTTP Response: 200 OK - Retrieved " + transactions.getTotalElements()
                    + " transactions for account");
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Failed to get transactions for account: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Get transaction history within date range
     */
    @GetMapping("/account/{accountId}/history")
    @Operation(summary = "Get transaction history", description = "Get transactions for an account within date range")
    @ApiResponse(responseCode = "200", description = "Transaction history retrieved successfully")
    public ResponseEntity<List<TransactionResponseDto>> getTransactionHistory(
            @PathVariable Long accountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        AppLogger.info("HTTP Request: GET /api/transactions/account/" + accountId + "/history - Date range: "
                + startDate + " to " + endDate);

        try {
            List<TransactionResponseDto> transactions = transactionService.getTransactionsByAccountIdAndDateRange(
                    accountId, startDate, endDate);
            AppLogger.info("HTTP Response: 200 OK - Retrieved " + transactions.size() + " historical transactions");
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Failed to get transaction history: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Get all transactions (Admin only)
     */
    @GetMapping
    @Operation(summary = "Get all transactions", description = "Retrieve all transactions (Admin only)")
    @ApiResponse(responseCode = "200", description = "Transactions retrieved successfully")
    public ResponseEntity<List<TransactionResponseDto>> getAllTransactions() {
        AppLogger.info("HTTP Request: GET /api/transactions - Admin accessing all transactions");

        try {
            List<TransactionResponseDto> transactions = transactionService.getAllTransactions();
            AppLogger.info("HTTP Response: 200 OK - Retrieved " + transactions.size() + " total transactions");
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Failed to get all transactions: " + e.getMessage());
            throw e;
        }
    }
}
