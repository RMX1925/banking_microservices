package com.banking.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ApiGatewayApplication {

        public static void main(String[] args) {
                SpringApplication.run(ApiGatewayApplication.class, args);
        }

        @Bean
        public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
                return builder.routes()
                                .route("user-service", r -> r.path("/api/users/**")
                                                .uri("lb://user-service"))
                                .route("account-service", r -> r.path("/api/accounts/**")
                                                .uri("lb://account-service"))
                                .route("transaction-service", r -> r.path("/api/transactions/**")
                                                .uri("lb://transaction-service"))
                                .route("logging-service", r -> r.path("/api/audit-logs/**", "/api/logs/**")
                                                .uri("lb://logging-service"))
                                .build();
        }
}
