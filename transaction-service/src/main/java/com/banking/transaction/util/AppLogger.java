package com.banking.transaction.util;

import com.banking.transaction.client.LoggingClient;
import com.banking.transaction.dto.logging.LogEntryRequestDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Simple logging utility for the banking application with central logging
 * integration using FeignClient.
 * Easy to use - just call the static methods.
 * Now sends logs to both local files AND central logging service via
 * FeignClient.
 */
@Slf4j
@Component
public class AppLogger {

    @Value("${spring.application.name:transaction-service}")
    private String serviceName;

    @Value("${logging.service.enabled:true}")
    private boolean centralLoggingEnabled;

    @Autowired(required = false)
    private LoggingClient loggingClient;

    private static AppLogger instance;

    @PostConstruct
    public void init() {
        AppLogger.instance = this;
    }

    /**
     * Log when a method starts
     * Usage: AppLogger.methodStart("UserService", "createUser", "john.doe");
     */
    public static void methodStart(String serviceName, String methodName, Object... params) {
        String message = String.format("🚀 STARTING: %s.%s()", serviceName, methodName);

        if (params != null && params.length > 0) {
            String paramsStr = maskSensitiveData(params);
            message += " with params: " + paramsStr;
        }

        // Local logging (same as before)
        log.info(message);

        // Central logging (new)
        if (instance != null) {
            instance.sendToCentralLogging("INFO", message, "METHOD_START");
        }
    }

    /**
     * Log when a method completes successfully
     * Usage: AppLogger.methodSuccess("UserService", "createUser", 150, user);
     */
    public static void methodSuccess(String serviceName, String methodName, long timeMs, Object result) {
        String message = String.format("✅ SUCCESS: %s.%s() completed in %dms",
                serviceName, methodName, timeMs);

        if (result != null) {
            message += " - Result: " + maskSensitiveData(result);
        }

        // Local logging
        log.info(message);

        // Central logging
        if (instance != null) {
            instance.sendToCentralLogging("INFO", message, "METHOD_SUCCESS");
        }
    }

    /**
     * Log when a method fails
     * Usage: AppLogger.methodError("UserService", "createUser", 50, exception);
     */
    public static void methodError(String serviceName, String methodName, long timeMs, Exception error) {
        String message = String.format("❌ ERROR: %s.%s() failed after %dms - %s",
                serviceName, methodName, timeMs, error.getMessage());

        // Local logging
        log.error(message);

        // Central logging
        if (instance != null) {
            instance.sendToCentralLogging("ERROR", message, "METHOD_ERROR");
        }
    }

    /**
     * Simple info logging
     * Usage: AppLogger.info("User logged in successfully");
     */
    public static void info(String message) {
        // Local logging
        log.info("ℹ️  " + message);

        // Central logging
        if (instance != null) {
            instance.sendToCentralLogging("INFO", message, "GENERAL_INFO");
        }
    }

    /**
     * Simple warning logging
     * Usage: AppLogger.warn("Account balance is low");
     */
    public static void warn(String message) {
        // Local logging
        log.warn("⚠️  " + message);

        // Central logging
        if (instance != null) {
            instance.sendToCentralLogging("WARN", message, "WARNING");
        }
    }

    /**
     * Simple error logging
     * Usage: AppLogger.error("Database connection failed");
     */
    public static void error(String message) {
        // Local logging
        log.error("🚨 " + message);

        // Central logging
        if (instance != null) {
            instance.sendToCentralLogging("ERROR", message, "ERROR");
        }
    }

    /**
     * Log business events for banking
     * Usage: AppLogger.bankingEvent("USER_CREATED", "john.doe", "New user
     * registered");
     */
    public static void bankingEvent(String eventType, String userId, String description) {
        String message = String.format("🏦 BANKING_EVENT: %s | User: %s | %s",
                eventType, maskUserId(userId), description);

        // Local logging
        log.info(message);

        // Central logging
        if (instance != null) {
            instance.sendToCentralLogging("INFO", message, "BANKING_EVENT");
        }
    }

    /**
     * Helper method to mask sensitive information
     * Made public so it can be used in controllers for sensitive data logging
     */
    public static String maskSensitiveData(Object... data) {
        if (data == null)
            return "null";

        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < data.length; i++) {
            if (i > 0)
                result.append(", ");

            String str = String.valueOf(data[i]);

            // Simple masking for common sensitive terms
            if (str.toLowerCase().contains("password")) {
                result.append("[PASSWORD_MASKED]");
            } else if (str.toLowerCase().contains("token")) {
                result.append("[TOKEN_MASKED]");
            } else if (str.toLowerCase().contains("pin")) {
                result.append("[PIN_MASKED]");
            } else if (str.toLowerCase().contains("ssn")) {
                result.append("[SSN_MASKED]");
            } else {
                // Limit length to avoid huge logs
                result.append(str.length() > 100 ? str.substring(0, 100) + "..." : str);
            }
        }
        result.append("]");

        return result.toString();
    }

    /**
     * Helper method to partially mask user IDs for privacy
     */
    private static String maskUserId(String userId) {
        if (userId == null || userId.length() <= 3)
            return "[MASKED]";
        return userId.substring(0, 3) + "***";
    }

    /**
     * Time a method execution - for freshers to measure performance
     * Usage:
     * long startTime = AppLogger.startTimer();
     * // ... your method logic ...
     * AppLogger.endTimer("UserService", "createUser", startTime);
     */
    public static long startTimer() {
        return System.currentTimeMillis();
    }

    public static void endTimer(String serviceName, String methodName, long startTime) {
        long duration = System.currentTimeMillis() - startTime;

        if (duration > 5000) {
            log.warn("🐌 SLOW: {}.{}() took {}ms (very slow!)", serviceName, methodName, duration);
        } else if (duration > 1000) {
            log.warn("⏱️  {}.{}() took {}ms (slow)", serviceName, methodName, duration);
        } else {
            log.debug("⚡ {}.{}() took {}ms", serviceName, methodName, duration);
        }
    }

    /**
     * Send log to central logging service using FeignClient
     */
    private void sendToCentralLogging(String level, String message, String category) {
        if (!centralLoggingEnabled || loggingClient == null) {
            return;
        }

        CompletableFuture.runAsync(() -> {
            try {
                LogEntryRequestDto logEntry = LogEntryRequestDto.builder()
                        .serviceName(serviceName)
                        .logLevel(LogEntryRequestDto.LogLevel.valueOf(level))
                        .message(message)
                        .timestamp(LocalDateTime.now())
                        .correlationId(generateCorrelationId())
                        .build();

                loggingClient.logEventAsync(logEntry);

            } catch (Exception e) {
                log.debug("Failed to send log to central service: {}", e.getMessage());
            }
        });
    }

    private String generateCorrelationId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * Test central logging connectivity
     */
    public static void testCentralLogging() {
        if (instance != null && instance.loggingClient != null) {
            instance.sendToCentralLogging("INFO", "Testing central logging connectivity", "CONNECTIVITY_TEST");
            log.info("✅ Central logging connectivity test sent");
        } else {
            log.warn("⚠️  Central logging not available");
        }
    }
}
