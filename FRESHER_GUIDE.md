# 🎓 Banking Microservices - Fresher Guide

## 🚀 What You Need to Learn First

### 1. Basic Spring Boot Concepts

```java
@RestController  // This makes a class handle web requests
@Service        // This marks a class as business logic
@Repository     // This marks a class as data access
@Entity         // This marks a class as database table
```

### 2. Simple Authentication Flow

```
Step 1: User Login
POST /api/users/login
Body: {"username": "john@example.com", "password": "password123"}
Response: {"token": "eyJhbGciOiJIUzUxMiJ9...", "user": {...}}

Step 2: Use Token
GET /api/accounts
Headers: Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
Response: [{"id": 1, "balance": 1000}, {"id": 2, "balance": 500}]
```

### 3. Key Files to Understand

#### A. User Login (UserController.java)

```java
@PostMapping("/login")
public ResponseEntity<AuthResponseDto> loginUser(@RequestBody UserLoginDto loginDto) {
    // 1. Check if user exists
    // 2. Check if password is correct
    // 3. Create JWT token
    // 4. Return token to user
}
```

#### B. Token Validation (JwtAuthenticationFilter.java)

```java
@Override
protected void doFilterInternal(HttpServletRequest request, ...) {
    // 1. Get token from request header
    // 2. Check if token is valid
    // 3. If valid, let user access the endpoint
    // 4. If invalid, return error
}
```

#### C. Security Configuration (SecurityConfig.java)

```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) {
    return http
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/login", "/register").permitAll()  // No login needed
            .anyRequest().authenticated())                        // Login required
        .build();
}
```

## 🎯 Practice Tasks for Freshers

### Task 1: Understand the Login Flow

1. Look at `UserController.java` → `loginUser` method
2. Look at `UserService.java` → `loginUser` method
3. Look at `JwtUtil.java` → `generateToken` method
4. Trace how a token is created

### Task 2: Understand Token Validation

1. Look at `JwtAuthenticationFilter.java`
2. Understand how it extracts token from header
3. See how it validates the token
4. Notice how it sets user in SecurityContext

### Task 3: Test the API

```bash
# 1. Start all services
# 2. Register a user
curl -X POST http://localhost:8080/api/users/register \
-H "Content-Type: application/json" \
-d '{"username":"test@example.com","password":"password123","email":"test@example.com"}'

# 3. Login and get token
curl -X POST http://localhost:8080/api/users/login \
-H "Content-Type: application/json" \
-d '{"username":"test@example.com","password":"password123"}'

# 4. Use token to access protected endpoint
curl -X GET http://localhost:8080/api/users/profile \
-H "Authorization: Bearer YOUR_TOKEN_HERE"
```

## 🤔 Common Questions & Simple Answers

### Q: What is JWT?

**A:** JSON Web Token - like a digital ID card that proves who you are

### Q: Why do we hash passwords?

**A:** So even if someone steals the database, they can't see actual passwords

### Q: What is Spring Security?

**A:** A framework that handles login, logout, and protecting your APIs

### Q: What is API Gateway?

**A:** Like a reception desk - all requests go through it first

### Q: What is a microservice?

**A:** Instead of one big application, we split it into small independent services

## 📚 Learning Path

### Week 1: Basics

- Spring Boot basics
- REST APIs
- DTOs and Entities
- Basic Security

### Week 2: Authentication

- JWT concepts
- Login/Register flow
- Token validation
- Password hashing

### Week 3: Microservices

- Service communication
- Feign clients
- Configuration
- Testing

### Week 4: Advanced

- AOP (Aspect-Oriented Programming)
- Custom annotations
- Performance monitoring
- Error handling

## 🔧 Tools You Should Know

### IDE: IntelliJ IDEA or VS Code

### Database: H2 (for learning), MySQL (for production)

### Testing: Postman or curl

### Build Tool: Maven

### Version Control: Git

## 📝 Interview Prep

### Basic Questions:

1. Explain Spring Boot
2. What is REST API?
3. Difference between @Controller and @RestController
4. What is dependency injection?
5. Explain Spring Security basics

### Authentication Questions:

1. How does JWT work?
2. Why use JWT over sessions?
3. What is password hashing?
4. Explain authentication vs authorization
5. How do microservices communicate securely?

Remember: Start simple, practice with real code, and don't worry about advanced concepts until you master the basics! 🚀

---

## 🎯 **ADVANCED vs BEGINNER CONCEPTS**

### 🟢 **BEGINNER FRIENDLY** (Start Here!)

#### **1. Basic Spring Boot**

```java
@RestController    // Easy to understand
@Service          // Business logic
@Repository       // Database access
@Entity           // Database table mapping
```

#### **2. Simple REST APIs**

```java
@GetMapping("/users/{id}")
public User getUser(@PathVariable Long id) {
    return userService.findById(id);
}
```

#### **3. Basic DTOs**

```java
public class UserDto {
    private String username;
    private String email;
    // Simple data transfer
}
```

#### **4. Basic Authentication**

```java
@PostMapping("/login")
public String login(@RequestBody LoginRequest request) {
    // Check username/password
    return "success";
}
```

#### **5. Simple Database Operations**

```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
}
```

---

### 🟡 **INTERMEDIATE** (Learn After Basics)

#### **1. JWT Token Basics**

```java
// Understanding what JWT is (like a digital ID card)
// How to use tokens in headers
// Basic token validation
```

#### **2. Spring Security Basics**

```java
@EnableWebSecurity
public class SecurityConfig {
    // Basic security rules
    // Password encoding
    // Public vs protected endpoints
}
```

