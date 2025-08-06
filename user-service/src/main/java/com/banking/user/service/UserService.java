package com.banking.user.service;

import com.banking.user.dto.AuthResponseDto;
import com.banking.user.dto.UserLoginDto;
import com.banking.user.dto.UserRegistrationDto;
import com.banking.user.dto.UserResponseDto;
import com.banking.user.entity.User;
import com.banking.user.exception.UserAlreadyExistsException;
import com.banking.user.exception.UserNotFoundException;
import com.banking.user.mapper.UserMapper;
import com.banking.user.repository.UserRepository;
import com.banking.user.util.JwtUtil;
import com.banking.user.util.AppLogger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * User Service provides comprehensive user management functionality for the
 * banking system.
 * This service handles user registration, authentication, profile management,
 * and user queries.
 * 
 * <p>
 * Key Features:
 * <ul>
 * <li>User registration with validation and password encryption</li>
 * <li>JWT-based authentication and token generation</li>
 * <li>User profile management and updates</li>
 * <li>Role-based access control</li>
 * <li>Comprehensive audit logging</li>
 * </ul>
 * 
 * <p>
 * Security Features:
 * <ul>
 * <li>Password encryption using BCrypt</li>
 * <li>JWT token generation and validation</li>
 * <li>Input validation and sanitization</li>
 * <li>Audit trail for all operations</li>
 * </ul>
 * 
 * @author Banking Team
 * @version 1.0
 * @since 1.0
 * @see UserRepository
 * @see JwtUtil
 * @see UserMapper
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {

    /** Repository for user data access operations */
    private final UserRepository userRepository;

    /** Mapper for converting between DTOs and entities */
    private final UserMapper userMapper;

    /** Encoder for password encryption and validation */
    private final PasswordEncoder passwordEncoder;

    /** Utility for JWT token operations */
    private final JwtUtil jwtUtil;

    /**
     * Registers a new user in the banking system.
     * 
     * <p>
     * This method performs the following operations:
     * <ol>
     * <li>Validates that the username is unique</li>
     * <li>Validates that the email is unique</li>
     * <li>Encrypts the user's password using BCrypt</li>
     * <li>Saves the user to the database</li>
     * <li>Generates a JWT token for immediate authentication</li>
     * <li>Logs the registration event for audit purposes</li>
     * </ol>
     * 
     * <p>
     * Example usage:
     * 
     * <pre>{@code
     * UserRegistrationDto dto = UserRegistrationDto.builder()
     *         .username("johndoe")
     *         .password("securePassword123")
     *         .email("john@example.com")
     *         .firstName("John")
     *         .lastName("Doe")
     *         .phoneNumber("1234567890")
     *         .build();
     * 
     * AuthResponseDto response = userService.registerUser(dto);
     * String token = response.getToken();
     * }</pre>
     * 
     * @param registrationDto the user registration data containing username,
     *                        password, email, and personal information
     * @return AuthResponseDto containing the new user's information and JWT token
     * @throws UserAlreadyExistsException if a user with the same username or email
     *                                    already exists
     * @throws IllegalArgumentException   if the registration data is invalid
     * @since 1.0
     * @see UserRegistrationDto
     * @see AuthResponseDto
     */
    public AuthResponseDto registerUser(UserRegistrationDto registrationDto) {
        // Start timing and log method start
        long startTime = AppLogger.startTimer();
        AppLogger.methodStart("UserService", "registerUser", registrationDto.getUsername());

        try {
            // Check if username already exists
            if (userRepository.existsByUsername(registrationDto.getUsername())) {
                AppLogger.warn("Registration failed - username already exists: " + registrationDto.getUsername());
                throw new UserAlreadyExistsException("Username already exists: " + registrationDto.getUsername());
            }

            // Check if email already exists
            if (userRepository.existsByEmail(registrationDto.getEmail())) {
                AppLogger.warn("Registration failed - email already exists: " + registrationDto.getEmail());
                throw new UserAlreadyExistsException("Email already exists: " + registrationDto.getEmail());
            }

            // Create and save new user
            User user = userMapper.toEntity(registrationDto);
            user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
            User savedUser = userRepository.save(user);

            // Generate JWT token
            String token = jwtUtil.generateTokenWithUserIdAndRole(savedUser.getUsername(), savedUser.getId(),
                    savedUser.getRole().name());

            AuthResponseDto response = new AuthResponseDto(token, userMapper.toResponseDto(savedUser));

            // Log success and banking event
            AppLogger.methodSuccess("UserService", "registerUser", System.currentTimeMillis() - startTime,
                    "User registered");
            AppLogger.bankingEvent("USER_REGISTERED", savedUser.getUsername(), "New user account created");

            return response;

        } catch (Exception e) {
            // Log error
            AppLogger.methodError("UserService", "registerUser", System.currentTimeMillis() - startTime, e);
            throw e; // Re-throw the exception
        }
    }

    /**
     * Authenticates a user and generates a JWT token.
     * 
     * <p>
     * This method validates user credentials against the database and generates
     * a JWT token for authenticated sessions. The token includes user ID, username,
     * and role information for authorization purposes.
     * 
     * <p>
     * Authentication Process:
     * <ol>
     * <li>Retrieves user by username</li>
     * <li>Validates password using BCrypt</li>
     * <li>Generates JWT token with user claims</li>
     * <li>Updates last login timestamp</li>
     * <li>Logs authentication event</li>
     * </ol>
     * 
     * <p>
     * Example usage:
     * 
     * <pre>{@code
     * UserLoginDto loginDto = UserLoginDto.builder()
     *         .username("johndoe")
     *         .password("securePassword123")
     *         .build();
     * 
     * AuthResponseDto response = userService.loginUser(loginDto);
     * String token = response.getToken();
     * UserResponseDto user = response.getUser();
     * }</pre>
     * 
     * @param loginDto the login credentials containing username and password
     * @return AuthResponseDto containing user information and JWT token
     * @throws BadCredentialsException if username or password is incorrect
     * @throws UserNotFoundException   if the user doesn't exist
     * @since 1.0
     * @see UserLoginDto
     * @see AuthResponseDto
     * @see JwtUtil#generateTokenWithUserIdAndRole(String, Long, String)
     */
    public AuthResponseDto loginUser(UserLoginDto loginDto) {
        // Start timing and log method start
        long startTime = AppLogger.startTimer();
        AppLogger.methodStart("UserService", "loginUser", loginDto.getUsername());

        try {
            // Find user by username
            User user = userRepository.findByUsername(loginDto.getUsername())
                    .orElseThrow(() -> {
                        AppLogger.warn("Login failed - user not found: " + loginDto.getUsername());
                        return new UserNotFoundException("User not found: " + loginDto.getUsername());
                    });

            // Check password
            if (!passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
                AppLogger.warn("Login failed - invalid password for user: " + loginDto.getUsername());
                throw new BadCredentialsException("Invalid credentials");
            }

            // Check if user account is active
            if (user.getStatus() != User.UserStatus.ACTIVE) {
                AppLogger.warn("Login failed - account not active for user: " + loginDto.getUsername());
                throw new BadCredentialsException("User account is not active");
            }

            // Generate JWT token
            String token = jwtUtil.generateTokenWithUserIdAndRole(user.getUsername(), user.getId(),
                    user.getRole().name());
            AuthResponseDto response = new AuthResponseDto(token, userMapper.toResponseDto(user));

            // Log success and banking event
            AppLogger.methodSuccess("UserService", "loginUser", System.currentTimeMillis() - startTime,
                    "Login successful");
            AppLogger.bankingEvent("USER_LOGIN", user.getUsername(), "User logged in successfully");

            return response;

        } catch (Exception e) {
            // Log error
            AppLogger.methodError("UserService", "loginUser", System.currentTimeMillis() - startTime, e);
            throw e; // Re-throw the exception
        }
    }

    @Transactional(readOnly = true)
    public UserResponseDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
        return userMapper.toResponseDto(user);
    }

    @Transactional(readOnly = true)
    public UserResponseDto getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + username));
        return userMapper.toResponseDto(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * Update user status
     */
    public UserResponseDto updateUserStatus(Long userId, User.UserStatus status) {
        AppLogger.methodStart("UserService", "updateUserStatus", userId, status);

        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

            user.setStatus(status);
            User updatedUser = userRepository.save(user);

            AppLogger.info("User status updated: " + userId + " -> " + status);
            AppLogger.bankingEvent("USER_STATUS_CHANGED", user.getUsername(), "Status changed to: " + status);

            return userMapper.toResponseDto(updatedUser);
        } catch (Exception e) {
            AppLogger.error("Failed to update user status: " + e.getMessage());
            throw e;
        }
    }

    // ===================== ADMIN METHODS =====================

    public Page<UserResponseDto> getAllUsersPaginated(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);
        return users.map(userMapper::toResponseDto);
    }

    /**
     * Search users with filters
     */
    public List<UserResponseDto> searchUsers(String username, String email, User.UserStatus status,
            User.UserRole role) {
        long startTime = AppLogger.startTimer();
        AppLogger.methodStart("UserService", "searchUsers", username, email, status, role);

        try {
            List<User> users = userRepository.findAll().stream()
                    .filter(user -> username == null
                            || user.getUsername().toLowerCase().contains(username.toLowerCase()))
                    .filter(user -> email == null || user.getEmail().toLowerCase().contains(email.toLowerCase()))
                    .filter(user -> status == null || user.getStatus() == status)
                    .filter(user -> role == null || user.getRole() == role)
                    .collect(Collectors.toList());

            List<UserResponseDto> result = users.stream()
                    .map(userMapper::toResponseDto)
                    .collect(Collectors.toList());

            AppLogger.methodSuccess("UserService", "searchUsers", System.currentTimeMillis() - startTime,
                    "Found " + result.size() + " users");
            AppLogger.endTimer("UserService", "searchUsers", startTime);

            return result;

        } catch (Exception e) {
            AppLogger.methodError("UserService", "searchUsers", System.currentTimeMillis() - startTime, e);
            throw e;
        }
    }

    public UserResponseDto updateUserRole(Long userId, User.UserRole role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        user.setRole(role);
        User updatedUser = userRepository.save(user);

        log.info("User role updated: {} -> {}", userId, role);
        return userMapper.toResponseDto(updatedUser);
    }

    public UserResponseDto createUserAsAdmin(UserRegistrationDto registrationDto) {
        // Check if user already exists
        if (userRepository.existsByUsername(registrationDto.getUsername())) {
            throw new UserAlreadyExistsException("Username already exists: " + registrationDto.getUsername());
        }

        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new UserAlreadyExistsException("Email already exists: " + registrationDto.getEmail());
        }

        User user = userMapper.toEntity(registrationDto);
        user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        user.setStatus(User.UserStatus.ACTIVE);
        // Admin can set role, otherwise default to CUSTOMER
        if (registrationDto.getRole() == null) {
            user.setRole(User.UserRole.CUSTOMER);
        }

        User savedUser = userRepository.save(user);
        log.info("User created by admin: {}", savedUser.getUsername());

        return userMapper.toResponseDto(savedUser);
    }

    public void deactivateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        user.setStatus(User.UserStatus.INACTIVE);
        userRepository.save(user);

        log.info("User deactivated by admin: {}", userId);
    }

    public UserResponseDto unlockUserAccount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        user.setStatus(User.UserStatus.ACTIVE);
        User updatedUser = userRepository.save(user);

        log.info("User account unlocked by admin: {}", userId);
        return userMapper.toResponseDto(updatedUser);
    }

    public Map<String, Object> getAdminDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByStatus(User.UserStatus.ACTIVE);
        long inactiveUsers = userRepository.countByStatus(User.UserStatus.INACTIVE);
        long suspendedUsers = userRepository.countByStatus(User.UserStatus.SUSPENDED);
        long adminUsers = userRepository.countByRole(User.UserRole.ADMIN);
        long customerUsers = userRepository.countByRole(User.UserRole.CUSTOMER);

        stats.put("totalUsers", totalUsers);
        stats.put("activeUsers", activeUsers);
        stats.put("inactiveUsers", inactiveUsers);
        stats.put("suspendedUsers", suspendedUsers);
        stats.put("adminUsers", adminUsers);
        stats.put("customerUsers", customerUsers);
        stats.put("userRegistrationToday", getUserRegistrationsToday());
        stats.put("lastUpdated", LocalDateTime.now());

        return stats;
    }

    public List<UserResponseDto> getRecentUsers(int limit) {
        List<User> recentUsers = userRepository.findTopByOrderByCreatedAtDesc(limit);
        return recentUsers.stream()
                .map(userMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    public List<UserResponseDto> getUsersByRole(User.UserRole role) {
        List<User> users = userRepository.findByRole(role);
        return users.stream()
                .map(userMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    public List<UserResponseDto> getUsersByStatus(User.UserStatus status) {
        List<User> users = userRepository.findByStatus(status);
        return users.stream()
                .map(userMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * 🎓 SIMPLE VERSION: Reset user password (Admin function)
     */
    public String resetUserPassword(Long userId) {
        AppLogger.methodStart("UserService", "resetUserPassword", userId);

        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

            // Generate temporary password
            String tempPassword = "temp_" + UUID.randomUUID().toString().substring(0, 8);
            user.setPassword(passwordEncoder.encode(tempPassword));
            userRepository.save(user);

            AppLogger.info("Password reset for user: " + userId + " by admin");
            AppLogger.bankingEvent("PASSWORD_RESET", user.getUsername(), "Admin reset user password");

            return tempPassword;

        } catch (Exception e) {
            AppLogger.error("Failed to reset password for user " + userId + ": " + e.getMessage());
            throw e;
        }
    }

    private long getUserRegistrationsToday() {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfDay = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        return userRepository.countByCreatedAtBetween(startOfDay, endOfDay);
    }
}
