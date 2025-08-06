# Testing Guide

## Overview

This guide covers comprehensive testing strategies for the Banking Microservices application, including unit tests, integration tests, contract tests, and end-to-end testing.

## Testing Strategy

### Testing Pyramid

```
         /\
        /  \
       /    \
      / E2E  \
     /________\
    /          \
   / Integration \
  /_______________\
 /                 \
/    Unit Tests     \
/___________________\
```

### Test Types

1. **Unit Tests** - Individual component testing
2. **Integration Tests** - Service interaction testing
3. **Contract Tests** - API contract validation
4. **End-to-End Tests** - Complete workflow testing
5. **Performance Tests** - Load and stress testing
6. **Security Tests** - Vulnerability and penetration testing

## Unit Testing

### Test Structure

```java
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldCreateUserSuccessfully() {
        // Given
        UserRegistrationDto request = createUserRequest();
        User savedUser = createUser();

        when(userRepository.existsByUsername(request.getUsername())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // When
        UserResponseDto result = userService.createUser(request);

        // Then
        assertThat(result.getUsername()).isEqualTo(request.getUsername());
        verify(userRepository).save(any(User.class));
    }
}
```

### Service Layer Testing

```java
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserFeignClient userFeignClient;

    @InjectMocks
    private AccountService accountService;

    @Test
    void shouldCreateAccountForValidUser() {
        // Given
        Long userId = 1L;
        AccountCreationDto request = AccountCreationDto.builder()
            .accountType(AccountType.SAVINGS)
            .initialBalance(BigDecimal.valueOf(1000))
            .build();

        UserResponseDto user = createUserResponse();
        Account savedAccount = createAccount();

        when(userFeignClient.getUserById(userId)).thenReturn(user);
        when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);

        // When
        AccountResponseDto result = accountService.createAccount(userId, request);

        // Then
        assertThat(result.getAccountType()).isEqualTo(AccountType.SAVINGS);
        assertThat(result.getBalance()).isEqualTo(BigDecimal.valueOf(1000));
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        // Given
        Long userId = 1L;
        AccountCreationDto request = createAccountRequest();

        when(userFeignClient.getUserById(userId))
            .thenThrow(new UserNotFoundException("User not found"));

        // When & Then
        assertThrows(UserNotFoundException.class,
            () -> accountService.createAccount(userId, request));
    }
}
```

### Repository Testing

```java
@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldFindUserByUsername() {
        // Given
        User user = User.builder()
            .username("testuser")
            .email("test@example.com")
            .password("encodedPassword")
            .build();
        entityManager.persistAndFlush(user);

        // When
        Optional<User> found = userRepository.findByUsername("testuser");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo("testuser");
    }

    @Test
    void shouldReturnTrueWhenUsernameExists() {
        // Given
        User user = createAndPersistUser("existinguser");

        // When
        boolean exists = userRepository.existsByUsername("existinguser");

        // Then
        assertThat(exists).isTrue();
    }
}
```

## Integration Testing

### Web Layer Testing

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @Transactional
    void shouldRegisterUserSuccessfully() throws Exception {
        // Given
        UserRegistrationDto request = UserRegistrationDto.builder()
            .username("newuser")
            .password("password123")
            .email("newuser@example.com")
            .firstName("New")
            .lastName("User")
            .phoneNumber("1234567890")
            .build();

        // When & Then
        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpected(status().isCreated())
                .andExpected(jsonPath("$.username").value("newuser"))
                .andExpected(jsonPath("$.email").value("newuser@example.com"));

        // Verify
        Optional<User> savedUser = userRepository.findByUsername("newuser");
        assertThat(savedUser).isPresent();
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void shouldGetUserProfileWithAuthentication() throws Exception {
        // Given
        User user = createAndSaveUser();

        // When & Then
        mockMvc.perform(get("/api/users/profile")
                .header("Authorization", "Bearer " + generateValidToken(user)))
                .andExpected(status().isOk())
                .andExpected(jsonPath("$.username").value(user.getUsername()));
    }
}
```

### Database Integration Testing

```java
@SpringBootTest
@Testcontainers
class TransactionServiceIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:13")
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private TransactionService transactionService;

    @Test
    @Transactional
    void shouldProcessTransferSuccessfully() {
        // Given
        TransferRequestDto request = createTransferRequest();

        // When
        TransactionResponseDto result = transactionService.processTransfer(request);

        // Then
        assertThat(result.getStatus()).isEqualTo(TransactionStatus.COMPLETED);
        assertThat(result.getAmount()).isEqualTo(request.getAmount());
    }
}
```

## Contract Testing

### Consumer Contract Tests (Pact)

```java
@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "account-service")
class UserServiceContractTest {

