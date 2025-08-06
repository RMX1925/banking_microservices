# 📋 Logging Service - Banking Microservice

## Overview

A centralized logging microservice for the banking platform that aggregates, stores, and provides search capabilities for all system logs.

## Service Details

- **Port**: 8084
- **Service Name**: logging-service
- **Database**: H2 + File Storage for logs
- **Purpose**: Centralized log management, search, and analysis

## Why Logging Service is Essential for Banking

### Regulatory Compliance

- **Audit Trails** - Complete record of all user and system actions
- **Data Retention** - Meet regulatory requirements for log retention
- **Compliance Reporting** - Generate compliance reports from logs
- **Tamper-proof** - Immutable log storage for legal protection

### Security & Fraud Detection

- **Security Events** - Track login attempts, failed authentications
- **Suspicious Activities** - Log unusual transaction patterns
- **System Intrusions** - Track unauthorized access attempts
- **Fraud Patterns** - Analyze logs for fraudulent activities

### Operational Excellence

- **Performance Monitoring** - Track response times and bottlenecks
- **Error Tracking** - Centralized error analysis and alerting
- **System Health** - Monitor service availability and performance
- **Troubleshooting** - Fast issue resolution with correlated logs

## Core Features

### 1. Log Collection & Aggregation

```yaml
Features:
  - Collect logs from all microservices
  - Structured logging with JSON format
  - Correlation IDs for request tracing
  - Real-time log streaming
  - Batch log processing
```

### 2. Log Storage & Management

```yaml
Features:
  - Efficient log storage (time-series optimized)
  - Log compression and archival
  - Configurable retention policies
  - Log rotation and cleanup
  - Backup and disaster recovery
```

### 3. Log Search & Analysis

```yaml
Features:
  - Full-text search across all logs
  - Advanced filtering and queries
  - Real-time log monitoring
  - Log aggregation and statistics
  - Custom dashboard creation
```

### 4. Alerting & Notifications

```yaml
Features:
  - Real-time error alerts
  - Threshold-based notifications
  - Custom alert rules
  - Integration with notification systems
  - Escalation policies
```

## Technical Implementation

### Dependencies

```xml
<dependencies>
    <!-- Spring Boot Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <!-- Spring Data JPA -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>

    <!-- Elasticsearch for log search -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-elasticsearch</artifactId>
    </dependency>

    <!-- Logback for structured logging -->
    <dependency>
        <groupId>net.logstash.logback</groupId>
        <artifactId>logstash-logback-encoder</artifactId>
    </dependency>

    <!-- Service Discovery -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
    </dependency>
</dependencies>
```

### Database Schema

```sql
-- Log entries table
CREATE TABLE log_entries (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    correlation_id VARCHAR(100),
    service_name VARCHAR(50) NOT NULL,
    log_level VARCHAR(10) NOT NULL,
    logger_name VARCHAR(255),
    message TEXT NOT NULL,
    exception_trace TEXT,
    user_id BIGINT,
    session_id VARCHAR(100),
    request_uri VARCHAR(500),
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    timestamp TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_correlation_id (correlation_id),
    INDEX idx_service_timestamp (service_name, timestamp),
    INDEX idx_user_timestamp (user_id, timestamp),
    INDEX idx_log_level (log_level)
);

-- Log retention policies
CREATE TABLE log_retention_policies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    service_name VARCHAR(50),
    log_level VARCHAR(10),
    retention_days INT NOT NULL,
    archive_enabled BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Log alert rules
CREATE TABLE log_alert_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    rule_name VARCHAR(100) NOT NULL,
    service_name VARCHAR(50),
    log_level VARCHAR(10),
    message_pattern VARCHAR(500),
    threshold_count INT,
    time_window_minutes INT,
    enabled BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Core Entities

#### LogEntry Entity

```java
@Entity
@Table(name = "log_entries")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "correlation_id")
    private String correlationId;

    @Column(name = "service_name", nullable = false)
    private String serviceName;

    @Enumerated(EnumType.STRING)
    @Column(name = "log_level", nullable = false)
    private LogLevel logLevel;

    @Column(name = "logger_name")
    private String loggerName;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "exception_trace", columnDefinition = "TEXT")
    private String exceptionTrace;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "request_uri")
    private String requestUri;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum LogLevel {
        TRACE, DEBUG, INFO, WARN, ERROR, FATAL
    }
}
```

### API Endpoints

```yaml
# Log Management
POST /api/logs - Submit log entry
GET /api/logs - Search and retrieve logs
GET /api/logs/{id} - Get specific log entry
GET /api/logs/user/{userId} - Get logs for specific user
GET /api/logs/service/{serviceName} - Get logs for specific service

# Log Analysis
GET /api/logs/search - Advanced log search with filters
GET /api/logs/stats - Log statistics and metrics
GET /api/logs/errors - Recent error logs
GET /api/logs/performance - Performance metrics from logs

# Log Management
DELETE /api/logs/cleanup - Clean up old logs (admin only)
GET /api/logs/retention - Get retention policies
PUT /api/logs/retention - Update retention policies

