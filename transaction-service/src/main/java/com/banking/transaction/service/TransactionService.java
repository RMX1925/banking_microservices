package com.banking.transaction.service;

import com.banking.transaction.client.AccountServiceClient;
import com.banking.transaction.client.AccountDto;
import com.banking.transaction.client.BalanceUpdateDto;
import com.banking.transaction.dto.*;
import com.banking.transaction.entity.Transaction;
import com.banking.transaction.exception.TransactionNotFoundException;
import com.banking.transaction.exception.TransactionProcessingException;
import com.banking.transaction.mapper.TransactionMapper;
import com.banking.transaction.repository.TransactionRepository;
import com.banking.transaction.util.AppLogger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 🎓 SIMPLIFIED TRANSACTION SERVICE FOR FRESHERS
 * 
 * This service handles all transaction-related operations.
 * Uses simple, direct logging instead of complex AOP annotations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;
    private final AccountServiceClient accountServiceClient;

    /**
     * 🎓 SIMPLE VERSION: Process deposit transaction
     * No complex annotations - just clear, simple logging for freshers
     */
    public TransactionResponseDto deposit(DepositRequestDto depositRequest) {
        // Start timing and log method start
        long startTime = AppLogger.startTimer();
        AppLogger.methodStart("TransactionService", "deposit", depositRequest.getAccountId(),
                "amount=[AMOUNT_MASKED]");

        try {
            AppLogger.info("Processing deposit transaction for account: " + depositRequest.getAccountId());

            Transaction transaction = createTransaction(
                    null,
                    depositRequest.getAccountId(),
                    depositRequest.getAmount(),
                    Transaction.TransactionType.DEPOSIT,
                    depositRequest.getDescription(),
                    depositRequest.getCurrencyCode());

            try {
                // Verify account exists and credit the amount
                AppLogger.info("Calling account service to credit account: " + depositRequest.getAccountId());

                AccountDto updatedAccount = accountServiceClient.creditAccount(
                        depositRequest.getAccountId(),
                        new BalanceUpdateDto(depositRequest.getAmount(), depositRequest.getDescription()));

                AppLogger.info("Account service call successful - account credited");

                transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
                transaction.setProcessedAt(LocalDateTime.now());

                Transaction savedTransaction = transactionRepository.save(transaction);
                TransactionResponseDto response = transactionMapper.toResponseDto(savedTransaction);

                // Log success and banking event
                AppLogger.methodSuccess("TransactionService", "deposit", System.currentTimeMillis() - startTime,
                        "Deposit completed");
                AppLogger.bankingEvent("DEPOSIT_COMPLETED", savedTransaction.getReferenceNumber(),
                        "Deposit transaction processed successfully");

                return response;

            } catch (Exception e) {
                transaction.setStatus(Transaction.TransactionStatus.FAILED);
                transactionRepository.save(transaction);
                AppLogger
                        .warn("Deposit failed for account " + depositRequest.getAccountId() + ": " + e.getMessage());
                throw new TransactionProcessingException("Deposit failed: " + e.getMessage());
            }

        } catch (Exception e) {
            // Log error
            AppLogger.methodError("TransactionService", "deposit", System.currentTimeMillis() - startTime, e);
            throw e; // Re-throw the exception
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Process withdrawal transaction
     */
    public TransactionResponseDto withdraw(WithdrawalRequestDto withdrawalRequest) {
        // Start timing and log method start
        long startTime = AppLogger.startTimer();
        AppLogger.methodStart("TransactionService", "withdraw", withdrawalRequest.getAccountId(),
                "amount=[AMOUNT_MASKED]");

        try {
            AppLogger.info("Processing withdrawal transaction for account: " + withdrawalRequest.getAccountId());

            Transaction transaction = createTransaction(
                    withdrawalRequest.getAccountId(),
                    null,
                    withdrawalRequest.getAmount(),
                    Transaction.TransactionType.WITHDRAWAL,
                    withdrawalRequest.getDescription(),
                    withdrawalRequest.getCurrencyCode());

            try {
                // Verify account exists and debit the amount
                AppLogger.info("Calling account service to debit account: " + withdrawalRequest.getAccountId());

                accountServiceClient.debitAccount(
                        withdrawalRequest.getAccountId(),
                        new BalanceUpdateDto(withdrawalRequest.getAmount(), withdrawalRequest.getDescription()));

                AppLogger.info("Account service call successful - account debited");

                transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
                transaction.setProcessedAt(LocalDateTime.now());

                Transaction savedTransaction = transactionRepository.save(transaction);
                TransactionResponseDto response = transactionMapper.toResponseDto(savedTransaction);

                // Log success and banking event
                AppLogger.methodSuccess("TransactionService", "withdraw", System.currentTimeMillis() - startTime,
                        "Withdrawal completed");
                AppLogger.bankingEvent("WITHDRAWAL_COMPLETED", savedTransaction.getReferenceNumber(),
                        "Withdrawal transaction processed successfully");

                return response;

            } catch (Exception e) {
                transaction.setStatus(Transaction.TransactionStatus.FAILED);
                transactionRepository.save(transaction);
                AppLogger.warn(
                        "Withdrawal failed for account " + withdrawalRequest.getAccountId() + ": " + e.getMessage());
                throw new TransactionProcessingException("Withdrawal failed: " + e.getMessage());
            }

        } catch (Exception e) {
            // Log error
            AppLogger.methodError("TransactionService", "withdraw", System.currentTimeMillis() - startTime, e);
            throw e; // Re-throw the exception
        }
    }

    /**
     * 🎓 SIMPLE VERSION: Process transfer transaction
     */
    public TransactionResponseDto transfer(TransferRequestDto transferRequest) {
        // Start timing and log method start
        long startTime = AppLogger.startTimer();
        AppLogger.methodStart("TransactionService", "transfer",
                "from=[ACCOUNT_MASKED]", "to=[ACCOUNT_MASKED]", "amount=[AMOUNT_MASKED]");

        try {
            AppLogger.info("Processing transfer transaction between accounts");

            if (transferRequest.getFromAccountId().equals(transferRequest.getToAccountId())) {
                AppLogger.warn("Transfer rejected - cannot transfer to the same account");
                throw new TransactionProcessingException("Cannot transfer to the same account");
            }
            Transaction transaction = createTransaction(
                    transferRequest.getFromAccountId(),
                    transferRequest.getToAccountId(),
                    transferRequest.getAmount(),
                    Transaction.TransactionType.TRANSFER,
                    transferRequest.getDescription(),
                    transferRequest.getCurrencyCode());

            try {
                // Verify both accounts exist
                AppLogger.info("Verifying source and destination accounts exist");
                accountServiceClient.getAccountById(transferRequest.getFromAccountId());
                accountServiceClient.getAccountById(transferRequest.getToAccountId());
                AppLogger.info("Account verification successful");

                // Debit from source account
                AppLogger.info("Debiting from source account");
                accountServiceClient.debitAccount(
                        transferRequest.getFromAccountId(),
                        new BalanceUpdateDto(transferRequest.getAmount(),
                                "Transfer to account " + transferRequest.getToAccountId()));

                // Credit to destination account
                AppLogger.info("Crediting to destination account");
                accountServiceClient.creditAccount(
                        transferRequest.getToAccountId(),
                        new BalanceUpdateDto(transferRequest.getAmount(),
                                "Transfer from account " + transferRequest.getFromAccountId()));

                transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
                transaction.setProcessedAt(LocalDateTime.now());

                Transaction savedTransaction = transactionRepository.save(transaction);
                TransactionResponseDto response = transactionMapper.toResponseDto(savedTransaction);

                // Log success and banking event
                AppLogger.methodSuccess("TransactionService", "transfer", System.currentTimeMillis() - startTime,
                        "Transfer completed");
                AppLogger.bankingEvent("TRANSFER_COMPLETED", savedTransaction.getReferenceNumber(),
                        "Money transfer processed successfully");

                return response;

            } catch (Exception e) {
                transaction.setStatus(Transaction.TransactionStatus.FAILED);
                transactionRepository.save(transaction);
                AppLogger.warn("Transfer failed: " + e.getMessage());
                throw new TransactionProcessingException("Transfer failed: " + e.getMessage());
            }

        } catch (Exception e) {
            // Log error
            AppLogger.methodError("TransactionService", "transfer", System.currentTimeMillis() - startTime, e);
            throw e; // Re-throw the exception
        }
    }

    public TransactionResponseDto transferByAccountNumber(TransferByAccountNumberRequestDto transferRequest) {
        log.info("Processing transfer by account number: From {} to {} - Amount {}",
                transferRequest.getFromAccountNumber(), transferRequest.getToAccountNumber(),
                transferRequest.getAmount());

        if (transferRequest.getFromAccountNumber().equals(transferRequest.getToAccountNumber())) {
            throw new TransactionProcessingException("Cannot transfer to the same account");
        }

        // Get account details by account numbers
        AccountDto fromAccount = accountServiceClient.getAccountByAccountNumber(transferRequest.getFromAccountNumber());
        AccountDto toAccount = accountServiceClient.getAccountByAccountNumber(transferRequest.getToAccountNumber());

        // Create transfer request using account IDs
        TransferRequestDto internalTransferRequest = new TransferRequestDto();
        internalTransferRequest.setFromAccountId(fromAccount.getId());
        internalTransferRequest.setToAccountId(toAccount.getId());
        internalTransferRequest.setAmount(transferRequest.getAmount());
        internalTransferRequest.setDescription(transferRequest.getDescription());
        internalTransferRequest.setCurrencyCode(transferRequest.getCurrencyCode());

        // Use existing transfer logic
        return transfer(internalTransferRequest);
    }

    @Transactional(readOnly = true)
    public TransactionResponseDto getTransactionById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found with ID: " + id));
        return transactionMapper.toResponseDto(transaction);
    }

    @Transactional(readOnly = true)
    public TransactionResponseDto getTransactionByReference(String referenceNumber) {
        Transaction transaction = transactionRepository.findByReferenceNumber(referenceNumber)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found: " + referenceNumber));
        return transactionMapper.toResponseDto(transaction);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponseDto> getTransactionsByAccountId(Long accountId, Pageable pageable) {
        Page<Transaction> transactions = transactionRepository.findByAccountId(accountId, pageable);
        return transactions.map(transactionMapper::toResponseDto);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponseDto> getTransactionsByAccountIdAndDateRange(
            Long accountId, LocalDateTime startDate, LocalDateTime endDate) {
        List<Transaction> transactions = transactionRepository.findByAccountIdAndDateRange(
                accountId, startDate, endDate);
        return transactions.stream()
                .map(transactionMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TransactionResponseDto> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(transactionMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    private Transaction createTransaction(Long fromAccountId, Long toAccountId,
            java.math.BigDecimal amount,
            Transaction.TransactionType type,
            String description, String currencyCode) {
        Transaction transaction = new Transaction();
        transaction.setReferenceNumber(generateReferenceNumber());
        transaction.setFromAccountId(fromAccountId);
        transaction.setToAccountId(toAccountId);
        transaction.setAmount(amount);
        transaction.setTransactionType(type);
        transaction.setDescription(description);
        transaction.setCurrencyCode(currencyCode);
        transaction.setStatus(Transaction.TransactionStatus.PENDING);

        return transactionRepository.save(transaction);
    }

    private String generateReferenceNumber() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
