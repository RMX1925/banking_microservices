package com.banking.account.service;

import com.banking.account.dto.AccountCreationDto;
import com.banking.account.dto.AccountResponseDto;
import com.banking.account.entity.Account;
import com.banking.account.entity.Account.AccountStatus;
import com.banking.account.entity.Account.AccountType;
import com.banking.account.exception.AccountNotFoundException;
import com.banking.account.exception.InsufficientFundsException;
import com.banking.account.mapper.AccountMapper;
import com.banking.account.repository.AccountRepository;
import com.banking.account.client.UserServiceClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountMapper accountMapper;

    @Mock
    private UserServiceClient userServiceClient;

    @InjectMocks
    private AccountService accountService;

    private Account testAccount;
    private AccountCreationDto creationDto;
    private AccountResponseDto responseDto;

    @BeforeEach
    void setUp() {
        testAccount = new Account();
        testAccount.setId(1L);
        testAccount.setAccountNumber("1234567890");
        testAccount.setUserId(1L);
        testAccount.setAccountType(AccountType.CHECKING);
        testAccount.setBalance(BigDecimal.valueOf(1000.00));
        testAccount.setStatus(AccountStatus.ACTIVE);
        testAccount.setCreatedAt(LocalDateTime.now());

        creationDto = new AccountCreationDto();
        creationDto.setUserId(1L);
        creationDto.setAccountType(AccountType.CHECKING);
        creationDto.setInitialDeposit(BigDecimal.valueOf(500.00));

        responseDto = new AccountResponseDto();
        responseDto.setId(1L);
        responseDto.setAccountNumber("1234567890");
        responseDto.setUserId(1L);
        responseDto.setAccountType(AccountType.CHECKING);
        responseDto.setBalance(BigDecimal.valueOf(1000.00));
        responseDto.setStatus(AccountStatus.ACTIVE);
    }

    @Test
    void createAccount_Success() {
        // Given
        when(userServiceClient.getUserById(1L)).thenReturn(new Object());
        when(accountMapper.toEntity(creationDto)).thenReturn(testAccount);
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(accountMapper.toResponseDto(testAccount)).thenReturn(responseDto);
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);

        // When
        AccountResponseDto result = accountService.createAccount(creationDto);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("1234567890", result.getAccountNumber());
        assertEquals(AccountType.CHECKING, result.getAccountType());
        assertEquals(BigDecimal.valueOf(1000.00), result.getBalance());

        verify(userServiceClient).getUserById(1L);
        verify(accountRepository).save(any(Account.class));
        verify(accountMapper).toResponseDto(testAccount);
    }

    @Test
    void getAccountById_Success() {
        // Given
        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
        when(accountMapper.toResponseDto(testAccount)).thenReturn(responseDto);

        // When
        AccountResponseDto result = accountService.getAccountById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("1234567890", result.getAccountNumber());

        verify(accountRepository).findById(1L);
        verify(accountMapper).toResponseDto(testAccount);
    }

    @Test
    void getAccountById_NotFound() {
        // Given
        when(accountRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(AccountNotFoundException.class, () -> {
            accountService.getAccountById(1L);
        });

        verify(accountRepository).findById(1L);
        verify(accountMapper, never()).toResponseDto(any());
    }

    @Test
    void getAccountByNumber_Success() {
        // Given
        when(accountRepository.findByAccountNumber("1234567890")).thenReturn(Optional.of(testAccount));
        when(accountMapper.toResponseDto(testAccount)).thenReturn(responseDto);

        // When
        AccountResponseDto result = accountService.getAccountByNumber("1234567890");

        // Then
        assertNotNull(result);
        assertEquals("1234567890", result.getAccountNumber());

        verify(accountRepository).findByAccountNumber("1234567890");
        verify(accountMapper).toResponseDto(testAccount);
    }

    @Test
    void getAccountsByUserId_Success() {
        // Given
        List<Account> accounts = Arrays.asList(testAccount);

        when(accountRepository.findByUserId(1L)).thenReturn(accounts);
        when(accountMapper.toResponseDto(testAccount)).thenReturn(responseDto);

        // When
        List<AccountResponseDto> result = accountService.getAccountsByUserId(1L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());

        verify(accountRepository).findByUserId(1L);
        verify(accountMapper).toResponseDto(testAccount);
    }

    @Test
    void credit_Success() {
        // Given
        BigDecimal creditAmount = BigDecimal.valueOf(500.00);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(accountMapper.toResponseDto(testAccount)).thenReturn(responseDto);

        // When
        AccountResponseDto result = accountService.credit(1L, creditAmount);

        // Then
        assertNotNull(result);
        verify(accountRepository).findById(1L);
        verify(accountRepository).save(testAccount);
        assertEquals(BigDecimal.valueOf(1500.00), testAccount.getBalance());
    }

    @Test
    void debit_Success() {
        // Given
        BigDecimal debitAmount = BigDecimal.valueOf(200.00);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(accountMapper.toResponseDto(testAccount)).thenReturn(responseDto);

        // When
        AccountResponseDto result = accountService.debit(1L, debitAmount);

        // Then
        assertNotNull(result);
        verify(accountRepository).findById(1L);
        verify(accountRepository).save(testAccount);
        assertEquals(BigDecimal.valueOf(800.00), testAccount.getBalance());
    }

    @Test
    void debit_InsufficientFunds() {
        // Given
        BigDecimal debitAmount = BigDecimal.valueOf(1500.00);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));

        // When & Then
        assertThrows(InsufficientFundsException.class, () -> {
            accountService.debit(1L, debitAmount);
        });

        verify(accountRepository).findById(1L);
        verify(accountRepository, never()).save(any());
    }

    @Test
    void getAccountBalance_Success() {
        // Given
        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));

        // When
        BigDecimal balance = accountService.getAccountBalance(1L);

        // Then
        assertEquals(BigDecimal.valueOf(1000.00), balance);
        verify(accountRepository).findById(1L);
    }

    @Test
    void updateAccountStatus_Success() {
        // Given
        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(testAccount)).thenReturn(testAccount);
        when(accountMapper.toResponseDto(testAccount)).thenReturn(responseDto);

        // When
        AccountResponseDto result = accountService.updateAccountStatus(1L, AccountStatus.SUSPENDED);

        // Then
        assertNotNull(result);
        assertEquals(AccountStatus.SUSPENDED, testAccount.getStatus());
        verify(accountRepository).findById(1L);
        verify(accountRepository).save(testAccount);
    }
}
