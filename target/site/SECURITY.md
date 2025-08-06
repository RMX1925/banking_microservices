# Security Implementation Guide

## Overview

The Banking Microservices application implements comprehensive security measures including authentication, authorization, data protection, and secure communication between services.

## Security Architecture

```
┌─────────────────┐
│   Client Apps   │
└─────────┬───────┘
          │ HTTPS/TLS
          ▼
┌─────────────────┐
│   API Gateway   │ ← Rate Limiting, CORS, Security Headers
│ - JWT Validation│
│ - Request Filter│
└─────────┬───────┘
          │ Internal Network
          ▼
┌─────────────────┐
│  Microservices  │ ← JWT Validation, Role-based Access
│ - Spring Security│
│ - Method Security│
└─────────┬───────┘
          │ Encrypted
          ▼
┌─────────────────┐
│   Databases     │ ← Connection Encryption, Access Control
└─────────────────┘
```

## Authentication

### JWT Token-Based Authentication

#### Token Structure

```json
{
  "header": {
    "alg": "HS512",
    "typ": "JWT"
  },
  "payload": {
    "sub": "username",
    "userId": "1",
    "role": "CUSTOMER",
    "iat": 1640995200,
    "exp": 1641081600
  },
  "signature": "..."
}
```

#### Implementation Details

**JWT Utility Class:**

```java
@Component
public class JwtUtil {
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", ((CustomUserDetails) userDetails).getUserId());
        claims.put("role", userDetails.getAuthorities().iterator().next().getAuthority());
        return createToken(claims, userDetails.getUsername());
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = getUsernameFromToken(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
}
```

**Authentication Filter:**

```java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                  HttpServletResponse response,
                                  FilterChain chain) throws ServletException, IOException {

        final String requestTokenHeader = request.getHeader("Authorization");

        if (requestTokenHeader != null && requestTokenHeader.startsWith("Bearer ")) {
            String jwtToken = requestTokenHeader.substring(7);
            try {
                String username = jwtUtil.getUsernameFromToken(jwtToken);

                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    if (jwtUtil.validateToken(jwtToken, userDetails)) {
                        UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());
                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    }
                }
            } catch (IllegalArgumentException e) {
                logger.error("Unable to get JWT Token");
            } catch (ExpiredJwtException e) {
                logger.error("JWT Token has expired");
            }
        }

        chain.doFilter(request, response);
    }
}
```

### Login Flow

1. User sends credentials to `/api/users/login`
2. User Service validates credentials against database
3. If valid, JWT token is generated and returned
4. Client stores token and includes in subsequent requests
5. Each service validates token independently

## Authorization

### Role-Based Access Control (RBAC)

#### User Roles

- **ADMIN**: Full system access, user management, loan approval
- **CUSTOMER**: Account and transaction operations
- **MANAGER**: Limited administrative functions

#### Method-Level Security

```java
@RestController
@RequestMapping("/api/loans")
public class LoanController {

    @PostMapping("/apply")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<LoanResponseDto> applyForLoan(@RequestBody LoanApplicationDto request) {
        // Only customers and admins can apply for loans
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LoanResponseDto> approveLoan(@PathVariable Long id) {
        // Only admins can approve loans
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('CUSTOMER') and #userId == authentication.principal.userId)")
    public ResponseEntity<List<LoanResponseDto>> getUserLoans(@PathVariable Long userId) {
        // Users can only access their own loans, admins can access any
    }
}
```

#### Security Configuration

```java
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf().disable()
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/users/register", "/api/users/login", "/actuator/health").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/*/health").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
```

## Data Protection

### Password Security

```java
@Service
public class UserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserResponseDto createUser(UserRegistrationDto request) {
        User user = new User();
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        // BCrypt with strength 12
        return userRepository.save(user);
    }
}

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
```

### Sensitive Data Handling

```java
@Entity
@Table(name = "users")
public class User {

    @Column(nullable = false)
    private String username;

    @JsonIgnore // Never serialize password
    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String email;
}
```

### Input Validation

```java
@RestController
public class UserController {

    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(@Valid @RequestBody UserRegistrationDto request) {
        // @Valid triggers validation
    }
}

public class UserRegistrationDto {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    @NotBlank(message = "Password is required")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d@$!%*?&]{8,}$",
             message = "Password must contain at least 8 characters with uppercase, lowercase, and digit")
    private String password;

    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is required")
    private String email;
}
```

## Inter-Service Security

### Service-to-Service Authentication

```java
@FeignClient(name = "account-service", configuration = FeignClientConfig.class)
public interface AccountFeignClient {

    @GetMapping("/api/accounts/{id}")
    AccountResponseDto getAccount(@PathVariable Long id);
}

@Configuration
public class FeignClientConfig {

    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            // Add service-specific authentication
            String token = generateServiceToken();
            requestTemplate.header("Authorization", "Bearer " + token);
        };
    }
}
```

### Internal Network Security

