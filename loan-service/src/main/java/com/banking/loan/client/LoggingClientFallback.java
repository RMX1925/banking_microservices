package com.banking.loan.client;

import com.banking.loan.dto.logging.LogEntryRequestDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LoggingClientFallback implements LoggingClient {
    
    @Override
    public void logMessage(LogEntryRequestDto logEntry) {
        log.warn("Logging service unavailable. Message: {}", logEntry.getMessage());
    }
}
