package com.banking.account.service;

import com.banking.account.dto.AccountCreationDto;
import com.banking.account.dto.AccountResponseDto;
import com.banking.account.entity.Account;
import com.banking.account.exception.AccountNotFoundException;
import com.banking.account.exception.InsufficientFundsException;
import com.banking.account.exception.UserNotFoundException;
import com.banking.account.mapper.AccountMapper;
import com.banking.account.repository.AccountRepository;
import com.banking.account.client.UserServiceClient;
import com.banking.account.util.AppLogger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * 🎓 SIMPLIFIED ACCOUNT SERVICE FOR FRESHERS
 * 
 * This service handles all account-related operations.
 * Uses simple, direct logging instead of complex AOP annotations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final UserServiceClient userServiceClient;
    private final Random random = new Random();

    /**
     * 🎓 SIMPLE VERSION: Create a new account
     * No complex annotations - just clear, simple logging for freshers
     */
    public AccountResponseDto createAccount(AccountCreationDto creationDto) {
        // Start timing and log method start
        long startTime = AppLogger.startTimer();
        AppLogger.methodStart("AccountService", "createAccount", creationDto.getUserId(),
                creationDto.getAccountType());

        try {
            // Verify user exists
            try {
                userServiceClient.getUserById(creationDto.getUserId());
                AppLogger.info("User verification successful for user ID: " + creationDto.getUserId());
            } catch (Exception e) {
                AppLogger.warn("User verification failed for user ID: " + creationDto.getUserId());
                throw new UserNotFoundException("User not found with ID: " + creationDto.getUserId());
            }

            Account account = accountMapper.toEntity(creationDto);
            account.setAccountNumber(generateAccountNumber());

            // Set interest rate based on account type
            switch (account.getAccountType()) {
                case SAVINGS:
                    account.setInterestRate(new BigDecimal("2.5"));
                    AppLogger.info("Set SAVINGS account interest rate: 2.5%");
                    break;
                case CHECKING:
                    account.setInterestRate(new BigDecimal("0.1"));
                    AppLogger.info("Set CHECKING account interest rate: 0.1%");
                    break;
                case BUSINESS:
                    account.setInterestRate(new BigDecimal("1.5"));
                    AppLogger.info("Set BUSINESS account interest rate: 1.5%");
                    break;
                case CREDIT:
                    account.setInterestRate(new BigDecimal("18.0"));
                    AppLogger.info("Set CREDIT account interest rate: 18.0%");
                    break;
            }

            Account savedAccount = accountRepository.save(account);
            AccountResponseDto response = accountMapper.toResponseDto(savedAccount);

            // Log success and banking event
            AppLogger.methodSuccess("AccountService", "createAccount", System.currentTimeMillis() - startTime,
                    "Account created");
            AppLogger.bankingEvent("ACCOUNT_CREATED", savedAccount.getAccountNumber(),
                    "New " + account.getAccountType() + " account for user: " + creationDto.getUserId());

            return response;

        } catch (Exception e) {
            // Log error
            AppLogger.methodError("AccountService", "createAccount", System.currentTimeMillis() - startTime, e);
            throw e; // Re-throw the exception
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Get account by ID
     */
    @Transactional(readOnly = true)
    public AccountResponseDto getAccountById(Long accountId) {
        AppLogger.methodStart("AccountService", "getAccountById", accountId);

        try {
            Account account = accountRepository.findById(accountId)
                    .orElseThrow(() -> {
                        AppLogger.warn("Account not found with ID: " + accountId);
                        return new AccountNotFoundException("Account not found with ID: " + accountId);
                    });

            AccountResponseDto response = accountMapper.toResponseDto(account);
            AppLogger.info("Account retrieved successfully: " + account.getAccountNumber());

            return response;
        } catch (Exception e) {
            AppLogger.error("Failed to retrieve account by ID: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Get account by account number
     */
    @Transactional(readOnly = true)
    public AccountResponseDto getAccountByNumber(String accountNumber) {
        AppLogger.methodStart("AccountService", "getAccountByNumber", accountNumber);

        try {
            Account account = accountRepository.findByAccountNumber(accountNumber)
                    .orElseThrow(() -> {
                        AppLogger.warn("Account not found: " + accountNumber);
                        return new AccountNotFoundException("Account not found: " + accountNumber);
                    });

            AccountResponseDto response = accountMapper.toResponseDto(account);
            AppLogger.info("Account retrieved by number successfully");

            return response;
        } catch (Exception e) {
            AppLogger.error("Failed to retrieve account by number: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Get all accounts for a user
     */
    @Transactional(readOnly = true)
    public List<AccountResponseDto> getAccountsByUserId(Long userId) {
        long startTime = AppLogger.startTimer();
        AppLogger.methodStart("AccountService", "getAccountsByUserId", userId);

        try {
            List<Account> accounts = accountRepository.findByUserId(userId);
            List<AccountResponseDto> response = accounts.stream()
                    .map(accountMapper::toResponseDto)
                    .collect(Collectors.toList());

            AppLogger.methodSuccess("AccountService", "getAccountsByUserId",
                    System.currentTimeMillis() - startTime, "Found " + response.size() + " accounts");

            return response;
        } catch (Exception e) {
            AppLogger.methodError("AccountService", "getAccountsByUserId",
                    System.currentTimeMillis() - startTime, e);
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Get all accounts
     */
    @Transactional(readOnly = true)
    public List<AccountResponseDto> getAllAccounts() {
        long startTime = AppLogger.startTimer();
        AppLogger.methodStart("AccountService", "getAllAccounts");

        try {
            List<AccountResponseDto> accounts = accountRepository.findAll().stream()
                    .map(accountMapper::toResponseDto)
                    .collect(Collectors.toList());

            AppLogger.methodSuccess("AccountService", "getAllAccounts",
                    System.currentTimeMillis() - startTime, "Retrieved " + accounts.size() + " accounts");

            return accounts;
        } catch (Exception e) {
            AppLogger.methodError("AccountService", "getAllAccounts",
                    System.currentTimeMillis() - startTime, e);
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Update account status
     */
    public AccountResponseDto updateAccountStatus(Long accountId, Account.AccountStatus status) {
        AppLogger.methodStart("AccountService", "updateAccountStatus", accountId, status);

        try {
            Account account = accountRepository.findById(accountId)
                    .orElseThrow(() -> new AccountNotFoundException("Account not found with ID: " + accountId));

            Account.AccountStatus oldStatus = account.getStatus();
            account.setStatus(status);
            Account updatedAccount = accountRepository.save(account);

            AppLogger.info("Account status updated: " + accountId + " - " + oldStatus + " -> " + status);
            AppLogger.bankingEvent("ACCOUNT_STATUS_CHANGED", account.getAccountNumber(),
                    "Status changed from " + oldStatus + " to " + status);

            return accountMapper.toResponseDto(updatedAccount);
        } catch (Exception e) {
            AppLogger.error("Failed to update account status: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Credit money to account
     */
    public AccountResponseDto credit(Long accountId, BigDecimal amount) {
        long startTime = AppLogger.startTimer();
        AppLogger.methodStart("AccountService", "credit", accountId, "amount=[AMOUNT_MASKED]");

        try {
            Account account = accountRepository.findById(accountId)
                    .orElseThrow(() -> new AccountNotFoundException("Account not found with ID: " + accountId));

            if (account.getStatus() != Account.AccountStatus.ACTIVE) {
                AppLogger.warn("Attempted to credit inactive account: " + account.getAccountNumber());
                throw new IllegalStateException("Account is not active");
            }

            BigDecimal oldBalance = account.getBalance();
            account.setBalance(account.getBalance().add(amount));
            Account updatedAccount = accountRepository.save(account);

            AppLogger.methodSuccess("AccountService", "credit", System.currentTimeMillis() - startTime,
                    "Account credited");
            AppLogger.bankingEvent("ACCOUNT_CREDITED", account.getAccountNumber(),
                    "Amount credited - Balance updated");

            return accountMapper.toResponseDto(updatedAccount);

        } catch (Exception e) {
            AppLogger.methodError("AccountService", "credit", System.currentTimeMillis() - startTime, e);
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Debit money from account
     */
    public AccountResponseDto debit(Long accountId, BigDecimal amount) {
        long startTime = AppLogger.startTimer();
        AppLogger.methodStart("AccountService", "debit", accountId, "amount=[AMOUNT_MASKED]");

        try {
            Account account = accountRepository.findById(accountId)
                    .orElseThrow(() -> new AccountNotFoundException("Account not found with ID: " + accountId));

            if (account.getStatus() != Account.AccountStatus.ACTIVE) {
                AppLogger.warn("Attempted to debit inactive account: " + account.getAccountNumber());
                throw new IllegalStateException("Account is not active");
            }

            if (account.getBalance().compareTo(amount) < 0) {
                AppLogger.warn("Insufficient funds for debit - Account: " + account.getAccountNumber());
                throw new InsufficientFundsException("Insufficient funds. Available: " + account.getBalance());
            }

            BigDecimal oldBalance = account.getBalance();
            account.setBalance(account.getBalance().subtract(amount));
            Account updatedAccount = accountRepository.save(account);

            AppLogger.methodSuccess("AccountService", "debit", System.currentTimeMillis() - startTime,
                    "Account debited");
            AppLogger.bankingEvent("ACCOUNT_DEBITED", account.getAccountNumber(),
                    "Amount debited - Balance updated");

            return accountMapper.toResponseDto(updatedAccount);

        } catch (Exception e) {
            AppLogger.methodError("AccountService", "debit", System.currentTimeMillis() - startTime, e);
            throw e;
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Get account balance
     */
    @Transactional(readOnly = true)
    public BigDecimal getAccountBalance(Long accountId) {
        AppLogger.methodStart("AccountService", "getAccountBalance", accountId);

        try {
            Account account = accountRepository.findById(accountId)
                    .orElseThrow(() -> new AccountNotFoundException("Account not found with ID: " + accountId));

            AppLogger.info("Balance inquiry completed for account: " + account.getAccountNumber());
            return account.getBalance();
        } catch (Exception e) {
            AppLogger.error("Failed to get account balance: " + e.getMessage());
            throw e;
        }
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            // Generate 10-digit account number
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 10; i++) {
                sb.append(random.nextInt(10));
            }
            accountNumber = sb.toString();
        } while (accountRepository.existsByAccountNumber(accountNumber));

        return accountNumber;
    }
}
