package com.banking.account.service;

import com.banking.account.client.LoggingClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LoggingClientServiceTest {

    @Mock
    private LoggingClient loggingClient;

    @InjectMocks
    private LoggingClientService loggingClientService;

    private String testMessage;
    private String testUserId;
    private String testCorrelationId;

    @BeforeEach
    void setUp() {
        testMessage = "Test log message";
        testUserId = "123";
        testCorrelationId = "test-correlation-id";
    }

    @Test
    void logInfo_ShouldCallLoggingClient() {
        // When & Then
        assertThatNoException()
                .isThrownBy(() -> loggingClientService.logInfo(testMessage, testUserId, testCorrelationId));

        verify(loggingClient).logEvent(any());
    }

    @Test
    void logError_ShouldCallLoggingClient() {
        // When & Then
        assertThatNoException()
                .isThrownBy(() -> loggingClientService.logError(testMessage, testUserId, testCorrelationId));

        verify(loggingClient).logEvent(any());
    }

    @Test
    void logWarn_ShouldCallLoggingClient() {
        // When & Then
        assertThatNoException()
                .isThrownBy(() -> loggingClientService.logWarn(testMessage, testUserId, testCorrelationId));

        verify(loggingClient).logEvent(any());
    }

    @Test
    void logDebug_ShouldCallLoggingClient() {
        // When & Then
        assertThatNoException()
                .isThrownBy(() -> loggingClientService.logDebug(testMessage, testUserId, testCorrelationId));

        verify(loggingClient).logEvent(any());
    }

    @Test
    void logInfo_WithNonNumericUserId_ShouldHandleGracefully() {
        // When & Then
        assertThatNoException()
                .isThrownBy(() -> loggingClientService.logInfo(testMessage, "non-numeric-user", testCorrelationId));

        verify(loggingClient).logEvent(any());
    }

    @Test
    void logInfo_WithSystemUserId_ShouldHandleGracefully() {
        // When & Then
        assertThatNoException()
                .isThrownBy(() -> loggingClientService.logInfo(testMessage, "system", testCorrelationId));

        verify(loggingClient).logEvent(any());
    }

    @Test
    void logInfo_WithNullValues_ShouldHandleGracefully() {
        // When & Then
        assertThatNoException().isThrownBy(() -> loggingClientService.logInfo(null, null, null));

        verify(loggingClient).logEvent(any());
    }
}
