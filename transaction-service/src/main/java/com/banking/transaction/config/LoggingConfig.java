package com.banking.transaction.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * 🎓 SIMPLE CONFIGURATION FOR ENHANCED LOGGING - TRANSACTION SERVICE
 */
@Configuration
public class LoggingConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
