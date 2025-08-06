package com.banking.user.controller;

import com.banking.user.dto.AuthResponseDto;
import com.banking.user.dto.UserLoginDto;
import com.banking.user.dto.UserRegistrationDto;
import com.banking.user.dto.UserResponseDto;
import com.banking.user.entity.User;
import com.banking.user.service.UserService;
import com.banking.user.util.AppLogger;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for user management operations in the banking system.
 * 
 * <p>
 * This controller provides endpoints for user registration, authentication,
 * profile management, and administrative operations. All endpoints follow
 * RESTful conventions and include proper HTTP status codes and error handling.
 * 
 * <p>
 * Base URL: {@code /api/users}
 * 
 * <p>
 * Security Features:
 * <ul>
 * <li>JWT-based authentication for protected endpoints</li>
 * <li>Role-based authorization (CUSTOMER, ADMIN)</li>
 * <li>Input validation and sanitization</li>
 * <li>Comprehensive audit logging</li>
 * </ul>
 * 
 * <p>
 * Supported Media Types:
 * <ul>
 * <li>Request: application/json</li>
 * <li>Response: application/json</li>
 * </ul>
 * 
 * <p>
 * Common HTTP Status Codes:
 * <ul>
 * <li>200 OK - Successful GET operations</li>
 * <li>201 Created - Successful POST operations</li>
 * <li>400 Bad Request - Invalid input data</li>
 * <li>401 Unauthorized - Authentication required</li>
 * <li>403 Forbidden - Insufficient permissions</li>
 * <li>404 Not Found - Resource not found</li>
 * <li>409 Conflict - Resource already exists</li>
 * </ul>
 * 
 * @author Banking Team
 * @version 1.0
 * @since 1.0
 * @see UserService
 * @see UserResponseDto
 * @see UserRegistrationDto
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "User registration, authentication and management APIs")
public class UserController {

    /** Service layer for user operations */
    private final UserService userService;

    /**
     * Registers a new user in the banking system.
     * 
     * <p>
     * This endpoint allows new users to create an account by providing their
     * personal information and credentials. The password is automatically encrypted
     * and a JWT token is generated for immediate authentication.
     * 
     * <p>
     * Request Example:
     * 
     * <pre>{@code
     * POST /api/users/register
     * Content-Type: application/json
     * 
     * {
     *   "username": "johndoe",
     *   "password": "SecurePass123!",
     *   "email": "john.doe@example.com",
     *   "firstName": "John",
     *   "lastName": "Doe",
     *   "phoneNumber": "+1234567890"
     * }
     * }</pre>
     * 
     * <p>
     * Response Example:
     * 
     * <pre>{@code
     * HTTP/1.1 201 Created
     * Content-Type: application/json
     * 
     * {
     *   "token": "eyJhbGciOiJIUzUxMiJ9...",
     *   "user": {
     *     "id": 1,
     *     "username": "johndoe",
     *     "email": "john.doe@example.com",
     *     "firstName": "John",
     *     "lastName": "Doe",
     *     "phoneNumber": "+1234567890",
     *     "role": "CUSTOMER",
     *     "createdAt": "2025-06-23T10:30:00"
     *   }
     * }
     * }</pre>
     * 
     * @param registrationDto the user registration data
     * @return ResponseEntity containing authentication response with user data and
     *         JWT token
     * @throws com.banking.user.exception.UserAlreadyExistsException if username or
     *                                                               email already
     *                                                               exists
     * @throws MethodArgumentNotValidException                       if validation
     *                                                               fails
     * @since 1.0
     * @see UserRegistrationDto
     * @see AuthResponseDto
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Register a new user account")
    @ApiResponse(responseCode = "201", description = "User registered successfully")
    @ApiResponse(responseCode = "409", description = "User already exists")
    public ResponseEntity<AuthResponseDto> registerUser(@Valid @RequestBody UserRegistrationDto registrationDto) {
        AppLogger.info("HTTP Request: POST /api/users/register for user: " + registrationDto.getUsername());

        try {
            AuthResponseDto response = userService.registerUser(registrationDto);
            AppLogger.info("HTTP Response: 201 CREATED - User registered successfully");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Registration failed: " + e.getMessage());
            throw e; // Let Spring handle the exception response
        }
    }

    /**
     * User login
     */
    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and return JWT token")
    @ApiResponse(responseCode = "200", description = "Login successful")
    @ApiResponse(responseCode = "401", description = "Invalid credentials")
    public ResponseEntity<AuthResponseDto> loginUser(@Valid @RequestBody UserLoginDto loginDto) {
        AppLogger.info("HTTP Request: POST /api/users/login for user: " + loginDto.getUsername());

        try {
            AuthResponseDto response = userService.loginUser(loginDto);
            AppLogger.info("HTTP Response: 200 OK - Login successful");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Login failed: " + e.getMessage());
            throw e; // Let Spring handle the exception response
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieve user information by ID")
    @ApiResponse(responseCode = "200", description = "User found")
    @ApiResponse(responseCode = "404", description = "User not found")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable("id") Long id) {
        UserResponseDto user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/username/{username}")
    @Operation(summary = "Get user by username", description = "Retrieve user information by username")
    @ApiResponse(responseCode = "200", description = "User found")
    @ApiResponse(responseCode = "404", description = "User not found")
    public ResponseEntity<UserResponseDto> getUserByUsername(@PathVariable("username") String username) {
        UserResponseDto user = userService.getUserByUsername(username);
        return ResponseEntity.ok(user);
    }

    @GetMapping
    @Operation(summary = "Get all users", description = "Retrieve all users (Admin only)")
    @ApiResponse(responseCode = "200", description = "Users retrieved successfully")
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        List<UserResponseDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    /**
     * 🎓 SIMPLE VERSION: Update user status (Admin only)
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "Update user status", description = "Update user account status (Admin only)")
    @ApiResponse(responseCode = "200", description = "User status updated")
    @ApiResponse(responseCode = "404", description = "User not found")
    public ResponseEntity<UserResponseDto> updateUserStatus(
            @PathVariable("id") Long id,
            @RequestParam User.UserStatus status) {
        AppLogger.info("HTTP Request: PUT /api/users/" + id + "/status - New status: " + status);

        try {
            UserResponseDto user = userService.updateUserStatus(id, status);
            AppLogger.info("HTTP Response: 200 OK - User status updated successfully");
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            AppLogger.error("HTTP Response: ERROR - Failed to update user status: " + e.getMessage());
            throw e;
        }
    }

    @GetMapping("/internal/users/{id}")
    @Operation(summary = "Internal: Get user by ID", description = "Internal endpoint for service-to-service communication")
    public ResponseEntity<UserResponseDto> getUserByIdInternal(@PathVariable("id") Long id) {
        UserResponseDto user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("User Controller is working!");
    }

    @GetMapping("/test-logging")
    public ResponseEntity<String> testLogging() {
        AppLogger.info("Testing basic info logging from user service");
        AppLogger.warn("Testing warning logging from user service");
        AppLogger.testCentralLogging();
        AppLogger.methodStart("UserService", "testLogging", "Testing central logging connectivity");
        AppLogger.methodSuccess("UserService", "testLogging", 50, "Logging test completed");
        return ResponseEntity.ok("Logging test completed - check central logging service!");
    }
}
