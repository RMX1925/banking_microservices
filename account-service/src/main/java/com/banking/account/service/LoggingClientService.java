package com.banking.account.service;

import com.banking.account.client.LoggingClient;
import com.banking.account.dto.logging.LogEntryRequestDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoggingClientService {

    private final LoggingClient loggingClient;

    public void logInfo(String message, String userId, String correlationId) {
        sendLog(LogEntryRequestDto.LogLevel.INFO, message, userId, correlationId);
    }

    public void logError(String message, String userId, String correlationId) {
        sendLog(LogEntryRequestDto.LogLevel.ERROR, message, userId, correlationId);
    }

    public void logWarn(String message, String userId, String correlationId) {
        sendLog(LogEntryRequestDto.LogLevel.WARN, message, userId, correlationId);
    }

    public void logDebug(String message, String userId, String correlationId) {
        sendLog(LogEntryRequestDto.LogLevel.DEBUG, message, userId, correlationId);
    }

    private void sendLog(LogEntryRequestDto.LogLevel level, String message, String userId, String correlationId) {
        try {
            Long userIdLong = null;
            if (userId != null && !userId.equals("system") && !userId.equals("test-user")) {
                try {
                    userIdLong = Long.valueOf(userId);
                } catch (NumberFormatException e) {
                    // If userId is not a number, leave it null
                }
            }
            
            LogEntryRequestDto logEntry = LogEntryRequestDto.builder()
                    .logLevel(level)
                    .serviceName("account-service")
                    .message(message)
                    .userId(userIdLong)
                    .correlationId(correlationId)
                    .timestamp(LocalDateTime.now())
                    .build();

            loggingClient.logEventAsync(logEntry);
        } catch (Exception e) {
            log.warn("Failed to send log to logging service: {}", e.getMessage());
        }
    }
}
