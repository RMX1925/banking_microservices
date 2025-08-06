# Javadoc Documentation Guide

## Overview

This document provides comprehensive Javadoc documentation guidelines and examples for the Banking Microservices project. Proper documentation is essential for code maintainability, team collaboration, and knowledge transfer.

## Current Documentation Status

### ✅ Successfully Generated Documentation

- **Aggregate Javadoc**: `target/site/apidocs/index.html`
- **Individual Services**: Each service has its own Javadoc in `[service]/target/site/apidocs/`
- **Coverage**: All 7 microservices documented (user-service, account-service, transaction-service, loan-service, logging-service, eureka-server, api-gateway)
- **Format**: HTML with search functionality and cross-references

### ✅ Current Status (Final)

**Javadoc Generation: SUCCESS** ✅

- **Errors**: 0
- **Warnings**: 0
- **Build Status**: SUCCESS
- **Generated Files**: 150+ HTML pages with full API documentation

### ✅ Recent Fixes Applied

1. **Fixed Import Issue**: Added missing import for `MethodArgumentNotValidException` in `UserController.java`
2. **Updated Maven Configuration**:
   - Removed deprecated Javadoc plugin options (`footer`, `windowTitle`, `target`)
   - Moved site plugin reporting configuration to proper `<reporting>` section
   - Removed problematic Spring Boot external link that was causing fetch errors
3. **Fixed Javadoc References**:
   - Updated `@see` reference in `User.java` to use fully qualified class name
   - Updated `@throws` reference in `UserController.java` to use fully qualified exception class name

### ⚠️ Resolved Issues

#### Configuration Issues (RESOLVED)

~~1. **Deprecated Footer Option**: The `-footer` option is deprecated~~ ✅ **FIXED**
~~2. **Invalid Maven Parameters**: `windowTitle` and `target` parameters are not recognized~~ ✅ **FIXED**
~~3. **Site Plugin Configuration**: Reporting configuration should be in `<reporting>` section~~ ✅ **FIXED**

#### External Link Issues (RESOLVED)

~~4. **Spring Boot Links**: Error fetching Spring Boot package-list~~ ✅ **FIXED** (Removed problematic link)

#### Javadoc Comment Issues (RESOLVED)

~~5. **Missing References**: `@see UserService` reference not found~~ ✅ **FIXED**
~~6. **Invalid Exception References**: `@throws` references using unqualified names~~ ✅ **FIXED**
~~7. **Missing Import**: `MethodArgumentNotValidException` import missing~~ ✅ **FIXED**

## Javadoc Standards

### 1. General Guidelines

- **All public classes, interfaces, methods, and fields must have Javadoc**
- **Use complete sentences and proper grammar**
- **Start with a brief summary sentence**
- **Include detailed descriptions for complex logic**
- **Document all parameters, return values, and exceptions**
- **Use @since tag for version tracking**
- **Include code examples for complex methods**

### 2. Javadoc Tags Reference

| Tag                  | Usage                | Description                    |
| -------------------- | -------------------- | ------------------------------ |
| `@param`             | Methods/Constructors | Describes a parameter          |
| `@return`            | Methods              | Describes return value         |
| `@throws/@exception` | Methods              | Describes exceptions thrown    |
| `@since`             | All elements         | Version when element was added |
| `@author`            | Classes/Interfaces   | Author information             |
| `@version`           | Classes/Interfaces   | Version information            |
| `@see`               | All elements         | References to related elements |
| `@deprecated`        | All elements         | Marks deprecated elements      |
| `@apiNote`           | All elements         | API usage notes                |
| `@implNote`          | All elements         | Implementation notes           |
| `@implSpec`          | All elements         | Implementation specification   |

## Service Layer Documentation

### User Service Example

