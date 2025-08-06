package com.banking.logging.controller;

import com.banking.logging.dto.LogEntryRequestDto;
import com.banking.logging.dto.LogEntryResponseDto;
import com.banking.logging.entity.LogEntry;
import com.banking.logging.service.LogService;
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

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class LogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LogService logService;

    @Autowired
    private ObjectMapper objectMapper;

    private LogEntryRequestDto requestDto;
    private LogEntryResponseDto responseDto;

    @BeforeEach
    void setUp() {
        requestDto = LogEntryRequestDto.builder()
                .serviceName("test-service")
                .logLevel(LogEntry.LogLevel.INFO)
                .message("Test message")
                .correlationId("test-123")
                .timestamp(LocalDateTime.now())
                .build();

        responseDto = LogEntryResponseDto.builder()
                .id(1L)
                .serviceName("test-service")
                .logLevel(LogEntry.LogLevel.INFO)
                .message("Test message")
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Test
    @WithMockUser
    void submitLog_Success() throws Exception {
        // Given
        when(logService.saveLog(any(LogEntryRequestDto.class))).thenReturn(responseDto);

        // When & Then
        mockMvc.perform(post("/api/logs")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.serviceName").value("test-service"))
                .andExpect(jsonPath("$.message").value("Test message"))
                .andExpect(jsonPath("$.logLevel").value("INFO"));

        verify(logService).saveLog(any(LogEntryRequestDto.class));
    }

    @Test
    @WithMockUser
    void submitLogAsync_Success() throws Exception {
        // Given
        doNothing().when(logService).saveLogAsync(any(LogEntryRequestDto.class));

        // When & Then
        mockMvc.perform(post("/api/logs/async")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isAccepted())
                .andExpect(content().string("Log entry accepted for processing"));

        verify(logService).saveLogAsync(any(LogEntryRequestDto.class));
    }

    @Test
    @WithMockUser
    void getAllLogs_Success() throws Exception {
        // Given
        Page<LogEntryResponseDto> page = new PageImpl<>(Arrays.asList(responseDto), PageRequest.of(0, 10), 1);
        when(logService.getAllLogs(any())).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/logs")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].serviceName").value("test-service"));

        verify(logService).getAllLogs(any());
    }

    @Test
    @WithMockUser
    void submitLog_InvalidInput() throws Exception {
        // Given - empty request body
        LogEntryRequestDto invalidRequest = new LogEntryRequestDto();

        // When & Then
        mockMvc.perform(post("/api/logs")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(logService, never()).saveLog(any());
    }
}