#### **3. Exception Handling**

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<String> handleUserNotFound(UserNotFoundException ex) {
        return ResponseEntity.notFound().build();
    }
}
```

#### **4. Basic Testing**

```java
@SpringBootTest
class UserServiceTest {
    @Test
    void shouldCreateUser() {
        // Simple test logic
    }
}
```

#### **5. Configuration Properties**

```properties
# application.properties
spring.datasource.url=jdbc:h2:mem:testdb
server.port=8081
```

---

### 🔴 **ADVANCED** (DON'T START HERE!)

#### **1. Aspect-Oriented Programming (AOP)**

```java
@Aspect
@Component
public class LoggingAspect {
    @Around("@annotation(LogExecution)")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) {
        // Complex cross-cutting concerns
        // Requires deep Spring knowledge
    }
}
```

**Why Advanced:** Requires understanding of proxies, bytecode manipulation, and cross-cutting concerns.

#### **2. Custom Annotations**

```java
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface LogPerformance {
    long warningThreshold() default 1000;
    // Meta-programming concepts
}
```

**Why Advanced:** Requires understanding of reflection, annotations processing, and meta-programming.

#### **3. Microservices Communication**

```java
@FeignClient(name = "account-service")
public interface AccountServiceClient {
    @GetMapping("/api/accounts/{id}")
    AccountDto getAccountById(@PathVariable Long id);
}
```

**Why Advanced:** Involves service discovery, load balancing, circuit breakers, and distributed systems concepts.

#### **4. Advanced Security Features**

```java
@PreAuthorize("hasRole('ADMIN') and @userService.isOwner(#userId, authentication.name)")
public void deleteUser(Long userId) {
    // Complex authorization logic
    // SpEL expressions
}
```

**Why Advanced:** Requires deep security knowledge, SpEL, and method-level security.

#### **5. Async Processing & Integration**

```java
@Async
@EventListener
public void handleUserRegistrationEvent(UserRegistrationEvent event) {
    // Async event processing
    // Requires understanding of threading, event-driven architecture
}
```

**Why Advanced:** Involves threading, event-driven patterns, and async programming.

#### **6. Inter-Service Token Propagation**

```java
@Component
public class FeignJwtInterceptor implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate requestTemplate) {
        // Complex token forwarding between services
        // Requires understanding of HTTP interceptors, request context
    }
}
```

**Why Advanced:** Involves HTTP interceptors, request context propagation, and distributed security.

#### **7. Complex Aspect Patterns**

```java
@Around("execution(* com.banking.*.service.*.*(..))")
public Object auditServiceCalls(ProceedingJoinPoint joinPoint) {
    // Complex pointcut expressions
    // Performance monitoring
    // Correlation ID management
}
```

**Why Advanced:** Requires understanding of AspectJ expressions, pointcuts, and advanced AOP patterns.

---

## 🎓 **LEARNING PATH FOR FRESHERS**

### **Phase 1: Foundation (2-3 weeks)**

1. Basic Spring Boot application
2. Simple REST controllers
3. Basic entities and repositories
4. H2 database setup
5. Simple DTOs and mappers

### **Phase 2: Authentication Basics (1-2 weeks)**

1. Understanding sessions vs tokens
2. Basic login/logout functionality
3. Password hashing basics
4. Simple security configuration

### **Phase 3: REST API Mastery (2 weeks)**

1. CRUD operations
2. Validation annotations
3. Exception handling
4. Response entities and status codes

### **Phase 4: Intermediate Spring (3-4 weeks)**

1. Profiles and configuration
2. Basic testing with JUnit
3. Service layer patterns
4. Transaction management basics

### **Phase 5: Advanced Concepts (Only after mastering above)**

1. Microservices basics
2. API Gateway concepts
3. Service discovery
4. Inter-service communication

## ⚠️ **WHAT TO AVOID AS A FRESHER**

### **Don't Start With:**

- ❌ AOP and custom annotations
- ❌ Complex security configurations
- ❌ Microservices architecture
- ❌ Async processing and events
- ❌ Custom interceptors and filters
- ❌ Advanced testing patterns
- ❌ Performance optimization
- ❌ Distributed tracing

### **Focus On:**

- ✅ Basic CRUD operations
- ✅ Simple REST APIs
- ✅ Basic authentication
- ✅ Understanding Spring Boot basics
- ✅ Database operations
- ✅ Request/Response handling

## 💡 **FRESHER-FRIENDLY PROJECT FEATURES**

### **What You Can Explain Easily:**

1. **User Registration/Login**: Simple form submission
2. **CRUD Operations**: Create, Read, Update, Delete users/accounts
3. **Basic Security**: Username/password validation
4. **REST APIs**: GET, POST, PUT, DELETE endpoints
5. **Database**: Simple entity relationships

### **What's Too Complex for Freshers:**

1. **AOP Logging**: Cross-cutting concerns, aspect weaving
2. **JWT Token Internals**: Token signing, validation algorithms
3. **Microservices Communication**: Service discovery, load balancing
4. **Advanced Security**: Method-level security, SpEL expressions
5. **Performance Monitoring**: Execution time tracking, thresholds
6. **Async Processing**: Threading, event-driven architecture

---

## 📝 **INTERVIEW PREPARATION FOCUS**

### **Beginner Level Questions:**

- What is Spring Boot?
- Explain REST API
- What is dependency injection?
- Difference between @Controller and @RestController
- What is JPA?

### **Intermediate Level Questions:**

- How does authentication work?
- What is JWT?
- Explain Spring Security basics
- What are microservices?
- How do you handle exceptions?

### **Advanced Level Questions (Only if experienced):**

- Explain AOP and its use cases
- How do microservices communicate securely?
- What is distributed tracing?
- Explain async processing in Spring
- Performance optimization techniques

Remember: **Master the basics first!** Don't jump to advanced concepts until you're comfortable with Spring Boot fundamentals. 🚀