    @Pact(provider = "account-service", consumer = "user-service")
    public RequestResponsePact getUserAccountsPact(PactDslWithProvider builder) {
        return builder
            .given("user has accounts")
            .uponReceiving("a request for user accounts")
            .path("/api/accounts/user/1")
            .method("GET")
            .headers("Authorization", "Bearer token")
            .willRespondWith()
            .status(200)
            .headers("Content-Type", "application/json")
            .body(newJsonArrayMinLike(1, object -> {
                object.numberType("id");
                object.stringType("accountNumber");
                object.stringType("accountType");
                object.numberType("balance");
            }))
            .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getUserAccountsPact")
    void testGetUserAccounts(MockServer mockServer) {
        // Given
        AccountFeignClient client = Feign.builder()
            .target(AccountFeignClient.class, mockServer.getUrl());

        // When
        List<AccountResponseDto> accounts = client.getUserAccounts(1L);

        // Then
        assertThat(accounts).isNotEmpty();
        assertThat(accounts.get(0).getId()).isNotNull();
    }
}
```

### Provider Contract Tests

```java
@Provider("account-service")
@PactBroker
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AccountServiceProviderTest {

    @LocalServerPort
    private int port;

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void pactVerificationTestTemplate(PactVerificationContext context) {
        context.verifyInteraction();
    }

    @BeforeEach
    void setUp(PactVerificationContext context) {
        context.setTarget(new HttpTestTarget("localhost", port));
    }

    @State("user has accounts")
    void userHasAccounts() {
        // Setup test data
        createTestAccountsForUser(1L);
    }
}
```

## End-to-End Testing

### Complete Workflow Tests

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(OrderAnnotation.class)
class BankingWorkflowE2ETest {

    @Autowired
    private TestRestTemplate restTemplate;

    private String userToken;
    private Long userId;
    private Long accountId;

    @Test
    @Order(1)
    void shouldCompleteUserRegistrationFlow() {
        // Register user
        UserRegistrationDto registrationRequest = createUserRegistration();
        ResponseEntity<UserResponseDto> registrationResponse =
            restTemplate.postForEntity("/api/users/register", registrationRequest, UserResponseDto.class);

        assertThat(registrationResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        userId = registrationResponse.getBody().getId();

        // Login user
        LoginRequestDto loginRequest = LoginRequestDto.builder()
            .username(registrationRequest.getUsername())
            .password(registrationRequest.getPassword())
            .build();

        ResponseEntity<LoginResponseDto> loginResponse =
            restTemplate.postForEntity("/api/users/login", loginRequest, LoginResponseDto.class);

        assertThat(loginResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        userToken = loginResponse.getBody().getToken();
    }

    @Test
    @Order(2)
    void shouldCreateAccountSuccessfully() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(userToken);

        AccountCreationDto request = AccountCreationDto.builder()
            .accountType(AccountType.SAVINGS)
            .initialBalance(BigDecimal.valueOf(1000))
            .build();

        HttpEntity<AccountCreationDto> entity = new HttpEntity<>(request, headers);
        ResponseEntity<AccountResponseDto> response =
            restTemplate.postForEntity("/api/accounts", entity, AccountResponseDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        accountId = response.getBody().getId();
    }

    @Test
    @Order(3)
    void shouldProcessTransactionSuccessfully() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(userToken);

        DepositRequestDto request = DepositRequestDto.builder()
            .accountId(accountId)
            .amount(BigDecimal.valueOf(500))
            .description("Test deposit")
            .build();

        HttpEntity<DepositRequestDto> entity = new HttpEntity<>(request, headers);
        ResponseEntity<TransactionResponseDto> response =
            restTemplate.postForEntity("/api/transactions/deposit", entity, TransactionResponseDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().getStatus()).isEqualTo(TransactionStatus.COMPLETED);
    }

    @Test
    @Order(4)
    void shouldApplyForLoanSuccessfully() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(userToken);

        LoanApplicationDto request = LoanApplicationDto.builder()
            .accountId(accountId)
            .loanType(LoanType.PERSONAL)
            .principalAmount(BigDecimal.valueOf(10000))
            .interestRate(BigDecimal.valueOf(8.5))
            .termMonths(24)
            .build();

        HttpEntity<LoanApplicationDto> entity = new HttpEntity<>(request, headers);
        ResponseEntity<LoanResponseDto> response =
            restTemplate.postForEntity("/api/loans/apply", entity, LoanResponseDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().getStatus()).isEqualTo(LoanStatus.PENDING);
    }
}
```

## Performance Testing

### Load Testing with JMeter

```xml
<?xml version="1.0" encoding="UTF-8"?>
<jmeterTestPlan version="1.2">
  <TestPlan>
    <elementProp name="TestPlan.arguments" elementType="Arguments" guiclass="ArgumentsPanel">
      <collectionProp name="Arguments.arguments">
        <elementProp name="users" elementType="Argument">
          <stringProp name="Argument.name">users</stringProp>
          <stringProp name="Argument.value">100</stringProp>
        </elementProp>
        <elementProp name="ramp_time" elementType="Argument">
          <stringProp name="Argument.name">ramp_time</stringProp>
          <stringProp name="Argument.value">60</stringProp>
        </elementProp>
      </collectionProp>
    </elementProp>

    <ThreadGroup>
      <stringProp name="ThreadGroup.num_threads">${users}</stringProp>
      <stringProp name="ThreadGroup.ramp_time">${ramp_time}</stringProp>
      <stringProp name="ThreadGroup.duration">300</stringProp>

      <HTTPSampler>
        <stringProp name="HTTPSampler.domain">localhost</stringProp>
        <stringProp name="HTTPSampler.port">8080</stringProp>
        <stringProp name="HTTPSampler.path">/api/users/login</stringProp>
        <stringProp name="HTTPSampler.method">POST</stringProp>
      </HTTPSampler>
    </ThreadGroup>
  </TestPlan>
</jmeterTestPlan>
```

### Stress Testing with Gatling

```scala
import io.gatling.core.Predef._
import io.gatling.http.Predef._

class BankingStressTest extends Simulation {

  val httpProtocol = http
    .baseUrl("http://localhost:8080")
    .acceptHeader("application/json")
    .contentTypeHeader("application/json")

  val loginScenario = scenario("User Login")
    .exec(http("login")
      .post("/api/users/login")
      .body(StringBody("""{"username":"testuser","password":"password123"}"""))
      .check(status.is(200))
      .check(jsonPath("$.token").saveAs("token")))

  val accountScenario = scenario("Account Operations")
    .exec(http("get_accounts")
      .get("/api/accounts")
      .header("Authorization", "Bearer ${token}")
      .check(status.is(200)))

  setUp(
    loginScenario.inject(constantUsersPerSec(10) during (60 seconds)),
    accountScenario.inject(constantUsersPerSec(20) during (60 seconds))
  ).protocols(httpProtocol)
}
```

## Security Testing

### Vulnerability Scanning

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldPreventSQLInjection() throws Exception {
        String maliciousInput = "'; DROP TABLE users; --";

        mockMvc.perform(get("/api/users/search")
                .param("username", maliciousInput))
                .andExpected(status().isBadRequest());
    }

