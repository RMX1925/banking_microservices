package com.banking.account.controller;

import com.banking.account.service.LoggingClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class LoggingTestController {

    private final LoggingClientService loggingClientService;

    @PostMapping("/log")
    public ResponseEntity<String> testLogging(@RequestParam String message) {
        String correlationId = UUID.randomUUID().toString();
        
        try {
            loggingClientService.logInfo(message, "test-user", correlationId);
            return ResponseEntity.ok("Log sent successfully with correlation ID: " + correlationId);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Failed to send log: " + e.getMessage());
        }
    }
}