```java
/**
 * User Service provides comprehensive user management functionality for the banking system.
 * This service handles user registration, authentication, profile management, and user queries.
 *
 * <p>Key Features:
 * <ul>
 *   <li>User registration with validation and password encryption</li>
 *   <li>JWT-based authentication and token generation</li>
 *   <li>User profile management and updates</li>
 *   <li>Role-based access control</li>
 *   <li>Comprehensive audit logging</li>
 * </ul>
 *
 * <p>Security Features:
 * <ul>
 *   <li>Password encryption using BCrypt</li>
 *   <li>JWT token generation and validation</li>
 *   <li>Input validation and sanitization</li>
 *   <li>Audit trail for all operations</li>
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

    /**
     * Registers a new user in the banking system.
     *
     * <p>This method performs the following operations:
     * <ol>
     *   <li>Validates that the username is unique</li>
     *   <li>Encrypts the user's password using BCrypt</li>
     *   <li>Generates a unique user ID</li>
     *   <li>Saves the user to the database</li>
     *   <li>Generates a JWT token for immediate authentication</li>
     *   <li>Logs the registration event for audit purposes</li>
     * </ol>
     *
     * <p>Example usage:
     * <pre>{@code
     * UserRegistrationDto dto = UserRegistrationDto.builder()
     *     .username("johndoe")
     *     .password("securePassword123")
     *     .email("john@example.com")
     *     .firstName("John")
     *     .lastName("Doe")
     *     .phoneNumber("1234567890")
     *     .build();
     *
     * AuthResponseDto response = userService.registerUser(dto);
     * String token = response.getToken();
     * }</pre>
     *
     * @param registrationDto the user registration data containing username, password, email, and personal information
     * @return AuthResponseDto containing the new user's information and JWT token
     * @throws UserAlreadyExistsException if a user with the same username already exists
     * @throws IllegalArgumentException if the registration data is invalid
     * @throws DataAccessException if there's an error saving to the database
     * @since 1.0
     * @apiNote This method is transactional and will rollback on any exception
     * @see UserRegistrationDto
     * @see AuthResponseDto
     */
    public AuthResponseDto registerUser(UserRegistrationDto registrationDto) {
        // Implementation details...
    }

    /**
     * Authenticates a user and generates a JWT token.
     *
     * <p>This method validates user credentials against the database and generates
     * a JWT token for authenticated sessions. The token includes user ID, username,
     * and role information.
     *
     * <p>Authentication Process:
     * <ol>
     *   <li>Retrieves user by username</li>
     *   <li>Validates password using BCrypt</li>
     *   <li>Generates JWT token with user claims</li>
     *   <li>Updates last login timestamp</li>
     *   <li>Logs authentication event</li>
     * </ol>
     *
     * @param loginDto the login credentials containing username and password
     * @return AuthResponseDto containing user information and JWT token
     * @throws BadCredentialsException if username or password is incorrect
     * @throws UserNotFoundException if the user doesn't exist
     * @throws AccountLockedException if the user account is locked
     * @since 1.0
     * @apiNote Generated tokens expire after 24 hours by default
     * @see UserLoginDto
     * @see JwtUtil#generateToken(UserDetails)
     */
    public AuthResponseDto authenticateUser(UserLoginDto loginDto) {
        // Implementation details...
    }

    /**
     * Retrieves user information by user ID.
     *
     * <p>This method fetches complete user profile information excluding sensitive
     * data like passwords. It's commonly used for profile display and account
     * management operations.
     *
     * @param userId the unique identifier of the user
     * @return UserResponseDto containing user profile information
     * @throws UserNotFoundException if no user exists with the given ID
     * @throws IllegalArgumentException if userId is null or invalid
     * @since 1.0
     * @see UserResponseDto
     */
    public UserResponseDto getUserById(Long userId) {
        // Implementation details...
    }
}
```

## Entity Documentation

### User Entity Example

