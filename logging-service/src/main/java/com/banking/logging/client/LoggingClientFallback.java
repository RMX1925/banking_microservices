package com.banking.logging.client;

import com.banking.logging.dto.LogEntryRequestDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class LoggingClientFallback implements LoggingClient {

    @Override
    public void logEvent(LogEntryRequestDto logEntry) {
        log.warn("Logging service is unavailable. Log entry: {} - {}", 
                logEntry.getLogLevel(), logEntry.getMessage());
    }

    @Override
    public void logEventAsync(LogEntryRequestDto logEntry) {
        log.warn("Logging service is unavailable (async). Log entry: {} - {}", 
                logEntry.getLogLevel(), logEntry.getMessage());
    }
}
