# 🛠️ Hands-On Banking Microservices Workshop

**Duration**: 2-3 hours  
**Difficulty**: Beginner to Intermediate  
**Prerequisites**: Basic Java knowledge, IDE setup

This workshop will guide you through building and extending the banking microservices application step by step.

---

## 🎯 Workshop Objectives

By the end of this workshop, you will:

1. Understand how microservices communicate
2. Be able to add new features to existing services
3. Know how to test APIs using Postman
4. Understand authentication and authorization flows
5. Be comfortable reading and writing Spring Boot code

---

## 📚 Pre-Workshop Setup (15 minutes)

### Step 1: Verify Your Environment

```bash
# Check Java version (should be 17+)
java -version

# Check Maven version
mvn -version

# Navigate to project directory
cd banking-microservices
```

### Step 2: Build the Project

```bash
# Build all services (this might take 2-3 minutes first time)
mvn clean install
```

### Step 3: Import Postman Collection

1. Open Postman
2. Import `Banking-Microservices-API.postman_collection.json`
3. Import `Banking-Microservices-Local.postman_environment.json`
4. Set environment to "Banking-Microservices-Local"

---

## 🚀 Workshop Part 1: Understanding the System (30 minutes)

### Task 1.1: Start the Services

```bash
# Method 1: Use our start script (Easy)
./start-services.sh

# Method 2: Manual start (Educational)
# Terminal 1: Eureka Server
cd eureka-server && mvn spring-boot:run

# Terminal 2: API Gateway
cd api-gateway && mvn spring-boot:run

# Terminal 3: User Service
cd user-service && mvn spring-boot:run

# Terminal 4: Account Service
cd account-service && mvn spring-boot:run
```

### Task 1.2: Verify Services are Running

Open these URLs in your browser:

| Service              | URL                                   | What You'll See                      |
| -------------------- | ------------------------------------- | ------------------------------------ |
| Eureka Server        | http://localhost:8761                 | Service registry dashboard           |
| API Gateway          | http://localhost:8080                 | Should return 404 (no root endpoint) |
| User Service Docs    | http://localhost:8081/swagger-ui.html | API documentation                    |
| Account Service Docs | http://localhost:8082/swagger-ui.html | API documentation                    |

**✅ Checkpoint**: All services should show as "UP" in Eureka dashboard

### Task 1.3: Understand the Architecture

Look at the project structure and answer these questions:

1. **Question**: Which port does each service run on?

   - Eureka Server: `____`
   - API Gateway: `____`
   - User Service: `____`
   - Account Service: `____`

2. **Question**: What database does each service use?

   - Check `application.yml` files in each service

3. **Question**: How do services find each other?
   - Look at the Eureka dashboard

**🎓 Learning Point**: Each service is independent but registered with Eureka for discovery.

---

## 🔐 Workshop Part 2: Authentication Flow (30 minutes)

### Task 2.1: Register a New User

**Using Postman:**

1. Select `POST Register User` request
2. Look at the request body in the "Body" tab
3. Change the username to something unique (e.g., `yourname@workshop.com`)
4. Click "Send"

**Expected Response:**

```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "user": {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    "username": "yourname@workshop.com"
  }
}
```

**Using cURL:**

```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Workshop",
    "lastName": "User",
    "username": "workshop@example.com",
    "password": "password123",
    "phoneNumber": "1234567890"
  }'
```

### Task 2.2: Understand JWT Tokens

**Copy the token from the response and decode it:**