    @Test
    void shouldPreventXSSAttacks() throws Exception {
        String xssPayload = "<script>alert('xss')</script>";

        UserRegistrationDto request = UserRegistrationDto.builder()
            .username(xssPayload)
            .build();

        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpected(status().isBadRequest());
    }

    @Test
    void shouldEnforceRateLimiting() throws Exception {
        for (int i = 0; i < 101; i++) {
            mockMvc.perform(post("/api/users/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"username\":\"test\",\"password\":\"test\"}"));
        }

        mockMvc.perform(post("/api/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"test\",\"password\":\"test\"}"))
                .andExpected(status().isTooManyRequests());
    }
}
```

## Test Data Management

### Test Data Builders

```java
public class TestDataBuilder {

    public static UserRegistrationDto createUserRegistration() {
        return UserRegistrationDto.builder()
            .username("testuser_" + UUID.randomUUID().toString().substring(0, 8))
            .password("password123")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .phoneNumber("1234567890")
            .build();
    }

    public static User createUser() {
        return User.builder()
            .id(1L)
            .username("testuser")
            .password("encodedPassword")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .phoneNumber("1234567890")
            .role(UserRole.CUSTOMER)
            .build();
    }

    public static Account createAccount() {
        return Account.builder()
            .id(1L)
            .accountNumber("ACC-1234567890")
            .userId(1L)
            .accountType(AccountType.SAVINGS)
            .balance(BigDecimal.valueOf(1000))
            .status(AccountStatus.ACTIVE)
            .build();
    }
}
```

### Database Setup for Tests

```java
@TestConfiguration
public class TestDatabaseConfig {

