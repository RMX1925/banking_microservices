package com.banking.logging.service;

import com.banking.logging.dto.LogEntryRequestDto;
import com.banking.logging.dto.LogEntryResponseDto;
import com.banking.logging.dto.LogStatsDto;
import com.banking.logging.entity.LogEntry;
import com.banking.logging.mapper.LogEntryMapper;
import com.banking.logging.repository.LogEntryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LogService {

    private final LogEntryRepository logEntryRepository;
    private final LogEntryMapper logEntryMapper;

    /**
     * Save a log entry asynchronously
     */
    @Async
    @Transactional
    public void saveLogAsync(LogEntryRequestDto logRequestDto) {
        try {
            LogEntry logEntry = logEntryMapper.toEntity(logRequestDto);
            logEntryRepository.save(logEntry);
        } catch (Exception e) {
            log.error("Failed to save log entry: {}", e.getMessage(), e);
        }
    }

    /**
     * Save a log entry synchronously
     */
    @Transactional
    public LogEntryResponseDto saveLog(LogEntryRequestDto logRequestDto) {
        LogEntry logEntry = logEntryMapper.toEntity(logRequestDto);
        LogEntry savedLog = logEntryRepository.save(logEntry);
        return logEntryMapper.toResponseDto(savedLog);
    }

    /**
     * Get all logs with pagination
     */
    @Transactional(readOnly = true)
    public Page<LogEntryResponseDto> getAllLogs(Pageable pageable) {
        return logEntryRepository.findAll(pageable)
                .map(logEntryMapper::toResponseDto);
    }

    /**
     * Get logs by service name
     */
    @Transactional(readOnly = true)
    public Page<LogEntryResponseDto> getLogsByService(String serviceName, Pageable pageable) {
        return logEntryRepository.findByServiceNameOrderByTimestampDesc(serviceName, pageable)
                .map(logEntryMapper::toResponseDto);
    }

    /**
     * Get logs by user ID
     */
    @Transactional(readOnly = true)
    public Page<LogEntryResponseDto> getLogsByUser(Long userId, Pageable pageable) {
        return logEntryRepository.findByUserIdOrderByTimestampDesc(userId, pageable)
                .map(logEntryMapper::toResponseDto);
    }

    /**
     * Get logs by correlation ID
     */
    @Transactional(readOnly = true)
    public List<LogEntryResponseDto> getLogsByCorrelationId(String correlationId) {
        return logEntryRepository.findByCorrelationIdOrderByTimestampAsc(correlationId)
                .stream()
                .map(logEntryMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * Get logs by log level
     */
    @Transactional(readOnly = true)
    public Page<LogEntryResponseDto> getLogsByLevel(LogEntry.LogLevel logLevel, Pageable pageable) {
        return logEntryRepository.findByLogLevelOrderByTimestampDesc(logLevel, pageable)
                .map(logEntryMapper::toResponseDto);
    }

    /**
     * Get recent error logs
     */
    @Transactional(readOnly = true)
    public Page<LogEntryResponseDto> getRecentErrorLogs(Pageable pageable) {
        return logEntryRepository.findRecentErrorLogs(pageable)
                .map(logEntryMapper::toResponseDto);
    }

    /**
     * Search logs by message content
     */
    @Transactional(readOnly = true)
    public Page<LogEntryResponseDto> searchLogs(String searchTerm, Pageable pageable) {
        return logEntryRepository.searchByMessage(searchTerm, pageable)
                .map(logEntryMapper::toResponseDto);
    }

    /**
     * Get logs by time range
     */
    @Transactional(readOnly = true)
    public Page<LogEntryResponseDto> getLogsByTimeRange(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        return logEntryRepository.findByTimestampBetweenOrderByTimestampDesc(start, end, pageable)
                .map(logEntryMapper::toResponseDto);
    }

    /**
     * Get log statistics
     */
    @Transactional(readOnly = true)
    public LogStatsDto getLogStatistics() {
        // Count by level
        List<Object[]> levelCounts = logEntryRepository.countLogsByLevel();
        Map<String, Long> logsByLevel = new HashMap<>();
        long errorCount = 0;
        long warningCount = 0;

        for (Object[] result : levelCounts) {
            String level = result[0].toString();
            Long count = (Long) result[1];
            logsByLevel.put(level, count);

            if ("ERROR".equals(level) || "FATAL".equals(level)) {
                errorCount += count;
            } else if ("WARN".equals(level)) {
                warningCount += count;
            }
        }

        // Count by service
        List<Object[]> serviceCounts = logEntryRepository.countLogsByService();
        Map<String, Long> logsByService = new HashMap<>();
        for (Object[] result : serviceCounts) {
            String service = (String) result[0];
            Long count = (Long) result[1];
            logsByService.put(service, count);
        }

        // Total count
        long totalLogs = logEntryRepository.count();

        return LogStatsDto.builder()
                .totalLogs(totalLogs)
                .logsByLevel(logsByLevel)
                .logsByService(logsByService)
                .errorCount(errorCount)
                .warningCount(warningCount)
                .timeRange("All time")
                .build();
    }

    /**
     * Clean up old logs (admin function)
     */
    @Transactional
    public void cleanupOldLogs(int daysToKeep) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysToKeep);
        try {
            logEntryRepository.deleteByTimestampBefore(cutoffDate);
            log.info("Cleaned up logs older than {} days", daysToKeep);
        } catch (Exception e) {
            log.error("Failed to cleanup old logs: {}", e.getMessage(), e);
        }
    }
}
