package com.banking.logging.controller;

import com.banking.logging.dto.LogEntryRequestDto;
import com.banking.logging.dto.LogEntryResponseDto;
import com.banking.logging.dto.LogStatsDto;
import com.banking.logging.entity.LogEntry;
import com.banking.logging.service.LogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Logging Management", description = "Centralized logging management APIs")
public class LogController {

    private final LogService logService;

    @PostMapping
    @Operation(summary = "Submit log entry", description = "Submit a new log entry to the logging service")
    @ApiResponse(responseCode = "201", description = "Log entry created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid log entry data")
    public ResponseEntity<LogEntryResponseDto> submitLog(@Valid @RequestBody LogEntryRequestDto logRequest) {
        log.debug("Received log entry from service: {}", logRequest.getServiceName());
        LogEntryResponseDto savedLog = logService.saveLog(logRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedLog);
    }

    @PostMapping("/async")
    @Operation(summary = "Submit log entry asynchronously", description = "Submit a log entry for async processing")
    @ApiResponse(responseCode = "202", description = "Log entry accepted for processing")
    public ResponseEntity<String> submitLogAsync(@Valid @RequestBody LogEntryRequestDto logRequest) {
        log.debug("Received async log entry from service: {}", logRequest.getServiceName());
        logService.saveLogAsync(logRequest);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Log entry accepted for processing");
    }

    @GetMapping
    @Operation(summary = "Get all logs", description = "Retrieve all logs with pagination")
    @ApiResponse(responseCode = "200", description = "Logs retrieved successfully")
    public ResponseEntity<Page<LogEntryResponseDto>> getAllLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LogEntryResponseDto> logs = logService.getAllLogs(pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/service/{serviceName}")
    @Operation(summary = "Get logs by service", description = "Retrieve logs for a specific service")
    @ApiResponse(responseCode = "200", description = "Service logs retrieved successfully")
    public ResponseEntity<Page<LogEntryResponseDto>> getLogsByService(
            @PathVariable String serviceName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LogEntryResponseDto> logs = logService.getLogsByService(serviceName, pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get logs by user", description = "Retrieve logs for a specific user")
    @ApiResponse(responseCode = "200", description = "User logs retrieved successfully")
    public ResponseEntity<Page<LogEntryResponseDto>> getLogsByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LogEntryResponseDto> logs = logService.getLogsByUser(userId, pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/correlation/{correlationId}")
    @Operation(summary = "Get logs by correlation ID", description = "Retrieve all logs for a specific correlation ID")
    @ApiResponse(responseCode = "200", description = "Correlated logs retrieved successfully")
    public ResponseEntity<List<LogEntryResponseDto>> getLogsByCorrelationId(@PathVariable String correlationId) {
        List<LogEntryResponseDto> logs = logService.getLogsByCorrelationId(correlationId);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/level/{logLevel}")
    @Operation(summary = "Get logs by level", description = "Retrieve logs by log level")
    @ApiResponse(responseCode = "200", description = "Logs by level retrieved successfully")
    public ResponseEntity<Page<LogEntryResponseDto>> getLogsByLevel(
            @PathVariable LogEntry.LogLevel logLevel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LogEntryResponseDto> logs = logService.getLogsByLevel(logLevel, pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/errors")
    @Operation(summary = "Get recent error logs", description = "Retrieve recent error and fatal logs")
    @ApiResponse(responseCode = "200", description = "Error logs retrieved successfully")
    public ResponseEntity<Page<LogEntryResponseDto>> getRecentErrorLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LogEntryResponseDto> logs = logService.getRecentErrorLogs(pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/search")
    @Operation(summary = "Search logs", description = "Search logs by message content")
    @ApiResponse(responseCode = "200", description = "Search results retrieved successfully")
    public ResponseEntity<Page<LogEntryResponseDto>> searchLogs(
            @RequestParam String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LogEntryResponseDto> logs = logService.searchLogs(searchTerm, pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/timerange")
    @Operation(summary = "Get logs by time range", description = "Retrieve logs within a specific time range")
    @ApiResponse(responseCode = "200", description = "Logs in time range retrieved successfully")
    public ResponseEntity<Page<LogEntryResponseDto>> getLogsByTimeRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LogEntryResponseDto> logs = logService.getLogsByTimeRange(start, end, pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/stats")
    @Operation(summary = "Get log statistics", description = "Retrieve overall log statistics")
    @ApiResponse(responseCode = "200", description = "Log statistics retrieved successfully")
    public ResponseEntity<LogStatsDto> getLogStatistics() {
        LogStatsDto stats = logService.getLogStatistics();
        return ResponseEntity.ok(stats);
    }

    @DeleteMapping("/cleanup")
    @Operation(summary = "Cleanup old logs", description = "Delete logs older than specified days (Admin only)")
    @ApiResponse(responseCode = "200", description = "Log cleanup completed")
    public ResponseEntity<String> cleanupOldLogs(@RequestParam(defaultValue = "30") int daysToKeep) {
        log.info("Starting log cleanup, keeping {} days", daysToKeep);
        logService.cleanupOldLogs(daysToKeep);
        return ResponseEntity.ok("Log cleanup completed");
    }

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Simple health check endpoint")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Logging Service is running!");
    }
}
