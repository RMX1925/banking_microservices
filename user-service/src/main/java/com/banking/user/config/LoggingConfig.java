package com.banking.user.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * 🎓 SIMPLE CONFIGURATION FOR ENHANCED LOGGING
 * 
 * This configuration provides the RestTemplate needed for central logging
 * integration.
 * Freshers: This is just Spring configuration - you don't need to modify this!
 */
@Configuration
public class LoggingConfig {

    /**
     * RestTemplate for communicating with the central logging service
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