    @Bean
    @Primary
    @Profile("test")
    public DataSource dataSource() {
        return new EmbeddedDatabaseBuilder()
            .setType(EmbeddedDatabaseType.H2)
            .addScript("classpath:test-schema.sql")
            .addScript("classpath:test-data.sql")
            .build();
    }
}
```

## Test Execution

### Maven Configuration

```xml
<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-surefire-plugin</artifactId>
            <configuration>
                <includes>
                    <include>**/*Test.java</include>
                    <include>**/*Tests.java</include>
                </includes>
                <excludes>
                    <exclude>**/*IntegrationTest.java</exclude>
                </excludes>
            </configuration>
        </plugin>

        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-failsafe-plugin</artifactId>
            <configuration>
                <includes>
                    <include>**/*IntegrationTest.java</include>
                    <include>**/*E2ETest.java</include>
                </includes>
            </configuration>
        </plugin>

        <plugin>
            <groupId>org.jacoco</groupId>
            <artifactId>jacoco-maven-plugin</artifactId>
            <configuration>
                <rules>
                    <rule>
                        <element>CLASS</element>
                        <limits>
                            <limit>
                                <counter>LINE</counter>
                                <value>COVEREDRATIO</value>
                                <minimum>0.80</minimum>
                            </limit>
                        </limits>
                    </rule>
                </rules>
            </configuration>
        </plugin>
    </plugins>
</build>
```

### Test Commands

```bash
# Run unit tests only
mvn test

# Run integration tests
mvn verify

# Run with coverage report
mvn test jacoco:report

# Run specific test class
mvn test -Dtest=UserServiceTest

# Run tests with specific profile
mvn test -Dspring.profiles.active=test

# Skip tests
mvn install -DskipTests

# Run only failed tests
mvn test -Dsurefire.rerunFailingTestsCount=2
```

## Continuous Integration

### GitHub Actions Test Pipeline

```yaml
name: Test Pipeline

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  test:
    runs-on: ubuntu-latest

    services:
      postgres:
        image: postgres:13
        env:
          POSTGRES_PASSWORD: postgres
        options: >-
          --health-cmd pg_isready
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5

    steps:
      - uses: actions/checkout@v2

      - name: Set up JDK 17
        uses: actions/setup-java@v2
        with:
          java-version: "17"
          distribution: "adoptium"

      - name: Cache Maven dependencies
        uses: actions/cache@v2
        with:
          path: ~/.m2
          key: ${{ runner.os }}-m2-${{ hashFiles('**/pom.xml') }}

      - name: Run unit tests
        run: mvn test

      - name: Run integration tests
        run: mvn verify

      - name: Generate test report
        uses: dorny/test-reporter@v1
        if: success() || failure()
        with:
          name: Maven Tests
          path: "**/surefire-reports/*.xml"
          reporter: java-junit

      - name: Upload coverage reports
        uses: codecov/codecov-action@v1
        with:
          file: ./target/site/jacoco/jacoco.xml
```

## Test Monitoring and Reporting

### Test Metrics Collection

- Test execution time
- Test coverage percentage
- Test failure rate
- Flaky test identification

### Reporting Tools

- JaCoCo for coverage reports
- Surefire reports for test results
- Allure for comprehensive test reporting
- SonarQube for code quality metrics

## Best Practices

### 1. Test Organization

- Group tests by functionality
- Use descriptive test names
- Follow AAA pattern (Arrange, Act, Assert)
- Keep tests independent

### 2. Test Data

- Use test data builders
- Clean up test data after tests
- Use realistic test data
- Avoid hardcoded values

### 3. Performance

- Run fast tests frequently
- Use test slices for faster feedback
- Parallelize test execution
- Mock external dependencies

### 4. Maintenance

- Regular test review and cleanup
- Update tests with code changes
- Monitor test execution times
- Remove obsolete tests
