package com.banking.logging.dto;

import com.banking.logging.entity.LogEntry;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LogEntryRequestDto {

    private String correlationId;

    @NotBlank(message = "Service name is required")
    private String serviceName;

    @NotNull(message = "Log level is required")
    private LogEntry.LogLevel logLevel;

    private String loggerName;

    @NotBlank(message = "Message is required")
    private String message;

    private String exceptionTrace;

    private Long userId;

    private String sessionId;

    private String requestUri;

    private String ipAddress;

    @NotNull(message = "Timestamp is required")
    private LocalDateTime timestamp;
}
