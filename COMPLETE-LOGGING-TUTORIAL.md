# 🎓 COMPLETE LOGGING TUTORIAL - From Basics to Central Logging

## 📚 Table of Contents

1. [New Simplified Logging](#1-new-simplified-logging)
2. [Central Logging Concepts](#2-central-logging-concepts)
3. [Hands-on Examples](#3-hands-on-examples)
4. [Central Logging Implementation](#4-central-logging-implementation)
5. [Best Practices](#5-best-practices)

---

## 1. 🚀 New Simplified Logging

### 🎯 What We Built

We replaced complex AOP-based logging with a simple, fresher-friendly `SimpleLogger` utility class.

### 📖 Core Concepts

#### **A. Basic Logging Methods**

```java
// Simple info message
SimpleLogger.info("User account created successfully");

// Warning message
SimpleLogger.warn("Account balance is getting low");

// Error message
SimpleLogger.error("Payment processing failed");
```

#### **B. Method Lifecycle Tracking**

```java
public UserResponseDto createUser(UserCreationDto userDto) {
    // 1. Log method start
    SimpleLogger.methodStart("UserService", "createUser", userDto.getEmail());

    long startTime = SimpleLogger.startTimer();

    try {
        // Your business logic here
        User user = userRepository.save(newUser);

        // 2. Log success
        long duration = System.currentTimeMillis() - startTime;
        SimpleLogger.methodSuccess("UserService", "createUser", duration, user.getId());

        return userMapper.toResponseDto(user);

    } catch (Exception e) {
        // 3. Log error
        long duration = System.currentTimeMillis() - startTime;
        SimpleLogger.methodError("UserService", "createUser", duration, e);
        throw e;
    }
}
```

#### **C. Banking-Specific Events**

```java
// Log important banking events
SimpleLogger.bankingEvent("ACCOUNT_CREATED", "john.doe", "New savings account opened");
SimpleLogger.bankingEvent("MONEY_TRANSFER", "jane.smith", "Transfer of $500 to account 12345");
SimpleLogger.bankingEvent("LOGIN_SUCCESS", "bob.wilson", "User logged in from mobile app");
```

#### **D. Automatic Sensitive Data Protection**

```java
// Automatically masks sensitive information
String creditCard = "4532-1234-5678-9012";
SimpleLogger.info("Processing payment: " + SimpleLogger.maskSensitiveData(creditCard));
// Output: "ℹ️  Processing payment: [4532-1234-5678-9012]"

String password = "mySecretPassword123";
SimpleLogger.info("User data: " + SimpleLogger.maskSensitiveData(password));
// Output: "ℹ️  User data: [[PASSWORD_MASKED]]"
```

### 🔧 How to Use in Controllers

```java
@RestController
@RequestMapping("/api/users")
public class UserController {

    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserCreationDto userDto) {
        // Log HTTP request
        SimpleLogger.info("HTTP Request: POST /api/users - Email: " +
                         SimpleLogger.maskSensitiveData(userDto.getEmail()));

        try {
            UserResponseDto user = userService.createUser(userDto);

            // Log success response
            SimpleLogger.info("HTTP Response: 201 CREATED - User created with ID: " + user.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(user);

        } catch (Exception e) {
            // Log error response
            SimpleLogger.error("HTTP Response: ERROR - Failed to create user: " + e.getMessage());
            throw e;
        }
    }
}
```

### 🔧 How to Use in Services

```java
@Service
public class AccountService {

    public AccountResponseDto createAccount(AccountCreationDto creationDto) {
        SimpleLogger.methodStart("AccountService", "createAccount", creationDto.getUserId());

        long startTime = SimpleLogger.startTimer();

        try {
            // Business logic
            Account account = new Account();
            account.setUserId(creationDto.getUserId());
            account.setAccountType(creationDto.getAccountType());
            account.setBalance(creationDto.getInitialDeposit());

            Account savedAccount = accountRepository.save(account);

            // Log banking event
            SimpleLogger.bankingEvent("ACCOUNT_CREATED",
                                    String.valueOf(creationDto.getUserId()),
                                    "New " + creationDto.getAccountType() + " account");

            long duration = System.currentTimeMillis() - startTime;
            SimpleLogger.methodSuccess("AccountService", "createAccount", duration, savedAccount.getId());

            return accountMapper.toResponseDto(savedAccount);

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            SimpleLogger.methodError("AccountService", "createAccount", duration, e);
            throw e;
        }
    }
}
```

---

## 2. 🌐 Central Logging Concepts

### 🎯 What is Central Logging?

Central logging means collecting logs from all microservices in one place for easier monitoring, debugging, and analysis.

### 🏗️ Architecture Overview

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   User Service  │    │ Account Service │    │Transaction Svc  │
│                 │    │                 │    │                 │
│ SimpleLogger    │    │ SimpleLogger    │    │ SimpleLogger    │
│      ↓          │    │      ↓          │    │      ↓          │
│   Logback       │    │   Logback       │    │   Logback       │
└─────────┬───────┘    └─────────┬───────┘    └─────────┬───────┘
          │                      │                      │
          └──────────────────────┼──────────────────────┘
                                 ↓
                    ┌─────────────────────────┐
                    │    Central Log Store    │
                    │                         │
                    │  • ELK Stack (Elastic)  │
                    │  • Fluentd              │
                    │  • File-based           │
                    │  • Database             │
                    └─────────────────────────┘
                                 ↓
                    ┌─────────────────────────┐
                    │   Log Analysis Tools    │
                    │                         │
                    │  • Kibana Dashboard     │
                    │  • Grafana              │
                    │  • Custom Analytics     │
                    └─────────────────────────┘
```

### 🛠️ Central Logging Benefits

1. **🔍 Unified View**: See logs from all services in one place
2. **🔗 Trace Requests**: Follow a transaction across multiple services
3. **📊 Analytics**: Analyze patterns, errors, and performance
4. **🚨 Alerting**: Set up alerts for critical issues
5. **🐛 Debugging**: Easier troubleshooting of distributed systems

---

## 3. 🏃‍♂️ Hands-on Examples

### Example 1: Simple Service Method with Logging

```java
@Service
public class TransactionService {

    public TransactionResponseDto processTransfer(TransferRequestDto request) {
        // Start logging
        SimpleLogger.methodStart("TransactionService", "processTransfer",
                                request.getFromAccountId(), request.getToAccountId());

        long startTime = SimpleLogger.startTimer();

        try {
            // Step 1: Validate accounts
            SimpleLogger.info("Validating source and destination accounts");
            validateAccounts(request.getFromAccountId(), request.getToAccountId());

            // Step 2: Check balance
            SimpleLogger.info("Checking account balance for transfer");
            checkSufficientBalance(request.getFromAccountId(), request.getAmount());

            // Step 3: Process transfer
            SimpleLogger.info("Processing money transfer");
            Transaction transaction = executeTransfer(request);

            // Step 4: Log banking event
            SimpleLogger.bankingEvent("MONEY_TRANSFER",
                                    String.valueOf(request.getFromAccountId()),
                                    "Transfer of $" + request.getAmount() + " to account " + request.getToAccountId());

            // Success logging
            long duration = System.currentTimeMillis() - startTime;
            SimpleLogger.methodSuccess("TransactionService", "processTransfer", duration, transaction.getId());

            return transactionMapper.toResponseDto(transaction);

        } catch (InsufficientBalanceException e) {
            long duration = System.currentTimeMillis() - startTime;
            SimpleLogger.methodError("TransactionService", "processTransfer", duration, e);
            SimpleLogger.warn("Transfer failed due to insufficient balance");
            throw e;

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            SimpleLogger.methodError("TransactionService", "processTransfer", duration, e);
            throw e;
        }
    }
}
```

### Example 2: Controller with HTTP Logging

```java
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @PostMapping("/{id}/credit")
    public ResponseEntity<AccountResponseDto> creditAccount(
            @PathVariable Long id,
            @Valid @RequestBody BalanceUpdateDto updateDto) {

        // Log HTTP request with sensitive data masking
        SimpleLogger.info("HTTP Request: POST /api/accounts/" + id + "/credit - Amount: " +
                         SimpleLogger.maskSensitiveData(updateDto.getAmount().toString()));

        try {
            AccountResponseDto account = accountService.credit(id, updateDto.getAmount());

            // Log successful HTTP response
            SimpleLogger.info("HTTP Response: 200 OK - Account credited successfully");
            SimpleLogger.bankingEvent("ACCOUNT_CREDITED", String.valueOf(id),
                                    "Account credited with amount");

            return ResponseEntity.ok(account);

        } catch (AccountNotFoundException e) {
            SimpleLogger.error("HTTP Response: 404 NOT FOUND - Account not found: " + e.getMessage());
            throw e;

        } catch (Exception e) {
            SimpleLogger.error("HTTP Response: 500 ERROR - Failed to credit account: " + e.getMessage());
            throw e;
        }
    }
}
```

### Example 3: Performance Monitoring

```java
@Service
public class UserService {

    public List<UserResponseDto> getAllUsers() {
        SimpleLogger.methodStart("UserService", "getAllUsers");

        // Start performance timer
        long startTime = SimpleLogger.startTimer();

        try {
            List<User> users = userRepository.findAll();

            // Check if operation is slow
            long duration = System.currentTimeMillis() - startTime;
            if (duration > 2000) {
                SimpleLogger.warn("Slow operation detected: getAllUsers took " + duration + "ms");
            }

            SimpleLogger.methodSuccess("UserService", "getAllUsers", duration, users.size() + " users");

            return users.stream()
                       .map(userMapper::toResponseDto)
                       .collect(Collectors.toList());

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            SimpleLogger.methodError("UserService", "getAllUsers", duration, e);
            throw e;
        }
    }
}
```

---

## 4. 🏢 Central Logging Implementation

### Option 1: File-Based Central Logging (Simple)

#### Step 1: Configure Logback for Each Service

Create `src/main/resources/logback-spring.xml` in each service:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <!-- Console output for development -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level [%logger{36}] - %msg%n</pattern>
        </encoder>
    </appender>

    <!-- File output for central logging -->
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/${spring.application.name}.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>logs/${spring.application.name}.%d{yyyy-MM-dd}.%i.gz</fileNamePattern>
            <maxFileSize>100MB</maxFileSize>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
        <encoder class="net.logstash.logback.encoder.LoggingEventCompositeJsonEncoder">
            <providers>
                <timestamp/>
                <version/>
                <logLevel/>
                <loggerName/>
                <message/>
                <mdc/>
                <arguments/>
                <stackTrace/>
                <pattern>
                    <pattern>
                        {
                            "service": "${spring.application.name}",
                            "timestamp": "%d{yyyy-MM-dd'T'HH:mm:ss.SSS'Z'}",
                            "level": "%level",
                            "logger": "%logger",
                            "message": "%message",
                            "thread": "%thread"
                        }
                    </pattern>
                </pattern>
            </providers>
        </encoder>
    </appender>

    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="FILE"/>
    </root>
</configuration>
```

#### Step 2: Add Required Dependencies

Add to each service's `pom.xml`:

```xml
<!-- JSON Logging -->
<dependency>
    <groupId>net.logstash.logback</groupId>
    <artifactId>logstash-logback-encoder</artifactId>
    <version>7.3</version>
</dependency>
```

#### Step 3: Configure Application Properties

In each service's `application.yml`:

```yaml
spring:
  application:
    name: user-service # Change per service

logging:
  level:
    com.banking: INFO
    org.springframework.security: DEBUG
  pattern:
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level [%logger{36}] - %msg%n"
```

### Option 2: ELK Stack (Advanced)

#### Architecture

```
Services → Filebeat → Logstash → Elasticsearch → Kibana
```

#### Step 1: Docker Compose for ELK Stack

Create `docker-compose-elk.yml`:

```yaml
version: "3.8"
services:
  elasticsearch:
    image: docker.elastic.co/elasticsearch/elasticsearch:8.8.0
    container_name: elasticsearch
    environment:
      - discovery.type=single-node
      - xpack.security.enabled=false
    ports:
      - "9200:9200"
    volumes:
      - elasticsearch_data:/usr/share/elasticsearch/data

  kibana:
    image: docker.elastic.co/kibana/kibana:8.8.0
    container_name: kibana
    ports:
      - "5601:5601"
    environment:
      - ELASTICSEARCH_HOSTS=http://elasticsearch:9200
    depends_on:
      - elasticsearch

  logstash:
    image: docker.elastic.co/logstash/logstash:8.8.0
    container_name: logstash
    volumes:
      - ./logstash/pipeline:/usr/share/logstash/pipeline
      - ./logs:/logs
    ports:
      - "5044:5044"
    depends_on:
      - elasticsearch

volumes:
  elasticsearch_data:
```

#### Step 2: Logstash Configuration

Create `logstash/pipeline/logstash.conf`:

```ruby
input {
  file {
    path => "/logs/*.log"
    start_position => "beginning"
    codec => "json"
  }
}

filter {
  # Parse banking events
  if [message] =~ "BANKING_EVENT" {
    grok {
      match => { "message" => "🏦 BANKING_EVENT: %{WORD:event_type} \| User: %{DATA:user_id} \| %{GREEDYDATA:event_description}" }
    }
    mutate {
      add_tag => ["banking_event"]
    }
  }

  # Parse method executions
  if [message] =~ "STARTING:" {
    grok {
      match => { "message" => "🚀 STARTING: %{DATA:service_method}" }
    }
    mutate {
      add_tag => ["method_start"]
    }
  }

  if [message] =~ "SUCCESS:" {
    grok {
      match => { "message" => "✅ SUCCESS: %{DATA:service_method} completed in %{NUMBER:duration_ms}ms" }
    }
    mutate {
      add_tag => ["method_success"]
      convert => { "duration_ms" => "integer" }
    }
  }

  # Add correlation ID (if available)
  if [mdc][correlationId] {
    mutate {
      add_field => { "correlation_id" => "%{[mdc][correlationId]}" }
    }
  }
}

output {
  elasticsearch {
    hosts => ["elasticsearch:9200"]
    index => "banking-logs-%{+YYYY.MM.dd}"
  }

  stdout {
    codec => rubydebug
  }
}
```

### Option 3: Simple Database Logging

#### Create Log Repository

```java
@Entity
@Table(name = "application_logs")
public class ApplicationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "service_name")
    private String serviceName;

    @Column(name = "log_level")
    private String logLevel;

    @Column(name = "message", columnDefinition = "TEXT")
    private String message;

    @Column(name = "timestamp")
    private LocalDateTime timestamp;

    @Column(name = "correlation_id")
    private String correlationId;

    // Getters and setters
}

@Repository
public interface ApplicationLogRepository extends JpaRepository<ApplicationLog, Long> {
    List<ApplicationLog> findByServiceNameAndTimestampBetween(
        String serviceName,
        LocalDateTime start,
        LocalDateTime end
    );

    List<ApplicationLog> findByCorrelationId(String correlationId);
}
```

#### Enhanced SimpleLogger with Database Support

```java
@Component
@Slf4j
public class DatabaseLogger {

    @Autowired
    private ApplicationLogRepository logRepository;

    public static void logToDatabase(String serviceName, String level, String message) {
        ApplicationLog log = new ApplicationLog();
        log.setServiceName(serviceName);
        log.setLogLevel(level);
        log.setMessage(message);
        log.setTimestamp(LocalDateTime.now());
        log.setCorrelationId(getCurrentCorrelationId());

        // Async save to avoid blocking main thread
        CompletableFuture.runAsync(() -> {
            try {
                logRepository.save(log);
            } catch (Exception e) {
                log.error("Failed to save log to database", e);
            }
        });
    }

    private static String getCurrentCorrelationId() {
        // Extract from MDC or generate new one
        return MDC.get("correlationId") != null ?
               MDC.get("correlationId") :
               UUID.randomUUID().toString();
    }
}
```

---

## 5. 🏆 Best Practices

### 🔒 Security Best Practices

```java
// ✅ Good - Mask sensitive data
SimpleLogger.info("Processing payment for card: " +
                 SimpleLogger.maskSensitiveData(creditCardNumber));

// ❌ Bad - Exposing sensitive data
SimpleLogger.info("Processing payment for card: " + creditCardNumber);
```

### 📊 Performance Best Practices

```java
// ✅ Good - Log timing for important operations
long startTime = SimpleLogger.startTimer();
try {
    // Business logic
    result = processComplexOperation();
    SimpleLogger.endTimer("MyService", "processComplexOperation", startTime);
} catch (Exception e) {
    SimpleLogger.endTimer("MyService", "processComplexOperation", startTime);
    throw e;
}
```

### 🎯 Meaningful Log Messages

```java
// ✅ Good - Descriptive and actionable
SimpleLogger.error("Failed to process payment: Insufficient funds in account 12345. Required: $500, Available: $300");

// ❌ Bad - Vague and unhelpful
SimpleLogger.error("Payment failed");
```

### 🔗 Correlation IDs for Distributed Tracing

```java
// Add correlation ID to track requests across services
public class CorrelationIdFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                        FilterChain chain) throws IOException, ServletException {

        String correlationId = UUID.randomUUID().toString();
        MDC.put("correlationId", correlationId);

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.clear();
        }
    }
}
```

### 📈 Log Levels Guide

```java
// DEBUG - Detailed information for debugging
SimpleLogger.debug("User validation passed for email: " + maskedEmail);

// INFO - General application flow
SimpleLogger.info("User account created successfully");

// WARN - Something unexpected but recoverable
SimpleLogger.warn("Account balance is below minimum threshold");

// ERROR - Error occurred but application can continue
SimpleLogger.error("Failed to send notification email");
```

---

## 🎯 Conclusion

You now know:

1. ✅ **Simple Logging**: How to use our `SimpleLogger` utility
2. ✅ **Central Logging**: Concepts and implementation options
3. ✅ **Best Practices**: Security, performance, and maintainability
4. ✅ **Real Examples**: Practical code you can use immediately

### 🚀 Next Steps

1. Start using `SimpleLogger` in your service methods
2. Set up file-based central logging first
3. Gradually move to ELK stack for advanced features
4. Monitor and analyze your logs regularly

Happy logging! 🎉