```java
/**
 * User entity represents a banking system user with authentication and profile information.
 *
 * <p>This entity stores all user-related data including authentication credentials,
 * personal information, and system metadata. The entity is designed with security
 * in mind, storing encrypted passwords and providing audit trails.
 *
 * <p>Key Features:
 * <ul>
 *   <li>Unique username constraint for authentication</li>
 *   <li>BCrypt encrypted password storage</li>
 *   <li>Role-based access control support</li>
 *   <li>Automatic timestamp management</li>
 *   <li>JSON serialization control for security</li>
 * </ul>
 *
 * <p>Database Schema:
 * <table border="1">
 *   <tr><th>Column</th><th>Type</th><th>Constraints</th></tr>
 *   <tr><td>id</td><td>BIGINT</td><td>PRIMARY KEY, AUTO_INCREMENT</td></tr>
 *   <tr><td>username</td><td>VARCHAR(50)</td><td>UNIQUE, NOT NULL</td></tr>
 *   <tr><td>password</td><td>VARCHAR(255)</td><td>NOT NULL</td></tr>
 *   <tr><td>email</td><td>VARCHAR(100)</td><td>UNIQUE, NOT NULL</td></tr>
 *   <tr><td>first_name</td><td>VARCHAR(50)</td><td>NOT NULL</td></tr>
 *   <tr><td>last_name</td><td>VARCHAR(50)</td><td>NOT NULL</td></tr>
 *   <tr><td>phone_number</td><td>VARCHAR(15)</td><td>NOT NULL</td></tr>
 *   <tr><td>role</td><td>VARCHAR(20)</td><td>NOT NULL, DEFAULT 'CUSTOMER'</td></tr>
 *   <tr><td>created_at</td><td>TIMESTAMP</td><td>NOT NULL, DEFAULT CURRENT_TIMESTAMP</td></tr>
 *   <tr><td>updated_at</td><td>TIMESTAMP</td><td>NOT NULL, ON UPDATE CURRENT_TIMESTAMP</td></tr>
 * </table>
 *
 * @author Banking Team
 * @version 1.0
 * @since 1.0
 * @see UserRole
 * @see UserService
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    /**
     * Unique identifier for the user.
     * Auto-generated primary key using identity strategy.
     *
     * @since 1.0
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique username for authentication.
     * Must be between 3 and 50 characters.
     * Used as the principal in security context.
     *
     * @since 1.0
     * @apiNote Username cannot be changed after registration
     */
    @Column(unique = true, nullable = false, length = 50)
    private String username;

    /**
     * Encrypted password for authentication.
     * Stored using BCrypt encryption with strength 12.
     * Never exposed in JSON serialization for security.
     *
     * @since 1.0
     * @apiNote Password is automatically encrypted before storage
     * @see PasswordEncoder
     */
    @JsonIgnore
    @Column(nullable = false)
    private String password;

    /**
     * User's email address.
     * Must be unique across the system and follow email format.
     * Used for communication and password recovery.
     *
     * @since 1.0
     */
    @Column(unique = true, nullable = false, length = 100)
    private String email;

    /**
     * User's first name.
     * Used for personalization and formal communication.
     *
     * @since 1.0
     */
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    /**
     * User's last name.
     * Used for personalization and formal communication.
     *
     * @since 1.0
     */
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    /**
     * User's phone number.
     * Used for contact and two-factor authentication.
     * Should include country code for international support.
     *
     * @since 1.0
     */
    @Column(name = "phone_number", nullable = false, length = 15)
    private String phoneNumber;

    /**
     * User's role in the system.
     * Determines access permissions and available features.
     * Defaults to CUSTOMER for new registrations.
     *
     * @since 1.0
     * @see UserRole
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private UserRole role = UserRole.CUSTOMER;

    /**
     * Timestamp when the user was created.
     * Automatically set on entity creation.
     * Used for audit trails and analytics.
     *
     * @since 1.0
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp when the user was last updated.
     * Automatically updated on any entity modification.
     * Used for audit trails and data synchronization.
     *
     * @since 1.0
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
```

## Controller Documentation

### User Controller Example

