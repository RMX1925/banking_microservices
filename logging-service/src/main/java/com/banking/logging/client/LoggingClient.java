package com.banking.logging.client;

import com.banking.logging.dto.LogEntryRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "logging-service", fallback = LoggingClientFallback.class)
public interface LoggingClient {

    @PostMapping("/api/logs")
    void logEvent(@RequestBody LogEntryRequestDto logEntry);

    @PostMapping("/api/logs/async")
    void logEventAsync(@RequestBody LogEntryRequestDto logEntry);
}