1. Go to [jwt.io](https://jwt.io)
2. Paste your token in the "Encoded" section
3. Look at the decoded payload

**Questions:**

1. What information is stored in the token?
2. When does the token expire?
3. What is the subject (sub) field?

**🎓 Learning Point**: JWT tokens contain user information and expiration time. They're stateless and don't require server-side storage.

### Task 2.3: Login with Existing User

**Using Postman:**

1. Select `POST Login User` request
2. Use the same credentials from registration
3. Note that you get a new token

**Questions:**

1. Is the new token different from the registration token?
2. Why do we get a token on both registration and login?

### Task 2.4: Test Token Authentication

**Using Postman:**

1. Select `GET Get Current User` request
2. Look at the "Authorization" tab - it should be set to "Bearer Token"
3. Make sure the token variable `{{authToken}}` is set
4. Send the request

**What happens if you:**

- Remove the Authorization header?
- Use an invalid token?
- Use an expired token?

**🎓 Learning Point**: The API Gateway validates JWT tokens before forwarding requests to services.

---

## 💰 Workshop Part 3: Account Operations (45 minutes)

### Task 3.1: Create Your First Account

**Using Postman:**

1. Select `POST Create Account` request
2. Look at the request body
3. Try creating a SAVINGS account with $1000 initial balance
4. Send the request

**Expected Response:**

```json
{
  "id": 1,
  "accountNumber": "ACC001",
  "accountType": "SAVINGS",
  "balance": 1000.0,
  "status": "ACTIVE",
  "userId": 1
}
```

### Task 3.2: Understand Service Communication

Let's trace what happens when you create an account:

1. **API Gateway** receives request at `POST /api/accounts`
2. **API Gateway** validates JWT token
3. **API Gateway** forwards request to **Account Service**
4. **Account Service** calls **User Service** to verify user exists
5. **Account Service** creates account in its database
6. **Account Service** returns response through **API Gateway**

**Look at the code:**

```bash
# Look at Account Service controller
cat account-service/src/main/java/com/banking/account/controller/AccountController.java

# Look at how Account Service calls User Service
cat account-service/src/main/java/com/banking/account/client/UserServiceClient.java
```

### Task 3.3: Create Multiple Account Types

Create these accounts using Postman:

1. **Checking Account**

   ```json
   {
     "accountType": "CHECKING",
     "initialBalance": 500.0
   }
   ```

2. **Business Account**
   ```json
   {
     "accountType": "BUSINESS",
     "initialBalance": 5000.0
   }
   ```

**Questions:**

1. Do different account types have different interest rates?
2. Are there any balance restrictions?
3. How are account numbers generated?

### Task 3.4: Retrieve Your Accounts

**Using Postman:**

1. Select `GET Get User Accounts` request
2. Send the request
3. You should see all accounts you created

**Understanding the Response:**

```json
[
  {
    "id": 1,
    "accountNumber": "ACC001",
    "accountType": "SAVINGS",
    "balance": 1000.0,
    "interestRate": 0.02,
    "status": "ACTIVE"
  },
  {
    "id": 2,
    "accountNumber": "ACC002",
    "accountType": "CHECKING",
    "balance": 500.0,
    "interestRate": 0.01,
    "status": "ACTIVE"
  }
]
```

### Task 3.5: Get Account Details

**Using Postman:**

1. Select `GET Get Account by ID` request
2. Replace `{accountId}` with one of your account IDs
3. Send the request

**Try this with an invalid account ID:**

- What HTTP status code do you get?
- What error message is returned?

**🎓 Learning Point**: Each service has its own database and business logic. Services communicate via HTTP/REST APIs.

---

## 💳 Workshop Part 4: Transaction Processing (30 minutes)

### Task 4.1: Make Your First Transfer

**Using Postman:**

1. Select `POST Create Transaction` request
2. Set up a transfer between your accounts:
   ```json
   {
     "fromAccountId": 1,
     "toAccountId": 2,
     "amount": 100.0,
     "description": "Workshop transfer"
   }
   ```
3. Send the request

**Expected Response:**

```json
{
  "id": 1,
  "fromAccountId": 1,
  "toAccountId": 2,
  "amount": 100.0,
  "transactionType": "TRANSFER",
  "status": "COMPLETED",
  "description": "Workshop transfer",
  "timestamp": "2024-01-20T10:30:00"
}
```

### Task 4.2: Verify Account Balances

**Check that balances updated correctly:**

1. Get account details for both accounts
2. Verify:
   - From account balance decreased by $100
   - To account balance increased by $100

### Task 4.3: View Transaction History

**Using Postman:**

1. Select `GET Get Account Transactions` request
2. Replace `{accountId}` with your account ID
3. Send the request

**You should see:**

- The transfer you just made
- Any other transactions for that account

### Task 4.4: Try Invalid Transactions

**Test these scenarios:**

1. **Insufficient Funds**

   ```json
   {
     "fromAccountId": 1,
     "toAccountId": 2,
     "amount": 999999.0,
     "description": "Too much money"
   }
   ```

2. **Invalid Account**
   ```json
   {
     "fromAccountId": 999,
     "toAccountId": 2,
     "amount": 50.0,
     "description": "Invalid account"
   }
   ```

**Questions:**

1. What HTTP status codes do you get?
2. What error messages are returned?
3. How does the system handle these edge cases?

**🎓 Learning Point**: Business logic validation happens in the service layer, and proper error handling provides meaningful feedback.

---

## 🔧 Workshop Part 5: Adding New Features (45 minutes)

Now let's add a new feature to the system! We'll implement account balance inquiry with detailed information.

### Task 5.1: Add Account Balance Endpoint

**File**: `account-service/src/main/java/com/banking/account/controller/AccountController.java`

Add this new endpoint:

```java
/**
 * 🎓 WORKSHOP TASK: Get detailed account balance
 */
@GetMapping("/{accountId}/balance")
@Operation(summary = "Get account balance details")
public ResponseEntity<AccountBalanceDto> getAccountBalance(@PathVariable Long accountId) {
    SimpleLogger.info("HTTP Request: GET /api/accounts/" + accountId + "/balance");

    try {
        AccountBalanceDto balance = accountService.getAccountBalance(accountId);
        SimpleLogger.info("HTTP Response: 200 OK - Balance retrieved successfully");
        return ResponseEntity.ok(balance);
    } catch (Exception e) {
        SimpleLogger.error("HTTP Response: 500 ERROR - " + e.getMessage());
        throw e;
    }
}
```

### Task 5.2: Create the Balance DTO

**File**: `account-service/src/main/java/com/banking/account/dto/AccountBalanceDto.java`

Create this new DTO class:

```java
package com.banking.account.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 🎓 WORKSHOP TASK: DTO for account balance details
 */
@Data
@Builder
public class AccountBalanceDto {
    private Long accountId;
    private String accountNumber;
    private BigDecimal currentBalance;
    private BigDecimal availableBalance;
    private String accountType;
    private LocalDateTime lastTransactionDate;
    private int transactionCount;
}
```

### Task 5.3: Implement the Service Method

**File**: `account-service/src/main/java/com/banking/account/service/AccountService.java`

Add this method to the AccountService class:

```java
/**
 * 🎓 WORKSHOP TASK: Get detailed account balance
 */
public AccountBalanceDto getAccountBalance(Long accountId) {
    SimpleLogger.info("Getting balance details for account: " + accountId);

    Account account = accountRepository.findById(accountId)
        .orElseThrow(() -> new AccountNotFoundException("Account not found with id: " + accountId));

    // For this workshop, available balance = current balance
    // In real banking, this would consider pending transactions, holds, etc.
    BigDecimal availableBalance = account.getBalance();

    // Get transaction count (you'll need to add this method to repository)
    int transactionCount = getTransactionCount(accountId);

    LocalDateTime lastTransactionDate = getLastTransactionDate(accountId);

    return AccountBalanceDto.builder()
        .accountId(account.getId())
        .accountNumber(account.getAccountNumber())
        .currentBalance(account.getBalance())
        .availableBalance(availableBalance)
        .accountType(account.getAccountType().toString())
        .lastTransactionDate(lastTransactionDate)
        .transactionCount(transactionCount)
        .build();
}

// Helper methods (simplified for workshop)
private int getTransactionCount(Long accountId) {
    // In real implementation, this would call Transaction Service
    return 0; // Placeholder
}

private LocalDateTime getLastTransactionDate(Long accountId) {
    // In real implementation, this would call Transaction Service
    return LocalDateTime.now(); // Placeholder
}
```

### Task 5.4: Test Your New Endpoint

1. **Restart the Account Service:**

   ```bash
   cd account-service
   mvn spring-boot:run
   ```

2. **Test with Postman:**

   ```
   GET http://localhost:8080/api/accounts/1/balance
   Authorization: Bearer {{authToken}}
   ```

3. **Expected Response:**
   ```json
   {
     "accountId": 1,
     "accountNumber": "ACC001",
     "currentBalance": 900.0,
     "availableBalance": 900.0,
     "accountType": "SAVINGS",
     "lastTransactionDate": "2024-01-20T10:30:00",
     "transactionCount": 0
   }
   ```

### Task 5.5: Add Input Validation

Let's add validation to ensure only the account owner can view balance:

```java
@GetMapping("/{accountId}/balance")
public ResponseEntity<AccountBalanceDto> getAccountBalance(
    @PathVariable Long accountId,
    HttpServletRequest request) {

    SimpleLogger.info("HTTP Request: GET /api/accounts/" + accountId + "/balance");

    // 🎓 WORKSHOP LEARNING: Get current user from JWT token
    String username = JwtUtil.getUsernameFromRequest(request);

    try {
        // Verify account belongs to current user
        if (!accountService.isAccountOwner(accountId, username)) {
            SimpleLogger.error("Unauthorized access attempt to account: " + accountId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        AccountBalanceDto balance = accountService.getAccountBalance(accountId);
        SimpleLogger.info("HTTP Response: 200 OK - Balance retrieved successfully");
        return ResponseEntity.ok(balance);

    } catch (Exception e) {
        SimpleLogger.error("HTTP Response: 500 ERROR - " + e.getMessage());
        throw e;
    }
}
```

**🎓 Learning Point**: Security is crucial in banking applications. Always verify user permissions before returning sensitive data.

---

## 🧪 Workshop Part 6: Testing (20 minutes)

### Task 6.1: Write a Unit Test

**File**: `account-service/src/test/java/com/banking/account/service/AccountServiceTest.java`

```java
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    /**
     * 🎓 WORKSHOP TASK: Test the balance inquiry feature
     */
    @Test
    void shouldGetAccountBalance() {
        // Given
        Long accountId = 1L;
        Account account = Account.builder()
            .id(accountId)
            .accountNumber("ACC001")
            .accountType(AccountType.SAVINGS)
            .balance(new BigDecimal("1000.00"))
            .build();

        when(accountRepository.findById(accountId))
            .thenReturn(Optional.of(account));

        // When
        AccountBalanceDto result = accountService.getAccountBalance(accountId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getAccountId()).isEqualTo(accountId);
        assertThat(result.getCurrentBalance()).isEqualTo(new BigDecimal("1000.00"));
        assertThat(result.getAccountType()).isEqualTo("SAVINGS");
    }

    @Test
    void shouldThrowExceptionWhenAccountNotFound() {
        // Given
        Long accountId = 999L;
        when(accountRepository.findById(accountId))
            .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> accountService.getAccountBalance(accountId))
            .isInstanceOf(AccountNotFoundException.class)
            .hasMessage("Account not found with id: 999");
    }
}
```

### Task 6.2: Run the Tests

```bash
# Run all tests
mvn test

# Run only AccountService tests
mvn test -Dtest=AccountServiceTest

# Run tests with coverage report
mvn test jacoco:report
```

### Task 6.3: Integration Test

Create an integration test that tests the full HTTP flow:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AccountBalanceIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void shouldGetAccountBalanceWithValidToken() {
        // Step 1: Register and login to get token
        String token = registerAndLogin();

        // Step 2: Create account
        Long accountId = createAccount(token);

        // Step 3: Get balance
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<AccountBalanceDto> response = restTemplate.exchange(
            "/api/accounts/" + accountId + "/balance",
            HttpMethod.GET,
            entity,
            AccountBalanceDto.class
        );

        // Verify
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getAccountId()).isEqualTo(accountId);
    }
}
```

**🎓 Learning Point**: Integration tests verify that all components work together correctly, while unit tests focus on individual components.

---

## 📊 Workshop Part 7: Monitoring and Logging (15 minutes)

### Task 7.1: Understand the Logging System

Look at how logging works in the simplified system:

```java
// In any service class
public class AccountService {

