package com.banking.account.controller;

import com.banking.account.dto.AccountCreationDto;
import com.banking.account.dto.AccountResponseDto;
import com.banking.account.dto.BalanceUpdateDto;
import com.banking.account.entity.Account;
import com.banking.account.service.AccountService;
import com.banking.account.util.AppLogger;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;


@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Account Management", description = "Bank account management APIs")
public class AccountController {

    private final AccountService accountService;

    /**
     * 🎓 SIMPLE VERSION: Create a new account
     * No complex logging dependencies - just simple HTTP logging for freshers
     */
    @PostMapping
    @Operation(summary = "Create a new account", description = "Create a new bank account")
    @ApiResponse(responseCode = "201", description = "Account created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input data")
    public ResponseEntity<AccountResponseDto> createAccount(@Valid @RequestBody AccountCreationDto creationDto) {
        AppLogger.info("HTTP Request: POST /api/accounts - Creating account for user: " + creationDto.getUserId());

        try {
            AccountResponseDto account = accountService.createAccount(creationDto);
            AppLogger.info("HTTP Response: 201 CREATED - Account created with ID: " + account.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(account);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Failed to create account: " + e.getMessage());
            throw e; // Let Spring handle the exception response
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Get account by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get account by ID", description = "Retrieve account information by ID")
    @ApiResponse(responseCode = "200", description = "Account found")
    @ApiResponse(responseCode = "404", description = "Account not found")
    public ResponseEntity<AccountResponseDto> getAccountById(@PathVariable Long id) {
        AppLogger.info("HTTP Request: GET /api/accounts/" + id);

        try {
            AccountResponseDto account = accountService.getAccountById(id);
            AppLogger.info("HTTP Response: 200 OK - Account retrieved successfully");
            return ResponseEntity.ok(account);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Failed to get account: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Get account by account number
     */
    @GetMapping("/number/{accountNumber}")
    @Operation(summary = "Get account by number", description = "Retrieve account information by account number")
    @ApiResponse(responseCode = "200", description = "Account found")
    @ApiResponse(responseCode = "404", description = "Account not found")
    public ResponseEntity<AccountResponseDto> getAccountByNumber(@PathVariable String accountNumber) {
        AppLogger.info("HTTP Request: GET /api/accounts/number/" + AppLogger.maskSensitiveData(accountNumber));

        try {
            AccountResponseDto account = accountService.getAccountByNumber(accountNumber);
            AppLogger.info("HTTP Response: 200 OK - Account retrieved by number successfully");
            return ResponseEntity.ok(account);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Failed to get account by number: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Get accounts by user ID
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get accounts by user ID", description = "Retrieve all accounts for a specific user")
    @ApiResponse(responseCode = "200", description = "Accounts retrieved successfully")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<List<AccountResponseDto>> getAccountsByUserId(@PathVariable Long userId) {
        AppLogger.info("HTTP Request: GET /api/accounts/user/" + userId);

        try {
            List<AccountResponseDto> accounts = accountService.getAccountsByUserId(userId);
            AppLogger.info("HTTP Response: 200 OK - Retrieved " + accounts.size() + " accounts for user");
            return ResponseEntity.ok(accounts);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Failed to get accounts for user: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Get all accounts (Admin only)
     */
    @GetMapping
    @Operation(summary = "Get all accounts", description = "Retrieve all accounts (Admin only)")
    @ApiResponse(responseCode = "200", description = "Accounts retrieved successfully")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AccountResponseDto>> getAllAccounts() {
        AppLogger.info("HTTP Request: GET /api/accounts - Admin accessing all accounts");

        try {
            List<AccountResponseDto> accounts = accountService.getAllAccounts();
            AppLogger.info("HTTP Response: 200 OK - Retrieved " + accounts.size() + " total accounts");
            return ResponseEntity.ok(accounts);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Failed to get all accounts: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Update account status (Admin only)
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "Update account status", description = "Update account status")
    @ApiResponse(responseCode = "200", description = "Account status updated")
    @ApiResponse(responseCode = "404", description = "Account not found")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AccountResponseDto> updateAccountStatus(
            @PathVariable Long id,
            @RequestParam Account.AccountStatus status) {
        AppLogger.info("HTTP Request: PUT /api/accounts/" + id + "/status - New status: " + status);

        try {
            AccountResponseDto account = accountService.updateAccountStatus(id, status);
            AppLogger.info("HTTP Response: 200 OK - Account status updated successfully");
            return ResponseEntity.ok(account);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Failed to update account status: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Credit account (Add money)
     */
    @PostMapping("/{id}/credit")
    @Operation(summary = "Credit account", description = "Add money to account")
    @ApiResponse(responseCode = "200", description = "Account credited successfully")
    @ApiResponse(responseCode = "404", description = "Account not found")
    public ResponseEntity<AccountResponseDto> creditAccount(
            @PathVariable Long id,
            @Valid @RequestBody BalanceUpdateDto updateDto) {
        AppLogger.info("HTTP Request: POST /api/accounts/" + id + "/credit - Amount: [AMOUNT_MASKED]");

        try {
            AccountResponseDto account = accountService.credit(id, updateDto.getAmount());
            AppLogger.info("HTTP Response: 200 OK - Account credited successfully");
            return ResponseEntity.ok(account);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Failed to credit account: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Debit account (Withdraw money)
     */
    @PostMapping("/{id}/debit")
    @Operation(summary = "Debit account", description = "Withdraw money from account")
    @ApiResponse(responseCode = "200", description = "Account debited successfully")
    @ApiResponse(responseCode = "400", description = "Insufficient funds")
    @ApiResponse(responseCode = "404", description = "Account not found")
    public ResponseEntity<AccountResponseDto> debitAccount(
            @PathVariable Long id,
            @Valid @RequestBody BalanceUpdateDto updateDto) {
        AppLogger.info("HTTP Request: POST /api/accounts/" + id + "/debit - Amount: [AMOUNT_MASKED]");

        try {
            AccountResponseDto account = accountService.debit(id, updateDto.getAmount());
            AppLogger.info("HTTP Response: 200 OK - Account debited successfully");
            return ResponseEntity.ok(account);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Failed to debit account: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Get account balance
     */
    @GetMapping("/{id}/balance")
    @Operation(summary = "Get account balance", description = "Retrieve current account balance")
    @ApiResponse(responseCode = "200", description = "Balance retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Account not found")
    public ResponseEntity<BigDecimal> getAccountBalance(@PathVariable Long id) {
        AppLogger.info("HTTP Request: GET /api/accounts/" + id + "/balance");

        try {
            BigDecimal balance = accountService.getAccountBalance(id);
            AppLogger.info("HTTP Response: 200 OK - Balance retrieved successfully");
            return ResponseEntity.ok(balance);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Failed to get balance: " + e.getMessage());
            throw e;
        }
    }
}
