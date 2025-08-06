package com.banking.loan.client;

import com.banking.loan.dto.logging.LogEntryRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "logging-service", fallback = LoggingClientFallback.class)
public interface LoggingClient {
    
    @PostMapping("/api/logs")
    void logMessage(@RequestBody LogEntryRequestDto logEntry);
}