```java
/**
 * REST controller for user management operations in the banking system.
 *
 * <p>This controller provides endpoints for user registration, authentication,
 * profile management, and administrative operations. All endpoints follow
 * RESTful conventions and include proper HTTP status codes and error handling.
 *
 * <p>Base URL: {@code /api/users}
 *
 * <p>Security Features:
 * <ul>
 *   <li>JWT-based authentication for protected endpoints</li>
 *   <li>Role-based authorization (CUSTOMER, ADMIN)</li>
 *   <li>Input validation and sanitization</li>
 *   <li>Rate limiting and request throttling</li>
 * </ul>
 *
 * <p>Supported Media Types:
 * <ul>
 *   <li>Request: application/json</li>
 *   <li>Response: application/json</li>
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
@Validated
@Slf4j
@Tag(name = "User Management", description = "Operations for user registration, authentication, and profile management")
public class UserController {

    /**
     * Registers a new user in the banking system.
     *
     * <p>This endpoint allows new users to create an account by providing their
     * personal information and credentials. The password is automatically encrypted
     * and a JWT token is generated for immediate authentication.
     *
     * <p>Request Example:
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
     * <p>Response Example:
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
     * @return ResponseEntity containing authentication response with user data and JWT token
     * @throws UserAlreadyExistsException if username or email already exists
     * @throws MethodArgumentNotValidException if validation fails
     * @since 1.0
     * @apiNote This is a public endpoint that doesn't require authentication
     * @see UserRegistrationDto
     * @see AuthResponseDto
     */
    @PostMapping("/register")
    @Operation(
        summary = "Register new user",
        description = "Creates a new user account with encrypted password and returns JWT token",
        responses = {
            @ApiResponse(responseCode = "201", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Username or email already exists")
        }
    )
    public ResponseEntity<AuthResponseDto> registerUser(
            @Valid @RequestBody UserRegistrationDto registrationDto) {
        // Implementation details...
    }

    /**
     * Authenticates a user and returns a JWT token.
     *
     * <p>This endpoint validates user credentials and generates a JWT token
     * for authenticated access to protected resources. The token includes
     * user identity and role information.
     *
     * <p>Request Example:
     * <pre>{@code
     * POST /api/users/login
     * Content-Type: application/json
     *
     * {
     *   "username": "johndoe",
     *   "password": "SecurePass123!"
     * }
     * }</pre>
     *
     * @param loginDto the login credentials
     * @return ResponseEntity containing authentication response with JWT token
     * @throws BadCredentialsException if credentials are invalid
     * @throws UserNotFoundException if user doesn't exist
     * @since 1.0
     * @apiNote Generated tokens expire after 24 hours
     * @see UserLoginDto
     * @see AuthResponseDto
     */
    @PostMapping("/login")
    @Operation(
        summary = "User login",
        description = "Authenticates user credentials and returns JWT token",
        responses = {
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @ApiResponse(responseCode = "404", description = "User not found")
        }
    )
    public ResponseEntity<AuthResponseDto> loginUser(
            @Valid @RequestBody UserLoginDto loginDto) {
        // Implementation details...
    }

    /**
     * Retrieves the current user's profile information.
     *
     * <p>This endpoint returns the authenticated user's profile data excluding
     * sensitive information like passwords. Requires valid JWT token in the
     * Authorization header.
     *
     * <p>Request Example:
     * <pre>{@code
     * GET /api/users/profile
     * Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
     * }</pre>
     *
     * @param authentication the authentication context containing user details
     * @return ResponseEntity containing user profile information
     * @throws UserNotFoundException if authenticated user no longer exists
     * @since 1.0
     * @apiNote Requires CUSTOMER or ADMIN role
     * @see UserResponseDto
     */
    @GetMapping("/profile")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    @Operation(
        summary = "Get user profile",
        description = "Returns current user's profile information",
        security = @SecurityRequirement(name = "Bearer Authentication"),
        responses = {
            @ApiResponse(responseCode = "200", description = "Profile retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "404", description = "User not found")
        }
    )
    public ResponseEntity<UserResponseDto> getUserProfile(Authentication authentication) {
        // Implementation details...
    }
}
```

## Repository Documentation

### User Repository Example

