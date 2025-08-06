package com.banking.transaction.dto.logging;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogEntryRequestDto {
    private String correlationId;
    private String serviceName;
    private LogLevel logLevel;
    private String message;
    private Long userId;
    private LocalDateTime timestamp;

    public enum LogLevel {
        TRACE, DEBUG, INFO, WARN, ERROR, FATAL
    }
}
