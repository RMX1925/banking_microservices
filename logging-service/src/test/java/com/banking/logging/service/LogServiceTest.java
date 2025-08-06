package com.banking.logging.service;

import com.banking.logging.dto.LogEntryRequestDto;
import com.banking.logging.dto.LogEntryResponseDto;
import com.banking.logging.entity.LogEntry;
import com.banking.logging.mapper.LogEntryMapper;
import com.banking.logging.repository.LogEntryRepository;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LogServiceTest {

    @Mock
    private LogEntryRepository logEntryRepository;

    @Mock
    private LogEntryMapper logEntryMapper;

    @InjectMocks
    private LogService logService;

    private LogEntryRequestDto requestDto;
    private LogEntry logEntry;
    private LogEntryResponseDto responseDto;

    @BeforeEach
    void setUp() {
        requestDto = LogEntryRequestDto.builder()
                .serviceName("test-service")
                .logLevel(LogEntry.LogLevel.INFO)
                .message("Test message")
                .correlationId("test-123")
                .build();

        logEntry = new LogEntry();
        logEntry.setId(1L);
        logEntry.setServiceName("test-service");
        logEntry.setLogLevel(LogEntry.LogLevel.INFO);
        logEntry.setMessage("Test message");
        logEntry.setTimestamp(LocalDateTime.now());

        responseDto = LogEntryResponseDto.builder()
                .id(1L)
                .serviceName("test-service")
                .logLevel(LogEntry.LogLevel.INFO)
                .message("Test message")
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Test
    void saveLog_Success() {
        // Given
        when(logEntryMapper.toEntity(requestDto)).thenReturn(logEntry);
        when(logEntryRepository.save(logEntry)).thenReturn(logEntry);
        when(logEntryMapper.toResponseDto(logEntry)).thenReturn(responseDto);

        // When
        LogEntryResponseDto result = logService.saveLog(requestDto);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getServiceName()).isEqualTo("test-service");
        assertThat(result.getMessage()).isEqualTo("Test message");

        verify(logEntryMapper).toEntity(requestDto);
        verify(logEntryRepository).save(logEntry);
        verify(logEntryMapper).toResponseDto(logEntry);
    }

    @Test
    void saveLogAsync_Success() {
        // Given
        when(logEntryMapper.toEntity(requestDto)).thenReturn(logEntry);
        when(logEntryRepository.save(logEntry)).thenReturn(logEntry);

        // When
        logService.saveLogAsync(requestDto);

        // Then
        verify(logEntryMapper).toEntity(requestDto);
        verify(logEntryRepository).save(logEntry);
    }

    @Test
    void getAllLogs_Success() {
        // Given
        List<LogEntry> logEntries = Arrays.asList(logEntry);
        Page<LogEntry> logPage = new PageImpl<>(logEntries, PageRequest.of(0, 10), 1);

        when(logEntryRepository.findAll(any(Pageable.class))).thenReturn(logPage);
        when(logEntryMapper.toResponseDto(logEntry)).thenReturn(responseDto);

        // When
        Page<LogEntryResponseDto> result = logService.getAllLogs(PageRequest.of(0, 10));

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(1L);

        verify(logEntryRepository).findAll(any(Pageable.class));
        verify(logEntryMapper).toResponseDto(logEntry);
    }
}
