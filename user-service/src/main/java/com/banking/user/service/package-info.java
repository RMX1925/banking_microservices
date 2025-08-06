/**
 * User management service layer for the banking microservices application.
 * 
 * <p>
 * This package contains service classes responsible for user operations
 * including registration, authentication, profile management, and user queries.
 * All services in this package follow the banking domain business rules and
 * implement comprehensive security measures.
 * 
 * <p>
 * Key Components:
 * <ul>
 * <li>{@link com.banking.user.service.UserService} - Main user service
 * implementation</li>
 * <li>{@link com.banking.user.service.CustomUserDetailsService} - Spring
 * Security integration</li>
 * </ul>
 * 
 * <p>
 * Design Patterns:
 * <ul>
 * <li>Service Layer Pattern - Business logic encapsulation</li>
 * <li>Transaction Management - ACID compliance for user operations</li>
 * <li>Dependency Injection - Loose coupling through Spring IoC</li>
 * </ul>
 * 
 * <p>
 * Security Features:
 * <ul>
 * <li>Password encryption using BCrypt</li>
 * <li>JWT token generation and validation</li>
 * <li>Input validation and sanitization</li>
 * <li>Comprehensive audit logging</li>
 * </ul>
 * 
 * @author Banking Team
 * @version 1.0
 * @since 1.0
 */
package com.banking.user.service;
