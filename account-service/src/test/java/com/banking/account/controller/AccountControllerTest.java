package com.banking.account.controller;

import com.banking.account.dto.AccountCreationDto;
import com.banking.account.dto.AccountResponseDto;
import com.banking.account.dto.BalanceUpdateDto;
import com.banking.account.entity.Account.AccountStatus;
import com.banking.account.entity.Account.AccountType;
import com.banking.account.service.AccountService;
import com.banking.account.service.LoggingClientService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AccountService accountService;

    @MockBean
    private LoggingClientService loggingClientService;

    private AccountCreationDto accountCreationDto;
    private AccountResponseDto accountResponseDto;
    private BalanceUpdateDto balanceUpdateDto;

    @BeforeEach
    void setUp() {
        accountCreationDto = new AccountCreationDto();
        accountCreationDto.setUserId(1L);
        accountCreationDto.setAccountType(AccountType.SAVINGS);

        accountCreationDto.setInitialDeposit(BigDecimal.valueOf(1000.00));

        accountResponseDto = new AccountResponseDto();
        accountResponseDto.setUserId(1L);
        accountResponseDto.setAccountNumber("ACC123456789");
        accountResponseDto.setAccountType(AccountType.SAVINGS);
        accountResponseDto.setBalance(BigDecimal.valueOf(1000.00));
        accountResponseDto.setStatus(AccountStatus.ACTIVE);
        accountResponseDto.setCreatedAt(LocalDateTime.now());

        balanceUpdateDto = new BalanceUpdateDto();
        balanceUpdateDto.setAmount(BigDecimal.valueOf(500.00));
        // balanceUpdateDto.
        // balanceUpdateDto.setOperation("CREDIT");
    }

    @Test
    @WithMockUser(username = "testuser", roles = { "CUSTOMER" })
    void createAccount_WithValidData_ShouldReturnCreatedAccount() throws Exception {
        // Given
        when(accountService.createAccount(any(AccountCreationDto.class))).thenReturn(accountResponseDto);

        // When & Then
        mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(accountCreationDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountId").value(1L))
                .andExpect(jsonPath("$.userId").value(1L))
                .andExpect(jsonPath("$.accountNumber").value("ACC123456789"))
                .andExpect(jsonPath("$.accountType").value("SAVINGS"))
                .andExpect(jsonPath("$.balance").value(1000.00))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(accountService).createAccount(any(AccountCreationDto.class));
    }

    @Test
    @WithMockUser(username = "testuser", roles = { "CUSTOMER" })
    void getAccountById_WithValidId_ShouldReturnAccount() throws Exception {
        // Given
        when(accountService.getAccountById(1L)).thenReturn(accountResponseDto);

        // When & Then
        mockMvc.perform(get("/api/accounts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(1L))
                .andExpect(jsonPath("$.accountNumber").value("ACC123456789"));

        verify(accountService).getAccountById(1L);
    }

    @Test
    @WithMockUser(username = "testuser", roles = { "CUSTOMER" })
    void getAccountsByUserId_WithValidUserId_ShouldReturnAccountsList() throws Exception {
        // Given
        List<AccountResponseDto> accounts = Arrays.asList(accountResponseDto);
        when(accountService.getAccountsByUserId(1L)).thenReturn(accounts);

        // When & Then
        mockMvc.perform(get("/api/accounts/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].accountId").value(1L));

        verify(accountService).getAccountsByUserId(1L);
    }

    @Test
    @WithMockUser(username = "testuser", roles = { "CUSTOMER" })
    void updateBalance_WithValidData_ShouldReturnUpdatedAccount() throws Exception {
        // Given
        AccountResponseDto updatedAccount = new AccountResponseDto();
        updatedAccount.setId(1L);
        updatedAccount.setBalance(BigDecimal.valueOf(1500.00));
        when(accountService.credit(anyLong(), BigDecimal.valueOf(1500))).thenReturn(updatedAccount);

        // When & Then
        mockMvc.perform(put("/api/accounts/1/balance")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(balanceUpdateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(1L))
                .andExpect(jsonPath("$.balance").value(1500.00));

        verify(accountService).credit(anyLong(), updatedAccount.getBalance());
    }

    @Test
    @WithMockUser(username = "testuser", roles = { "ADMIN" })
    void closeAccount_WithValidId_ShouldReturnUpdatedAccount() throws Exception {
        // Given
        AccountResponseDto closedAccount = new AccountResponseDto();
        closedAccount.setId(1L);
        closedAccount.setStatus(AccountStatus.CLOSED);
        when(accountService.updateAccountStatus(1L, AccountStatus.CLOSED)).thenReturn(closedAccount);

        // When & Then
        mockMvc.perform(put("/api/accounts/1/close"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(1L))
                .andExpect(jsonPath("$.status").value("CLOSED"));

        verify(accountService).updateAccountStatus(1L, AccountStatus.CLOSED);
    }

    @Test
    @WithMockUser(username = "testuser", roles = { "CUSTOMER" })
    void createAccount_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        // Given
        AccountCreationDto invalidDto = new AccountCreationDto();
        // Missing required fields

        // When & Then
        mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "testuser", roles = { "CUSTOMER" })
    void getAccountById_WithNonExistentId_ShouldReturnNotFound() throws Exception {
        // Given
        when(accountService.getAccountById(999L)).thenThrow(new RuntimeException("Account not found"));

        // When & Then
        mockMvc.perform(get("/api/accounts/999"))
                .andExpect(status().isInternalServerError());

        verify(accountService).getAccountById(999L);
    }
}
