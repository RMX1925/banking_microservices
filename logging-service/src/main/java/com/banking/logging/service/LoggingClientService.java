package com.banking.logging.service;

import com.banking.logging.client.LoggingClient;
import com.banking.logging.dto.LogEntryRequestDto;
import com.banking.logging.entity.LogEntry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoggingClientService {

    private final LoggingClient loggingClient;

    public void logInfo(String serviceName, String message, String userId, String correlationId) {
        sendLog(LogEntry.LogLevel.INFO, serviceName, message, userId, correlationId);
    }

    public void logError(String serviceName, String message, String userId, String correlationId) {
        sendLog(LogEntry.LogLevel.ERROR, serviceName, message, userId, correlationId);
    }

    public void logWarn(String serviceName, String message, String userId, String correlationId) {
        sendLog(LogEntry.LogLevel.WARN, serviceName, message, userId, correlationId);
    }

    public void logDebug(String serviceName, String message, String userId, String correlationId) {
        sendLog(LogEntry.LogLevel.DEBUG, serviceName, message, userId, correlationId);
    }

    private void sendLog(LogEntry.LogLevel level, String serviceName, String message, String userId, String correlationId) {
        try {
            LogEntryRequestDto logEntry = LogEntryRequestDto.builder()
                    .logLevel(level)
                    .serviceName(serviceName)
                    .message(message)
                    .userId(userId != null ? Long.valueOf(userId) : null)
                    .correlationId(correlationId)
                    .timestamp(LocalDateTime.now())
                    .build();

            loggingClient.logEventAsync(logEntry);
        } catch (Exception e) {
            log.warn("Failed to send log to logging service: {}", e.getMessage());
        }
    }
}