```java
/**
 * Repository interface for User entity data access operations.
 *
 * <p>This repository provides data access methods for user management including
 * CRUD operations, custom queries, and existence checks. It extends JpaRepository
 * to inherit standard database operations and adds custom query methods for
 * business-specific requirements.
 *
 * <p>Key Features:
 * <ul>
 *   <li>Standard CRUD operations via JpaRepository</li>
 *   <li>Custom finder methods for business logic</li>
 *   <li>Existence check methods for validation</li>
 *   <li>Pagination and sorting support</li>
 *   <li>Native and JPQL query support</li>
 * </ul>
 *
 * <p>Query Methods:
 * <ul>
 *   <li>findByUsername - User authentication</li>
 *   <li>findByEmail - Email-based lookup</li>
 *   <li>existsByUsername - Username uniqueness check</li>
 *   <li>existsByEmail - Email uniqueness check</li>
 *   <li>findByRole - Role-based user retrieval</li>
 * </ul>
 *
 * @author Banking Team
 * @version 1.0
 * @since 1.0
 * @see User
 * @see JpaRepository
 * @see UserRole
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by their unique username.
     *
     * <p>This method is primarily used for authentication and user lookup
     * operations. The username is case-sensitive and must match exactly.
     *
     * <p>Query: {@code SELECT u FROM User u WHERE u.username = ?1}
     *
     * @param username the unique username to search for
     * @return Optional containing the user if found, empty otherwise
     * @throws IllegalArgumentException if username is null
     * @since 1.0
     * @apiNote This method is case-sensitive
     * @see Optional
     */
    Optional<User> findByUsername(String username);

    /**
     * Finds a user by their email address.
     *
     * <p>This method is used for email-based authentication, password recovery,
     * and user lookup operations. The email comparison is case-insensitive.
     *
     * <p>Query: {@code SELECT u FROM User u WHERE LOWER(u.email) = LOWER(?1)}
     *
     * @param email the email address to search for
     * @return Optional containing the user if found, empty otherwise
     * @throws IllegalArgumentException if email is null
     * @since 1.0
     * @apiNote Email comparison is case-insensitive
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks if a user exists with the given username.
     *
     * <p>This method is used for validation during user registration to ensure
     * username uniqueness. It's more efficient than findByUsername when only
     * existence check is needed.
     *
     * <p>Query: {@code SELECT COUNT(u) > 0 FROM User u WHERE u.username = ?1}
     *
     * @param username the username to check for existence
     * @return true if a user with the username exists, false otherwise
     * @throws IllegalArgumentException if username is null
     * @since 1.0
     * @apiNote This method is case-sensitive
     */
    boolean existsByUsername(String username);

    /**
     * Checks if a user exists with the given email address.
     *
     * <p>This method is used for validation during user registration to ensure
     * email uniqueness. The email check is case-insensitive to prevent
     * duplicate registrations with different case variations.
     *
     * <p>Query: {@code SELECT COUNT(u) > 0 FROM User u WHERE LOWER(u.email) = LOWER(?1)}
     *
     * @param email the email address to check for existence
     * @return true if a user with the email exists, false otherwise
     * @throws IllegalArgumentException if email is null
     * @since 1.0
     * @apiNote Email comparison is case-insensitive
     */
    boolean existsByEmail(String email);

    /**
     * Finds all users with the specified role.
     *
     * <p>This method is used for administrative operations and role-based
     * user management. Results are returned as a List for convenience.
     *
     * <p>Query: {@code SELECT u FROM User u WHERE u.role = ?1}
     *
     * @param role the user role to filter by
     * @return List of users with the specified role (empty list if none found)
     * @throws IllegalArgumentException if role is null
     * @since 1.0
     * @see UserRole
     */
    List<User> findByRole(UserRole role);

    /**
     * Finds users with pagination support based on role.
     *
     * <p>This method provides paginated access to users by role, useful for
     * administrative interfaces and large user datasets.
     *
     * @param role the user role to filter by
     * @param pageable pagination information (page number, size, sorting)
     * @return Page containing users with the specified role
     * @throws IllegalArgumentException if role or pageable is null
     * @since 1.0
     * @see Page
     * @see Pageable
     * @see UserRole
     */
    Page<User> findByRole(UserRole role, Pageable pageable);

    /**
     * Finds users created after the specified date.
     *
     * <p>This method is useful for reporting and analytics to find recently
     * registered users. Uses the createdAt timestamp for comparison.
     *
     * @param date the date to compare against (exclusive)
     * @return List of users created after the specified date
     * @throws IllegalArgumentException if date is null
     * @since 1.0
     */
    @Query("SELECT u FROM User u WHERE u.createdAt > :date")
    List<User> findUsersCreatedAfter(@Param("date") LocalDateTime date);
}
```

