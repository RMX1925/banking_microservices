package com.banking.transaction.controller;

import com.banking.transaction.dto.DepositRequestDto;
import com.banking.transaction.dto.TransactionResponseDto;
import com.banking.transaction.dto.TransferRequestDto;
import com.banking.transaction.dto.WithdrawalRequestDto;
import com.banking.transaction.entity.Transaction.TransactionStatus;
import com.banking.transaction.entity.Transaction.TransactionType;
import com.banking.transaction.service.LoggingClientService;
import com.banking.transaction.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionService transactionService;

    @MockBean
    private LoggingClientService loggingClientService;

    @Autowired
    private ObjectMapper objectMapper;

    private TransactionResponseDto responseDto;
    private DepositRequestDto depositRequest;
    private WithdrawalRequestDto withdrawalRequest;
    private TransferRequestDto transferRequest;

    @BeforeEach
    void setUp() {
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
    @WithMockUser
    void deposit_Success() throws Exception {
        // Given
        when(transactionService.deposit(any(DepositRequestDto.class))).thenReturn(responseDto);

        // When & Then
        mockMvc.perform(post("/api/transactions/deposit")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(depositRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.referenceNumber").value("TXN-123456"))
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.transactionType").value("DEPOSIT"))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        verify(transactionService).deposit(any(DepositRequestDto.class));
    }

    @Test
    @WithMockUser
    void withdraw_Success() throws Exception {
        // Given
        when(transactionService.withdraw(any(WithdrawalRequestDto.class))).thenReturn(responseDto);

        // When & Then
        mockMvc.perform(post("/api/transactions/withdraw")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(withdrawalRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.referenceNumber").value("TXN-123456"))
                .andExpect(jsonPath("$.amount").value(100.00));

        verify(transactionService).withdraw(any(WithdrawalRequestDto.class));
    }

    @Test
    @WithMockUser
    void transfer_Success() throws Exception {
        // Given
        when(transactionService.transfer(any(TransferRequestDto.class))).thenReturn(responseDto);

        // When & Then
        mockMvc.perform(post("/api/transactions/transfer")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transferRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.referenceNumber").value("TXN-123456"))
                .andExpect(jsonPath("$.amount").value(100.00));

        verify(transactionService).transfer(any(TransferRequestDto.class));
    }

    @Test
    @WithMockUser
    void getTransactionById_Success() throws Exception {
        // Given
        when(transactionService.getTransactionById(1L)).thenReturn(responseDto);

        // When & Then
        mockMvc.perform(get("/api/transactions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.referenceNumber").value("TXN-123456"))
                .andExpect(jsonPath("$.amount").value(100.00));

        verify(transactionService).getTransactionById(1L);
    }

    @Test
    @WithMockUser
    void getTransactionsByAccountId_Success() throws Exception {
        // Given
        Page<TransactionResponseDto> page = new PageImpl<>(Arrays.asList(responseDto), PageRequest.of(0, 10), 1);
        when(transactionService.getTransactionsByAccountId(eq(1L), any())).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/transactions/account/1")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].referenceNumber").value("TXN-123456"));

        verify(transactionService).getTransactionsByAccountId(eq(1L), any());
    }

    @Test
    @WithMockUser
    void deposit_InvalidInput() throws Exception {
        // Given - empty request body
        DepositRequestDto invalidRequest = new DepositRequestDto();

        // When & Then
        mockMvc.perform(post("/api/transactions/deposit")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(transactionService, never()).deposit(any());
    }

    @Test
    @WithMockUser
    void withdraw_InvalidInput() throws Exception {
        // Given - negative amount
        WithdrawalRequestDto invalidRequest = new WithdrawalRequestDto();
        invalidRequest.setAccountId(1L);
        invalidRequest.setAmount(BigDecimal.valueOf(-50.00));

        // When & Then
        mockMvc.perform(post("/api/transactions/withdraw")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(transactionService, never()).withdraw(any());
    }
}
