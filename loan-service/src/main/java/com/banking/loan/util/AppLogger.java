package com.banking.loan.util;

import com.banking.loan.client.LoggingClient;
import com.banking.loan.dto.logging.LogEntryRequestDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AppLogger {
    
    private final LoggingClient loggingClient;
    private static final String SERVICE_NAME = "loan-service";

    public void info(String message, String className, String methodName) {
        log.info(message);
        sendToLoggingService("INFO", message, className, methodName);
    }

    public void debug(String message, String className, String methodName) {
        log.debug(message);
        sendToLoggingService("DEBUG", message, className, methodName);
    }

    public void warn(String message, String className, String methodName) {
        log.warn(message);
        sendToLoggingService("WARN", message, className, methodName);
    }

    public void error(String message, String className, String methodName) {
        log.error(message);
        sendToLoggingService("ERROR", message, className, methodName);
    }

    private void sendToLoggingService(String level, String message, String className, String methodName) {
        try {
            LogEntryRequestDto logEntry = new LogEntryRequestDto(
                SERVICE_NAME, level, message, className, methodName
            );
            loggingClient.logMessage(logEntry);
        } catch (Exception e) {
            log.warn("Failed to send log to central logging service: {}", e.getMessage());
        }
    }
}