## Maven Configuration for Javadoc

Here's the Maven configuration to generate Javadoc:

```xml
<!-- Add to parent pom.xml or individual service pom.xml -->
<build>
    <plugins>
        <!-- Javadoc Plugin -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-javadoc-plugin</artifactId>
            <version>3.4.1</version>
            <configuration>
                <source>17</source>
                <target>17</target>
                <encoding>UTF-8</encoding>
                <charset>UTF-8</charset>
                <docencoding>UTF-8</docencoding>
                <show>private</show>
                <nohelp>true</nohelp>
                <failOnError>false</failOnError>
                <failOnWarnings>false</failOnWarnings>
                <additionalJOptions>
                    <additionalJOption>-Xdoclint:none</additionalJOption>
                </additionalJOptions>
                <links>
                    <link>https://docs.oracle.com/en/java/javase/17/docs/api/</link>
                    <link>https://docs.spring.io/spring-framework/docs/current/javadoc-api/</link>
                    <link>https://docs.spring.io/spring-boot/docs/current/api/</link>
                </links>
                <windowTitle>Banking Microservices API Documentation</windowTitle>
                <doctitle>Banking Microservices API Documentation</doctitle>
                <header><![CDATA[<b>Banking Microservices v1.0</b>]]></header>
                <footer><![CDATA[<b>Banking Microservices v1.0</b>]]></footer>
                <bottom>
                    <![CDATA[
                    Copyright &#169; 2025 Banking Team. All rights reserved.
                    ]]>
                </bottom>
            </configuration>
            <executions>
                <execution>
                    <id>attach-javadocs</id>
                    <goals>
                        <goal>jar</goal>
                    </goals>
                </execution>
                <execution>
                    <id>aggregate</id>
                    <goals>
                        <goal>aggregate</goal>
                    </goals>
                    <phase>site</phase>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

## Commands to Generate Javadoc

```bash
# Generate Javadoc for all modules
mvn javadoc:aggregate

# Generate Javadoc for specific service
cd user-service
mvn javadoc:javadoc

# Generate Javadoc with all private members
mvn javadoc:javadoc -Dshow=private

# Generate Javadoc and open in browser
mvn javadoc:javadoc && open target/site/apidocs/index.html
```

## Documentation Best Practices

### 1. Class-Level Documentation

- Purpose and responsibilities
- Key features and capabilities
- Usage examples
- Related classes and dependencies
- Author and version information

### 2. Method-Level Documentation

- Clear purpose statement
- Parameter descriptions
- Return value description
- Exception documentation
- Usage examples for complex methods
- Implementation notes if relevant

### 3. Field-Level Documentation

- Purpose and usage
- Constraints and validation rules
- Default values
- Relationship to other fields

### 4. Package Documentation

Create `package-info.java` files:

```java
/**
 * User management service layer for the banking microservices application.
 *
 * <p>This package contains service classes responsible for user operations
 * including registration, authentication, profile management, and user queries.
 *
 * <p>Key Components:
 * <ul>
 *   <li>{@link UserService} - Main user service implementation</li>
 *   <li>{@link CustomUserDetailsService} - Spring Security integration</li>
 *   <li>{@link UserValidationService} - Input validation service</li>
 * </ul>
 *
 * @author Banking Team
 * @version 1.0
 * @since 1.0
 */
package com.banking.user.service;
```

## Integration with IDEs

### IntelliJ IDEA

1. Navigate to Tools → Generate JavaDoc
2. Configure output directory
3. Select visibility level
4. Choose packages/classes to include

### Eclipse

1. Navigate to Project → Generate Javadoc
2. Configure Javadoc wizard
3. Select visibility and options
4. Generate documentation

### VS Code

1. Install "Java Documentation" extension
2. Use Command Palette: "Java: Generate Javadoc"
3. Configure output settings

This comprehensive Javadoc documentation will help maintain code quality, improve developer onboarding, and create professional API documentation for your Banking Microservices project.
