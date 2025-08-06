package com.banking.logging.dto;

import com.banking.logging.entity.LogEntry;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LogEntryResponseDto {

    private Long id;
    private String correlationId;
    private String serviceName;
    private LogEntry.LogLevel logLevel;
    private String loggerName;
    private String message;
    private String exceptionTrace;
    private Long userId;
    private String sessionId;
    private String requestUri;
    private String ipAddress;
    private LocalDateTime timestamp;
    private LocalDateTime createdAt;
}
