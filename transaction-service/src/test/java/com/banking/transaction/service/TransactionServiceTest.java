package com.banking.transaction.service;

import com.banking.transaction.client.AccountServiceClient;
import com.banking.transaction.client.AccountDto;
import com.banking.transaction.client.BalanceUpdateDto;
import com.banking.transaction.dto.DepositRequestDto;
import com.banking.transaction.dto.TransactionResponseDto;
import com.banking.transaction.dto.TransferRequestDto;
import com.banking.transaction.dto.WithdrawalRequestDto;
import com.banking.transaction.entity.Transaction;
import com.banking.transaction.entity.Transaction.TransactionStatus;
import com.banking.transaction.entity.Transaction.TransactionType;
import com.banking.transaction.exception.TransactionNotFoundException;
import com.banking.transaction.mapper.TransactionMapper;
import com.banking.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TransactionMapper transactionMapper;

    @Mock
    private AccountServiceClient accountServiceClient;

    @InjectMocks
    private TransactionService transactionService;

    private Transaction testTransaction;
    private TransactionResponseDto responseDto;
    private DepositRequestDto depositRequest;
    private WithdrawalRequestDto withdrawalRequest;
    private TransferRequestDto transferRequest;

    @BeforeEach
    void setUp() {
        testTransaction = new Transaction();
        testTransaction.setId(1L);
        testTransaction.setReferenceNumber("TXN-123456");
        testTransaction.setFromAccountId(1L);
        testTransaction.setToAccountId(2L);
        testTransaction.setAmount(BigDecimal.valueOf(100.00));
        testTransaction.setTransactionType(TransactionType.DEPOSIT);
        testTransaction.setStatus(TransactionStatus.COMPLETED);
        testTransaction.setDescription("Test transaction");
        testTransaction.setCurrencyCode("USD");
        testTransaction.setCreatedAt(LocalDateTime.now());

        responseDto = new TransactionResponseDto();
        responseDto.setId(1L);
        responseDto.setReferenceNumber("TXN-123456");
        responseDto.setFromAccountId(1L);
        responseDto.setToAccountId(2L);
        responseDto.setAmount(BigDecimal.valueOf(100.00));
        responseDto.setTransactionType(TransactionType.DEPOSIT);
        responseDto.setStatus(TransactionStatus.COMPLETED);
        responseDto.setDescription("Test transaction");

        depositRequest = new DepositRequestDto();
        depositRequest.setAccountId(1L);
        depositRequest.setAmount(BigDecimal.valueOf(100.00));
        depositRequest.setDescription("Test deposit");
        depositRequest.setCurrencyCode("USD");

        withdrawalRequest = new WithdrawalRequestDto();
        withdrawalRequest.setAccountId(1L);
        withdrawalRequest.setAmount(BigDecimal.valueOf(50.00));
        withdrawalRequest.setDescription("Test withdrawal");
        withdrawalRequest.setCurrencyCode("USD");

        transferRequest = new TransferRequestDto();
        transferRequest.setFromAccountId(1L);
        transferRequest.setToAccountId(2L);
        transferRequest.setAmount(BigDecimal.valueOf(75.00));
        transferRequest.setDescription("Test transfer");
        transferRequest.setCurrencyCode("USD");
    }

    @Test
    void deposit_Success() {
        // Given
        when(transactionRepository.save(any(Transaction.class))).thenReturn(testTransaction);
        when(transactionMapper.toResponseDto(testTransaction)).thenReturn(responseDto);
        when(accountServiceClient.creditAccount(eq(1L), any(BalanceUpdateDto.class))).thenReturn(new AccountDto());

        // When
        TransactionResponseDto result = transactionService.deposit(depositRequest);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("TXN-123456", result.getReferenceNumber());
        assertEquals(TransactionType.DEPOSIT, result.getTransactionType());
        assertEquals(TransactionStatus.COMPLETED, result.getStatus());

        verify(transactionRepository, times(2)).save(any(Transaction.class));
        verify(accountServiceClient).creditAccount(eq(1L), any(BalanceUpdateDto.class));
    }

    @Test
    void withdraw_Success() {
        // Given
        when(transactionRepository.save(any(Transaction.class))).thenReturn(testTransaction);
        when(transactionMapper.toResponseDto(testTransaction)).thenReturn(responseDto);
        when(accountServiceClient.debitAccount(eq(1L), any(BalanceUpdateDto.class))).thenReturn(new AccountDto());

        // When
        TransactionResponseDto result = transactionService.withdraw(withdrawalRequest);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("TXN-123456", result.getReferenceNumber());
        assertEquals(TransactionType.DEPOSIT, result.getTransactionType()); // ResponseDto setup

        verify(transactionRepository, times(2)).save(any(Transaction.class));
        verify(accountServiceClient).debitAccount(eq(1L), any(BalanceUpdateDto.class));
    }

    @Test
    void transfer_Success() {
        // Given
        when(transactionRepository.save(any(Transaction.class))).thenReturn(testTransaction);
        when(transactionMapper.toResponseDto(testTransaction)).thenReturn(responseDto);
        when(accountServiceClient.debitAccount(eq(1L), any(BalanceUpdateDto.class))).thenReturn(new AccountDto());
        when(accountServiceClient.creditAccount(eq(2L), any(BalanceUpdateDto.class))).thenReturn(new AccountDto());

        // When
        TransactionResponseDto result = transactionService.transfer(transferRequest);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("TXN-123456", result.getReferenceNumber());

        verify(transactionRepository, times(2)).save(any(Transaction.class));
        verify(accountServiceClient).debitAccount(eq(1L), any(BalanceUpdateDto.class));
        verify(accountServiceClient).creditAccount(eq(2L), any(BalanceUpdateDto.class));
    }

    @Test
    void getTransactionById_Success() {
        // Given
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(testTransaction));
        when(transactionMapper.toResponseDto(testTransaction)).thenReturn(responseDto);

        // When
        TransactionResponseDto result = transactionService.getTransactionById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("TXN-123456", result.getReferenceNumber());

        verify(transactionRepository).findById(1L);
        verify(transactionMapper).toResponseDto(testTransaction);
    }

    @Test
    void getTransactionById_NotFound() {
        // Given
        when(transactionRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(TransactionNotFoundException.class, () -> {
            transactionService.getTransactionById(1L);
        });

        verify(transactionRepository).findById(1L);
        verify(transactionMapper, never()).toResponseDto(any());
    }

    @Test
    void getTransactionsByAccountId_Success() {
        // Given
        List<Transaction> transactions = Arrays.asList(testTransaction);
        Page<Transaction> transactionPage = new PageImpl<>(transactions);
        Pageable pageable = PageRequest.of(0, 10);
        when(transactionRepository.findByAccountId(1L, pageable)).thenReturn(transactionPage);
        when(transactionMapper.toResponseDto(testTransaction)).thenReturn(responseDto);

        // When
        Page<TransactionResponseDto> result = transactionService.getTransactionsByAccountId(1L, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(1L, result.getContent().get(0).getId());

        verify(transactionRepository).findByAccountId(1L, pageable);
        verify(transactionMapper).toResponseDto(testTransaction);
    }

    @Test
    void deposit_AccountServiceFailure() {
        // Given
        when(transactionRepository.save(any(Transaction.class))).thenReturn(testTransaction);
        when(accountServiceClient.creditAccount(eq(1L), any(BalanceUpdateDto.class)))
                .thenThrow(new RuntimeException("Account service error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            transactionService.deposit(depositRequest);
        });

        verify(transactionRepository, times(2)).save(any(Transaction.class)); // Initial save + failure update
    }
}