# Alerting
GET /api/logs/alerts - Get alert rules
POST /api/logs/alerts - Create alert rule
PUT /api/logs/alerts/{id} - Update alert rule
DELETE /api/logs/alerts/{id} - Delete alert rule
```

### Log Search Controller

```java
@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class LogController {

    private final LogService logService;

    @PostMapping
    public ResponseEntity<LogEntryResponseDto> submitLog(
            @RequestBody LogEntryRequestDto logRequest) {
        LogEntryResponseDto log = logService.saveLog(logRequest);
        return ResponseEntity.ok(log);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<LogEntryResponseDto>> searchLogs(
            @RequestParam(required = false) String serviceName,
            @RequestParam(required = false) String logLevel,
            @RequestParam(required = false) String message,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String correlationId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            Pageable pageable) {

        LogSearchCriteria criteria = LogSearchCriteria.builder()
            .serviceName(serviceName)
            .logLevel(logLevel)
            .message(message)
            .userId(userId)
            .correlationId(correlationId)
            .from(from)
            .to(to)
            .build();

        Page<LogEntryResponseDto> logs = logService.searchLogs(criteria, pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/stats")
    public ResponseEntity<LogStatsDto> getLogStatistics(
            @RequestParam(required = false) String serviceName,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {

        LogStatsDto stats = logService.getLogStatistics(serviceName, from, to);
        return ResponseEntity.ok(stats);
    }
}
```

## Integration with Existing Services

### 1. Add Correlation ID to All Services

```java
// Add to each service's filter
@Component
public class CorrelationIdFilter implements Filter {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String CORRELATION_ID_MDC_KEY = "correlationId";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                        FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String correlationId = httpRequest.getHeader(CORRELATION_ID_HEADER);

        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }

        MDC.put(CORRELATION_ID_MDC_KEY, correlationId);

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.clear();
        }
    }
}
```

### 2. Enhanced Logging Configuration

```xml
<!-- logback-spring.xml for each service -->
<configuration>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder class="net.logstash.logback.encoder.LoggingEventCompositeJsonEncoder">
            <providers>
                <timestamp/>
                <logLevel/>
                <loggerName/>
                <mdc/>
                <message/>
                <stackTrace/>
                <pattern>
                    <pattern>
                        {
                            "service": "user-service",
                            "correlationId": "%X{correlationId:-}",
                            "userId": "%X{userId:-}",
                            "sessionId": "%X{sessionId:-}",
                            "requestUri": "%X{requestUri:-}",
                            "ipAddress": "%X{ipAddress:-}"
                        }
                    </pattern>
                </pattern>
            </providers>
        </encoder>
    </appender>

    <!-- File appender for log shipping -->
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>../logs/user.log</file>
        <encoder class="net.logstash.logback.encoder.LoggingEventCompositeJsonEncoder">
            <!-- Same configuration as CONSOLE -->
        </encoder>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>../logs/user.%d{yyyy-MM-dd}.log</fileNamePattern>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
    </appender>

    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="FILE"/>
    </root>
</configuration>
```

### 3. Log Shipping Client

```java
@Component
@RequiredArgsConstructor
public class LogShippingService {

    private final LoggingServiceClient loggingServiceClient;

    @EventListener
    @Async
    public void handleLogEvent(LogEvent event) {
        LogEntryRequestDto logEntry = LogEntryRequestDto.builder()
            .correlationId(event.getCorrelationId())
            .serviceName(event.getServiceName())
            .logLevel(event.getLogLevel())
            .loggerName(event.getLoggerName())
            .message(event.getMessage())
            .exceptionTrace(event.getExceptionTrace())
            .userId(event.getUserId())
            .sessionId(event.getSessionId())
            .requestUri(event.getRequestUri())
            .ipAddress(event.getIpAddress())
            .userAgent(event.getUserAgent())
            .timestamp(event.getTimestamp())
            .build();

        try {
            loggingServiceClient.submitLog(logEntry);
        } catch (Exception e) {
            // Fallback to local logging if logging service is down
            log.error("Failed to ship log to logging service", e);
        }
    }
}
```

## Benefits for Banking System

### 1. Compliance & Audit

- **Complete audit trail** of all system activities
- **Regulatory reporting** capabilities
- **Tamper-proof logging** for legal requirements
- **Data retention** compliance

### 2. Security & Fraud Detection

- **Real-time monitoring** of suspicious activities
- **Failed login tracking** and alerting
- **Transaction pattern analysis**
- **Security incident response**

### 3. Operational Excellence

- **Faster troubleshooting** with correlated logs
- **Performance monitoring** and optimization
- **Proactive error detection** and alerting
- **System health monitoring**

### 4. Business Intelligence

- **User behavior analysis** from access logs
- **System usage patterns**
- **Performance metrics** for business decisions
- **Capacity planning** data

## Implementation Priority

This logging service should be **HIGH PRIORITY** because:

1. **Foundation Service** - All other services benefit from it
2. **Compliance Critical** - Essential for banking regulations
3. **Security Essential** - Required for fraud detection
4. **Low Risk** - Doesn't change existing business logic
5. **High Value** - Immediate operational benefits

## Next Steps

1. **Create logging-service module** (Week 1)
2. **Implement basic log collection** (Week 1-2)
3. **Add correlation IDs to existing services** (Week 2)
4. **Implement log search and analysis** (Week 3)
5. **Add alerting and dashboards** (Week 4)

Would you like me to start implementing this logging service? It's definitely the best choice for your banking platform!