    public AccountResponseDto createAccount(CreateAccountDto dto) {
        SimpleLogger.info("Creating account for user: " + dto.getUserId());

        try {
            // Business logic here
            Account savedAccount = accountRepository.save(account);

            SimpleLogger.info("Account created successfully: " + savedAccount.getAccountNumber());
            return mapToResponseDto(savedAccount);

        } catch (Exception e) {
            SimpleLogger.error("Failed to create account: " + e.getMessage());
            throw e;
        }
    }
}
```

### Task 7.2: View Log Files

```bash
# View real-time logs
tail -f logs/account.log

# Search for specific operations
grep "Creating account" logs/account.log

# View error logs only
grep "ERROR" logs/*.log
```

### Task 7.3: Central Logging (Advanced)

If the logging service is running, logs are automatically sent there:

```bash
# Check logging service
curl http://localhost:8084/api/logs/health

# View centralized logs
curl http://localhost:8084/api/logs/recent
```

**🎓 Learning Point**: In production systems, centralized logging helps monitor all services from one place.

---

## 🎉 Workshop Completion Checklist

### What You've Accomplished:

- ✅ Started and understood the microservices architecture
- ✅ Performed user registration and authentication
- ✅ Created and managed bank accounts
- ✅ Processed transactions between accounts
- ✅ Added a new feature (account balance inquiry)
- ✅ Wrote unit and integration tests
- ✅ Understood the logging system

### Skills You've Learned:

- ✅ Spring Boot REST API development
- ✅ JWT authentication and authorization
- ✅ Microservice communication patterns
- ✅ Database operations with JPA
- ✅ Error handling and validation
- ✅ Testing strategies
- ✅ Logging and monitoring

---

## 🚀 Next Steps

### Immediate Practice (This Week):

1. Add more validation to the account balance endpoint
2. Implement account status changes (freeze/unfreeze)
3. Add pagination to transaction history
4. Create more comprehensive test cases

### Short-term Goals (Next 2 Weeks):

1. Implement a notification service
2. Add email notifications for transactions
3. Create admin endpoints for user management
4. Add caching for frequently accessed data

### Long-term Learning (Next Month):

1. Deploy services using Docker
2. Implement circuit breakers for resilience
3. Add comprehensive monitoring with metrics
4. Study advanced security patterns

---

## 📚 Additional Resources

### Documentation to Read:

- [Spring Boot Reference Guide](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Security Documentation](https://docs.spring.io/spring-security/reference/)
- [Spring Cloud Gateway](https://docs.spring.io/spring-cloud-gateway/docs/current/reference/html/)

### Practice Projects:

- Extend this banking system with loan management
- Build an e-commerce microservices system
- Create a blog platform with microservices
- Implement a hotel booking system

### Advanced Topics to Explore:

- Event-driven architecture with message queues
- SAGA pattern for distributed transactions
- CQRS (Command Query Responsibility Segregation)
- Kubernetes deployment and orchestration

---

**Congratulations!** 🎊

You've successfully completed the Banking Microservices Workshop. You now have hands-on experience with enterprise-grade Spring Boot microservices development!

Remember: The best way to learn is by doing. Keep practicing, keep building, and don't be afraid to experiment with the code. Every expert was once a beginner! 🚀

**Next Workshop Preview**: Advanced Microservices Patterns - Circuit Breakers, Event Sourcing, and Cloud Deployment 🌤️
