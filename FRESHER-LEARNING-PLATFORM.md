# 🎓 Banking Microservices - Complete Learning Platform for Freshers

Welcome to your Spring Boot Microservices learning journey! This project is designed to teach you real-world enterprise application development step by step.

## 🚀 Learning Path - Start Here!

### Phase 1: Foundation (Week 1-2)

- [Understanding the Basics](#understanding-the-basics)
- [Setting Up Your Environment](#setting-up-your-environment)
- [Running Your First Service](#running-your-first-service)

### Phase 2: Core Concepts (Week 3-4)

- [Understanding Microservices](#understanding-microservices)
- [Working with APIs](#working-with-apis)
- [Database Operations](#database-operations)

### Phase 3: Advanced Features (Week 5-6)

- [Security and Authentication](#security-and-authentication)
- [Service Communication](#service-communication)
- [Logging and Monitoring](#logging-and-monitoring)

### Phase 4: Real-World Skills (Week 7-8)

- [Testing Your Code](#testing-your-code)
- [Deploying Applications](#deploying-applications)
- [Best Practices](#best-practices)

---

## Understanding the Basics

### What is This Project?

This is a **Banking Application** built using **Microservices Architecture**. Think of it like this:

```
🏦 Banking App = Multiple Small Applications Working Together

📱 Mobile App → 🌐 API Gateway → 👤 User Service
                                ↳ 💰 Account Service
                                ↳ 💳 Transaction Service
```

### Key Concepts for Freshers

#### 1. What is a Microservice?

Instead of one big application, we have many small applications:

- **User Service**: Handles user registration, login
- **Account Service**: Manages bank accounts
- **Transaction Service**: Processes money transfers
- **API Gateway**: The front door for all requests

#### 2. Why Microservices?

```java
// ❌ Monolithic (Old Way)
// One big application - if one part breaks, everything breaks

// ✅ Microservices (Modern Way)
// Many small applications - if one breaks, others keep working
```

---

## Setting Up Your Environment

### Step 1: Prerequisites

Make sure you have:

- Java 17+
- Maven 3.6+
- Your favorite IDE (IntelliJ IDEA recommended)
- Postman (for testing APIs)

### Step 2: Clone and Explore

```bash
# Navigate to the project
cd banking-microservices

# Look at the structure
ls -la
# You'll see: user-service, account-service, transaction-service, etc.
```

### Step 3: Understand the Project Structure

```
banking-microservices/
├── eureka-server/          # 📍 Service Discovery (finds other services)
├── api-gateway/           # 🚪 Entry point for all requests
├── user-service/          # 👤 User management
├── account-service/       # 💰 Account operations
├── transaction-service/   # 💳 Money transfers
└── logging-service/       # 📝 Centralized logging
```

---

## Running Your First Service

### Easy Start Script

We've made it super easy for you:

```bash
# Start all services with one command!
./start-services.sh
```

### Manual Start (For Learning)

If you want to understand what's happening:

```bash
# Step 1: Start Service Discovery (so services can find each other)
cd eureka-server
mvn spring-boot:run

# Step 2: Start API Gateway (the front door)
cd ../api-gateway
mvn spring-boot:run

# Step 3: Start User Service
cd ../user-service
mvn spring-boot:run
```

### Verify Everything is Working

Open your browser:

- [http://localhost:8761](http://localhost:8761) - Eureka (Service Registry)
- [http://localhost:8080](http://localhost:8080) - API Gateway
- [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html) - User Service API Docs

---

## Understanding Microservices

### Service Communication

Here's how our services talk to each other:

```java
// 🎓 SIMPLE EXAMPLE: When you create an account

// Step 1: User calls API Gateway
POST http://localhost:8080/api/accounts
Headers: Authorization: Bearer <your-jwt-token>

// Step 2: API Gateway routes to Account Service
// Step 3: Account Service verifies user exists by calling User Service
// Step 4: Account Service creates account in its database
// Step 5: Response travels back through gateway to user
```

### Each Service Has Its Own Database

```
👤 User Service → 🗄️ User Database (H2)
💰 Account Service → 🗄️ Account Database (H2)
💳 Transaction Service → 🗄️ Transaction Database (H2)
```

This is called "Database per Service" pattern.

---

## Working with APIs

### Your First API Call

#### 1. Register a User

```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "username": "john@example.com",
    "password": "password123",
    "phoneNumber": "1234567890"
  }'
```

#### 2. Login and Get Token

```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john@example.com",
    "password": "password123"
  }'
```

#### 3. Use Token to Create Account

```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE" \
  -d '{
    "accountType": "SAVINGS",
    "initialBalance": 1000.00
  }'
```

### Understanding HTTP Status Codes

```java
200 OK          // ✅ Everything worked
201 CREATED     // ✅ New resource created
400 BAD REQUEST // ❌ You sent invalid data
401 UNAUTHORIZED // ❌ You need to login
404 NOT FOUND   // ❌ Resource doesn't exist
500 SERVER ERROR // ❌ Something broke on our end
```

---

## Database Operations

### Understanding JPA and Entities

#### Entity Example (User.java)

```java
@Entity  // 🏷️ This class represents a database table
@Table(name = "users")
public class User {

    @Id  // 🔑 Primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)  // 📧 Unique constraint
    private String username;

    @Column(nullable = false)  // ⚠️ Required field
    private String password;

    // Constructors, getters, setters...
}
```

#### Repository Example (UserRepository.java)

```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // 🎓 MAGIC: Spring automatically creates these methods!
    Optional<User> findByUsername(String username);
    List<User> findByFirstName(String firstName);
    boolean existsByUsername(String username);

    // You can also write custom queries:
    @Query("SELECT u FROM User u WHERE u.phoneNumber = ?1")
    Optional<User> findByPhoneNumber(String phoneNumber);
}
```

### Database Relationships

```java
// One User can have Many Accounts
@Entity
public class User {
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Account> accounts = new ArrayList<>();
}

@Entity
public class Account {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}
```

---

## Security and Authentication

### How JWT Authentication Works

```java
// 🎓 SIMPLE EXPLANATION:

// Step 1: User logs in with username/password
POST /api/users/login
Body: {"username": "john@example.com", "password": "password123"}

// Step 2: Server verifies credentials and creates JWT token
Response: {"token": "eyJhbGciOiJIUzUxMiJ9...", "user": {...}}

// Step 3: User includes token in all future requests
GET /api/accounts
Headers: Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...

// Step 4: Server validates token and allows access
```

### Understanding Spring Security Filter Chain

```java
// 🎓 WHAT HAPPENS WHEN YOU MAKE A REQUEST:

1. Request arrives at JwtAuthenticationFilter
   ↓
2. Filter extracts JWT token from Authorization header
   ↓
3. Filter validates token using JwtUtil
   ↓
4. If valid, user info is set in SecurityContext
   ↓
5. Request proceeds to controller
   ↓
6. Controller method executes
   ↓
7. Response is returned
```

### Role-Based Access Control

```java
@PreAuthorize("hasRole('ADMIN')")  // 🔒 Only admins can access
public ResponseEntity<List<User>> getAllUsers() {
    // Admin-only functionality
}

@PreAuthorize("hasRole('CUSTOMER')")  // 👤 Only customers can access
public ResponseEntity<List<Account>> getMyAccounts() {
    // Customer functionality
}
```

---

## Service Communication

### Using OpenFeign for Inter-Service Calls

```java
// 🎓 HOW ACCOUNT SERVICE TALKS TO USER SERVICE

@FeignClient(name = "user-service")  // 📞 Points to User Service
public interface UserServiceClient {

    @GetMapping("/api/users/{userId}")
    UserResponseDto getUser(@PathVariable Long userId);

    @GetMapping("/api/users/validate")
    boolean validateUser(@RequestParam String username);
}

// In Account Service:
@Service
public class AccountService {

    private final UserServiceClient userServiceClient;

    public AccountResponseDto createAccount(CreateAccountDto dto) {
        // ✅ Verify user exists before creating account
        UserResponseDto user = userServiceClient.getUser(dto.getUserId());

        if (user == null) {
            throw new UserNotFoundException("User not found");
        }

        // Create account...
    }
}
```

### Circuit Breaker Pattern (Advanced)

```java
// 🎓 WHAT IF USER SERVICE IS DOWN?

@CircuitBreaker(name = "user-service", fallbackMethod = "fallbackGetUser")
public UserResponseDto getUser(Long userId) {
    return userServiceClient.getUser(userId);
}

// Fallback method when service is unavailable
public UserResponseDto fallbackGetUser(Long userId, Exception ex) {
    SimpleLogger.error("User service unavailable, using fallback");
    return UserResponseDto.builder()
        .id(userId)
        .firstName("Unknown")
        .lastName("User")
        .build();
}
```

---

## Logging and Monitoring

### Simple Logging for Freshers

We've simplified logging to make it beginner-friendly:

```java
// 🎓 SIMPLE LOGGING - NO COMPLEX ANNOTATIONS!

@RestController
public class UserController {

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDto> registerUser(@RequestBody UserRegistrationDto dto) {
        SimpleLogger.info("Starting user registration for: " + dto.getUsername());

        try {
            AuthResponseDto response = userService.registerUser(dto);
            SimpleLogger.info("User registration successful for: " + dto.getUsername());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            SimpleLogger.error("User registration failed: " + e.getMessage());
            throw e;
        }
    }
}
```

### Enhanced Logging with Central Service

```java
// 🎓 ADVANCED: Logs are sent to central logging service automatically

public class EnhancedSimpleLogger {

    public static void info(String message) {
        // 1. Log to console (for development)
        System.out.println("[INFO] " + message);

        // 2. Log to file (for local storage)
        fileLogger.info(message);

        // 3. Send to central logging service (for monitoring)
        sendToCentralLogging("INFO", message);
    }
}
```

---

## Testing Your Code

### Unit Testing Example

```java
// 🎓 TESTING USER SERVICE

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldRegisterNewUser() {
        // Given
        UserRegistrationDto dto = UserRegistrationDto.builder()
            .username("test@example.com")
            .password("password123")
            .firstName("Test")
            .lastName("User")
            .build();

        when(userRepository.existsByUsername(dto.getUsername()))
            .thenReturn(false);

        // When
        AuthResponseDto response = userService.registerUser(dto);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getUser().getUsername()).isEqualTo("test@example.com");
        verify(userRepository).save(any(User.class));
    }
}
```

### Integration Testing

```java
// 🎓 TESTING THE WHOLE FLOW

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void shouldRegisterAndLoginUser() {
        // Register user
        UserRegistrationDto registrationDto = // ... create dto
        ResponseEntity<AuthResponseDto> registerResponse =
            restTemplate.postForEntity("/api/users/register", registrationDto, AuthResponseDto.class);

        assertThat(registerResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Login user
        UserLoginDto loginDto = // ... create login dto
        ResponseEntity<AuthResponseDto> loginResponse =
            restTemplate.postForEntity("/api/users/login", loginDto, AuthResponseDto.class);

        assertThat(loginResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(loginResponse.getBody().getToken()).isNotNull();
    }
}
```

---

## Common Patterns and Best Practices

### DTO Pattern (Data Transfer Objects)

```java
// 🎓 WHY DO WE USE DTOs?

// ❌ BAD: Exposing entity directly
@GetMapping("/users/{id}")
public User getUser(@PathVariable Long id) {
    return userService.findById(id);  // Exposes password, internal fields!
}

// ✅ GOOD: Using DTO to control what data is exposed
@GetMapping("/users/{id}")
public UserResponseDto getUser(@PathVariable Long id) {
    User user = userService.findById(id);
    return UserMapper.toResponseDto(user);  // Only safe fields
}

// Response DTO - only safe fields
public class UserResponseDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String username;
    // No password field!
}
```

### Exception Handling

```java
// 🎓 GLOBAL EXCEPTION HANDLER

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException e) {
        ErrorResponse error = ErrorResponse.builder()
            .message(e.getMessage())
            .statusCode(404)
            .timestamp(LocalDateTime.now())
            .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidation(ValidationException e) {
        // Handle validation errors...
    }
}
```

### Service Layer Pattern

```java
// 🎓 SEPARATION OF CONCERNS

@RestController  // 🌐 Handles HTTP requests/responses
public class UserController {

    private final UserService userService;  // 📞 Delegates business logic

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDto> registerUser(@RequestBody UserRegistrationDto dto) {
        AuthResponseDto response = userService.registerUser(dto);  // Business logic in service
        return ResponseEntity.ok(response);
    }
}

@Service  // 🧠 Contains business logic
public class UserService {

    private final UserRepository userRepository;  // 📞 Delegates data access

    public AuthResponseDto registerUser(UserRegistrationDto dto) {
        // Business validation
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new UserAlreadyExistsException("User already exists");
        }

        // Business logic
        User user = mapToEntity(dto);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        User savedUser = userRepository.save(user);  // Data access via repository

        return mapToResponseDto(savedUser);
    }
}

@Repository  // 🗄️ Handles data access
public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByUsername(String username);
}
```

---

## Practice Exercises for Freshers

### Beginner Exercises

#### Exercise 1: Add Phone Number Validation

```java
// Task: Add validation to ensure phone numbers are exactly 10 digits

@Entity
public class User {
    // Add validation annotation here
    private String phoneNumber;
}
```

#### Exercise 2: Create a "Get User Profile" Endpoint

```java
// Task: Create an endpoint that returns current user's profile

@GetMapping("/profile")
public ResponseEntity<UserResponseDto> getMyProfile() {
    // Get current user from SecurityContext
    // Return user profile
}
```

#### Exercise 3: Add Account Balance Validation

```java
// Task: Ensure initial balance is at least $10 for savings accounts

public AccountResponseDto createAccount(CreateAccountDto dto) {
    // Add validation logic here
}
```

### Intermediate Exercises

#### Exercise 4: Implement Account Search

```java
// Task: Add endpoint to search accounts by account type

@GetMapping("/search")
public ResponseEntity<List<AccountResponseDto>> searchAccounts(
    @RequestParam AccountType accountType) {
    // Implement search logic
}
```

#### Exercise 5: Add Transaction History Pagination

```java
// Task: Add pagination to transaction history

@GetMapping("/accounts/{accountId}/transactions")
public ResponseEntity<Page<TransactionResponseDto>> getTransactionHistory(
    @PathVariable Long accountId,
    @PageableDefault(size = 20) Pageable pageable) {
    // Implement with pagination
}
```

### Advanced Exercises

#### Exercise 6: Implement Account Freezing

```java
// Task: Add ability for admins to freeze/unfreeze accounts

@PutMapping("/accounts/{accountId}/freeze")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<Void> freezeAccount(@PathVariable Long accountId) {
    // Implement account freezing logic
}
```

#### Exercise 7: Add Transaction Limits

```java
// Task: Implement daily transaction limits for different account types

public class TransactionService {
    public TransactionResponseDto processTransaction(TransactionRequestDto dto) {
        // Check daily limits before processing
        // Implement limit checking logic
    }
}
```

---

## Helpful Commands and Scripts

### Development Commands

```bash
# Build all services
mvn clean install

# Start specific service
cd user-service && mvn spring-boot:run

# Run tests
mvn test

# Generate test coverage report
mvn jacoco:report
```

### Database Commands

```bash
# Access H2 database console
# URL: http://localhost:8081/h2-console
# JDBC URL: jdbc:h2:mem:userdb
# Username: sa
# Password: (leave empty)
```

### Docker Commands (Advanced)

```bash
# Build and run with Docker
docker-compose up

# View logs
docker-compose logs -f user-service

# Stop all services
docker-compose down
```

---

## Troubleshooting Guide

### Common Issues for Freshers

#### Issue 1: Service Won't Start

```
Error: Port 8081 already in use

Solution:
1. Check what's running on port: lsof -i :8081
2. Kill the process: kill -9 <PID>
3. Or change port in application.yml
```

#### Issue 2: Authentication Fails

```
Error: 401 Unauthorized

Solution:
1. Make sure you're including the JWT token
2. Check token format: "Bearer <token>"
3. Verify token hasn't expired
```

#### Issue 3: Service Discovery Not Working

```
Error: Service not found

Solution:
1. Make sure Eureka server is running first
2. Check application name in application.yml
3. Wait 30 seconds for service registration
```

### Debugging Tips

```java
// 🎓 DEBUGGING TIPS FOR FRESHERS

// 1. Add logging to understand flow
SimpleLogger.info("Request received: " + requestData);
SimpleLogger.info("Processing step 1...");
SimpleLogger.info("Result: " + result);

// 2. Use debugger breakpoints in your IDE
// Set breakpoints on first line of methods

// 3. Check HTTP status codes
// 200 = Success, 400 = Bad Request, 401 = Unauthorized, 500 = Server Error

// 4. Validate JSON format
// Use online JSON validators or Postman

// 5. Check database state
// Use H2 console to see what's in database
```

---

## What's Next?

### After Mastering This Project

1. **Learn about Message Queues** (RabbitMQ, Apache Kafka)
2. **Explore Cloud Deployment** (AWS, Azure, Google Cloud)
3. **Advanced Security** (OAuth2, RBAC, API Rate Limiting)
4. **Performance Optimization** (Caching, Database Indexing)
5. **Monitoring & Observability** (Prometheus, Grafana, Zipkin)

### Recommended Reading

- Spring Boot Documentation
- Microservices Patterns by Chris Richardson
- Clean Code by Robert Martin
- Spring Security Reference Documentation

### Practice Projects

- E-commerce Microservices
- Social Media Platform
- Inventory Management System
- Hotel Booking System

---

## Support and Resources

### Getting Help

1. Check this documentation first
2. Look at existing code examples in the project
3. Search for error messages online
4. Ask experienced developers on your team

### Useful Links

- [Spring Boot Guides](https://spring.io/guides)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [Microservices.io](https://microservices.io/)
- [Baeldung Spring Tutorials](https://www.baeldung.com/spring-tutorial)

---

**Remember**: Learning takes time. Don't worry if you don't understand everything at once. Start with the basics, practice regularly, and gradually move to advanced topics. Every expert was once a beginner! 🚀

Happy Coding! 💻✨