```yaml
# Kubernetes Network Policy
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: banking-network-policy
spec:
  podSelector:
    matchLabels:
      app: banking-microservices
  policyTypes:
    - Ingress
    - Egress
  ingress:
    - from:
        - podSelector:
            matchLabels:
              app: banking-microservices
      ports:
        - protocol: TCP
          port: 8080
```

## API Gateway Security

### Rate Limiting

```java
@Configuration
public class GatewayConfig {

    @Bean
    public RedisRateLimiter redisRateLimiter() {
        return new RedisRateLimiter(10, 20); // 10 requests per second, burst of 20
    }

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("user-service", r -> r.path("/user-service/**")
                .filters(f -> f.requestRateLimiter(c -> c.setRateLimiter(redisRateLimiter())))
                .uri("lb://user-service"))
            .build();
    }
}
```

### CORS Configuration

```java
@Configuration
public class CorsConfig {

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.setAllowedOriginPatterns(List.of("https://*.banking.com"));
        corsConfig.setMaxAge(3600L);
        corsConfig.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        corsConfig.setAllowedHeaders(List.of("*"));
        corsConfig.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);

        return new CorsWebFilter(source);
    }
}
```

### Security Headers

```java
@Component
public class SecurityHeadersFilter implements GlobalFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            ServerHttpResponse response = exchange.getResponse();
            response.getHeaders().add("X-Content-Type-Options", "nosniff");
            response.getHeaders().add("X-Frame-Options", "DENY");
            response.getHeaders().add("X-XSS-Protection", "1; mode=block");
            response.getHeaders().add("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
        }));
    }
}
```

## Database Security

### Connection Security

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/banking?ssl=true&sslmode=require
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    hikari:
      connection-timeout: 20000
      maximum-pool-size: 20
```

### Audit Logging

```java
@Entity
@EntityListeners(AuditingEntityListener.class)
public class AuditableEntity {

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(nullable = false, updatable = false)
    private String createdBy;

    @LastModifiedBy
    @Column(nullable = false)
    private String lastModifiedBy;
}
```

## Security Monitoring

### Audit Logging

```java
@Component
public class SecurityAuditLogger {

    private static final Logger auditLogger = LoggerFactory.getLogger("SECURITY_AUDIT");

    public void logLoginAttempt(String username, String ipAddress, boolean success) {
        auditLogger.info("LOGIN_ATTEMPT: user={}, ip={}, success={}", username, ipAddress, success);
    }

    public void logPermissionDenied(String username, String resource, String action) {
        auditLogger.warn("PERMISSION_DENIED: user={}, resource={}, action={}", username, resource, action);
    }
}
```

### Security Events

```java
@EventListener
public class SecurityEventListener {

    @Autowired
    private SecurityAuditLogger auditLogger;

    @EventListener
    public void handleAuthenticationSuccess(AuthenticationSuccessEvent event) {
        String username = event.getAuthentication().getName();
        String ipAddress = getClientIpAddress();
        auditLogger.logLoginAttempt(username, ipAddress, true);
    }

    @EventListener
    public void handleAuthenticationFailure(AbstractAuthenticationFailureEvent event) {
        String username = event.getAuthentication().getName();
        String ipAddress = getClientIpAddress();
        auditLogger.logLoginAttempt(username, ipAddress, false);
    }
}
```

## Security Best Practices

### 1. Secure Configuration

- Use environment variables for secrets
- Rotate JWT secrets regularly
- Implement proper session management
- Use HTTPS in production

### 2. Input Validation

- Validate all input data
- Sanitize user inputs
- Use parameterized queries
- Implement request size limits

### 3. Error Handling

- Don't expose sensitive information in errors
- Log security events
- Implement proper exception handling
- Use generic error messages

### 4. Dependencies

- Keep dependencies updated
- Scan for vulnerabilities
- Use dependency check tools
- Monitor security advisories

## Security Testing

### Unit Tests

```java
@Test
public void testJwtTokenValidation() {
    String token = jwtUtil.generateToken(userDetails);
    assertTrue(jwtUtil.validateToken(token, userDetails));
}

@Test
public void testPasswordEncryption() {
    String rawPassword = "password123";
    String encodedPassword = passwordEncoder.encode(rawPassword);
    assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
}
```

### Integration Tests

```java
@Test
public void testUnauthorizedAccess() {
    mockMvc.perform(get("/api/accounts"))
           .andExpected(status().isUnauthorized());
}

@Test
public void testRoleBasedAccess() {
    mockMvc.perform(get("/api/admin/users")
           .header("Authorization", "Bearer " + customerToken))
           .andExpected(status().isForbidden());
}
```

### Penetration Testing

- Use OWASP ZAP for vulnerability scanning
- Test for SQL injection
- Test for XSS vulnerabilities
- Test authentication bypass
- Test authorization vulnerabilities

## Compliance

### GDPR Compliance

- Implement data deletion endpoints
- Add consent management
- Provide data export functionality
- Maintain audit trails

### PCI DSS Considerations

- Secure card data handling
- Implement strong access controls
- Regular security testing
- Secure network architecture

### Regulatory Requirements

- Implement transaction monitoring
- Maintain compliance audit trails
- Data retention policies
- Regular security assessments
