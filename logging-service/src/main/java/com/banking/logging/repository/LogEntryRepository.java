package com.banking.logging.repository;

import com.banking.logging.entity.LogEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LogEntryRepository extends JpaRepository<LogEntry, Long> {

    // Find logs by service name
    Page<LogEntry> findByServiceNameOrderByTimestampDesc(String serviceName, Pageable pageable);

    // Find logs by user ID
    Page<LogEntry> findByUserIdOrderByTimestampDesc(Long userId, Pageable pageable);

    // Find logs by correlation ID
    List<LogEntry> findByCorrelationIdOrderByTimestampAsc(String correlationId);

    // Find logs by log level
    Page<LogEntry> findByLogLevelOrderByTimestampDesc(LogEntry.LogLevel logLevel, Pageable pageable);

    // Find logs by service and level
    Page<LogEntry> findByServiceNameAndLogLevelOrderByTimestampDesc(
            String serviceName, LogEntry.LogLevel logLevel, Pageable pageable);

    // Find logs by time range
    Page<LogEntry> findByTimestampBetweenOrderByTimestampDesc(
            LocalDateTime start, LocalDateTime end, Pageable pageable);

    // Find recent error logs
    @Query("SELECT l FROM LogEntry l WHERE l.logLevel IN ('ERROR', 'FATAL') ORDER BY l.timestamp DESC")
    Page<LogEntry> findRecentErrorLogs(Pageable pageable);

    // Search logs by message content
    @Query("SELECT l FROM LogEntry l WHERE LOWER(l.message) LIKE LOWER(CONCAT('%', :searchTerm, '%')) ORDER BY l.timestamp DESC")
    Page<LogEntry> searchByMessage(@Param("searchTerm") String searchTerm, Pageable pageable);

    // Count logs by level
    @Query("SELECT l.logLevel, COUNT(l) FROM LogEntry l GROUP BY l.logLevel")
    List<Object[]> countLogsByLevel();

    // Count logs by service
    @Query("SELECT l.serviceName, COUNT(l) FROM LogEntry l GROUP BY l.serviceName")
    List<Object[]> countLogsByService();

    // Count logs in time range
    long countByTimestampBetween(LocalDateTime start, LocalDateTime end);

    // Delete old logs (for cleanup)
    void deleteByTimestampBefore(LocalDateTime cutoffDate);
}
