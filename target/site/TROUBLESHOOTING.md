# Troubleshooting Guide

## Common Issues and Solutions

This guide provides solutions to common issues encountered when developing, deploying, and running the Banking Microservices application.

## Service Startup Issues

### 1. Service Won't Start

#### Error: Port Already in Use

```
Error starting ApplicationContext. To display the conditions report re-run your application with 'debug' enabled.
Web server failed to start. Port 8081 was already in use.
```

**Solution:**

```bash
# Find process using the port
lsof -i :8081

# Kill the process
kill -9 <PID>

# Or use a different port
export SERVER_PORT=8091
mvn spring-boot:run
```

#### Error: Cannot Connect to Eureka

```
com.netflix.discovery.shared.transport.TransportException: Cannot execute request on any known server
```

**Solution:**

1. Ensure Eureka Server is running on port 8761
2. Check eureka.client.service-url.defaultZone configuration
3. Verify network connectivity

```bash
# Check if Eureka is running
curl http://localhost:8761/eureka/apps

# Check service configuration
grep -r "eureka" src/main/resources/application.properties
```

### 2. Database Connection Issues

#### Error: H2 Database Lock

```
Database may be already in use: "Locked by another process"
```

**Solution:**

```bash
# Delete H2 database files
rm -rf *.db

# Or use different database name
spring.datasource.url=jdbc:h2:mem:testdb_${random.uuid}
```

#### Error: Schema Not Found

```
Table "USERS" not found
```

**Solution:**

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: create-drop
    database-platform: org.hibernate.dialect.H2Dialect
  h2:
    console:
      enabled: true
```

### 3. Configuration Issues

#### Error: Configuration Not Found

```
Could not resolve placeholder 'jwt.secret' in value "${jwt.secret}"
```

**Solution:**

1. Add missing properties to application.properties
2. Set environment variables
3. Use default values

```properties
# application.properties
jwt.secret=${JWT_SECRET:default-secret-key-for-development}
jwt.expiration=${JWT_EXPIRATION:86400000}
```

## Authentication and Authorization Issues

### 1. JWT Token Problems

#### Error: Token Expired

```
JWT Token has expired
```

**Solution:**

```bash
# Get a new token
curl -X POST http://localhost:8080/user-service/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'

# Check token expiration
echo "eyJhbGciOiJIUzUxMiJ9..." | cut -d'.' -f2 | base64 -d | jq '.exp'
```

#### Error: Invalid JWT Signature

```
JWT signature does not match locally computed signature
```

**Solution:**

1. Ensure all services use the same JWT secret
2. Check for trailing whitespace in secret
3. Verify secret is properly encoded

```properties
# Same secret across all services
jwt.secret=mySecretKey123456789012345678901234567890
```

### 2. Authorization Failures

#### Error: Access Denied

```
Access is denied
```

**Solution:**

1. Check user roles and permissions
2. Verify method-level security annotations
3. Ensure proper JWT claims

```java
// Check JWT claims
@GetMapping("/debug/token")
public ResponseEntity<?> debugToken(Authentication authentication) {
    return ResponseEntity.ok(authentication.getPrincipal());
}
```

## Inter-Service Communication Issues

### 1. Feign Client Errors

#### Error: Load Balancer Does Not Have Available Server

```
Load balancer does not have available server for client: account-service
```

**Solution:**

1. Check if target service is registered with Eureka
2. Verify service names match
3. Ensure services are healthy

```bash
# Check Eureka dashboard
curl http://localhost:8761/eureka/apps | grep -i account-service

# Check service health
curl http://localhost:8082/actuator/health
```

#### Error: Feign Connection Timeout

```
java.net.SocketTimeoutException: Read timed out
```

**Solution:**

```yaml
feign:
  client:
    config:
      default:
        connectTimeout: 5000
        readTimeout: 10000
  hystrix:
    enabled: true

hystrix:
  command:
    default:
      execution:
        timeout:
          enabled: true
        isolation:
          thread:
            timeoutInMilliseconds: 10000
```

### 2. Circuit Breaker Issues

#### Error: Circuit Breaker Open

```
CircuitBreakerOpenException: CircuitBreaker 'account-service' is OPEN
```

**Solution:**

1. Check target service health
2. Review circuit breaker configuration
3. Wait for circuit breaker to half-open

```java
@Component
public class AccountFeignClientFallback implements AccountFeignClient {

    @Override
    public AccountResponseDto getAccount(Long id) {
        throw new ServiceUnavailableException("Account service is currently unavailable");
    }
}
```

## API Gateway Issues

### 1. Routing Problems

#### Error: 404 Not Found from Gateway

```
404 Not Found: No route found for request
```

**Solution:**

1. Check route configuration
2. Verify service discovery
3. Ensure path patterns are correct

```yaml
spring:
  cloud:
    gateway:
      discovery:
        locator:
          enabled: true
          lower-case-service-id: true
      routes:
        - id: user-service
          uri: lb://user-service
          predicates:
            - Path=/user-service/**
          filters:
            - StripPrefix=1
```

#### Error: Gateway Timeout

```
504 Gateway Timeout
```

**Solution:**

```yaml
spring:
  cloud:
    gateway:
      httpclient:
        connect-timeout: 30000
        response-timeout: 30s
```

## Database Issues

### 1. Connection Pool Problems

#### Error: Connection Pool Exhausted

```
Connection is not available, request timed out after 30000ms
```

**Solution:**

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
```

### 2. Transaction Issues

#### Error: TransactionRequiredException

```
Executing an update/delete query; nested exception is javax.persistence.TransactionRequiredException
```

**Solution:**

```java
@Service
@Transactional
public class AccountService {

    @Transactional
    public void updateBalance(Long accountId, BigDecimal amount) {
        // Method implementation
    }
}
```

## Performance Issues

### 1. Slow Response Times

#### Diagnosis Steps:

```bash
# Check system resources
top
free -h
df -h

# Check database performance
# Access H2 console: http://localhost:8081/h2-console
# Run EXPLAIN PLAN for slow queries

# Check JVM memory
jstat -gc <PID>
```

#### Solutions:

1. Add database indexes
2. Optimize queries
3. Implement caching
4. Increase heap size

```bash
# Increase JVM heap size
export JAVA_OPTS="-Xmx2g -Xms1g"
mvn spring-boot:run
```

### 2. Memory Leaks

#### Error: OutOfMemoryError

```
java.lang.OutOfMemoryError: Java heap space
```

**Solution:**

```bash
# Generate heap dump
jmap -dump:format=b,file=heapdump.hprof <PID>

# Analyze with Eclipse MAT or VisualVM

# Monitor memory usage
jstat -gc -t <PID> 5s
```

## Security Issues

### 1. CORS Problems

#### Error: CORS Policy Blocked

```
Access to fetch at 'http://localhost:8080/api/users' from origin 'http://localhost:3000' has been blocked by CORS policy
```

**Solution:**

```java
@Configuration
public class CorsConfig {

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.setAllowedOriginPatterns(List.of("*"));
        corsConfig.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        corsConfig.setAllowedHeaders(List.of("*"));
        corsConfig.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);

        return new CorsWebFilter(source);
    }
}
```

### 2. SSL/TLS Issues

#### Error: Certificate Problems

```
javax.net.ssl.SSLHandshakeException: sun.security.validator.ValidatorException: PKIX path building failed
```

**Solution:**

```yaml
# For development, disable SSL validation
spring:
  cloud:
    openfeign:
      httpclient:
        disable-ssl-validation: true
```

## Logging and Monitoring Issues

### 1. Missing Logs

#### Problem: No logs appearing

**Solution:**

```yaml
logging:
  level:
    com.banking: DEBUG
    org.springframework.security: DEBUG
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
  file:
    name: logs/application.log
```

### 2. Log Aggregation Issues

#### Problem: Logs not reaching centralized system

**Solution:**

1. Check log service connectivity
2. Verify log format
3. Check network policies

```bash
# Test logging service
curl -X POST http://localhost:8085/api/logs \
  -H "Content-Type: application/json" \
  -d '{"level":"INFO","message":"Test log","service":"test"}'
```

## Docker and Kubernetes Issues

### 1. Container Issues

#### Error: Container Won't Start

```bash
# Check container logs
docker logs <container-id>

# Check container status
docker ps -a

# Debug container
docker run -it <image> /bin/bash
```

#### Error: Out of Space

```bash
# Clean up Docker
docker system prune -a

# Remove unused volumes
docker volume prune
```

### 2. Kubernetes Issues

#### Error: Pod CrashLoopBackOff

```bash
# Check pod logs
kubectl logs <pod-name> -f

# Describe pod for events
kubectl describe pod <pod-name>

# Check resource limits
kubectl top pod <pod-name>
```

#### Error: Service Discovery in K8s

```yaml
# Ensure proper service configuration
apiVersion: v1
kind: Service
metadata:
  name: user-service
spec:
  selector:
    app: user-service
  ports:
    - port: 8081
      targetPort: 8081
```

## Development Environment Issues

### 1. IDE Problems

#### Error: Annotation Processing Not Working

**IntelliJ IDEA:**

1. File → Settings → Build → Compiler → Annotation Processors
2. Enable annotation processing
3. Rebuild project

#### Error: Hot Reload Not Working

**Spring Boot DevTools:**

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <scope>runtime</scope>
    <optional>true</optional>
</dependency>
```

### 2. Maven Issues

#### Error: Dependency Resolution Failed

```bash
# Clear Maven cache
rm -rf ~/.m2/repository

# Force update dependencies
mvn clean install -U

# Check for dependency conflicts
mvn dependency:tree
```

## Testing Issues

### 1. Test Failures

#### Error: Tests Pass Individually but Fail in Suite

**Solution:**

1. Check for shared state between tests
2. Use @DirtiesContext annotation
3. Ensure proper test isolation

```java
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class UserServiceTest {
    // Test methods
}
```

### 2. Mock Issues

#### Error: Stubbing Not Working

```java
// Ensure correct method signature
when(userRepository.findByUsername("testuser"))
    .thenReturn(Optional.of(user));

// For void methods
doNothing().when(userService).deleteUser(anyLong());
```

## Diagnostic Commands

### Service Health Check Script

```bash
#!/bin/bash

services=("eureka-server:8761" "user-service:8081" "account-service:8082" "transaction-service:8084" "loan-service:8086")

for service in "${services[@]}"; do
    IFS=':' read -r name port <<< "$service"
    echo "Checking $name on port $port..."

    if curl -sf "http://localhost:$port/actuator/health" > /dev/null; then
        echo "✅ $name is healthy"
    else
        echo "❌ $name is not responding"
    fi
done
```

### Log Analysis Script

```bash
#!/bin/bash

# Find errors in logs
grep -i "error\|exception\|failed" logs/*.log | tail -20

# Check for memory issues
grep -i "outofmemory\|heap space" logs/*.log

# Monitor real-time logs
tail -f logs/application.log | grep -i "error\|warn"
```

### Performance Monitoring

```bash
#!/bin/bash

# Monitor Java processes
jps -l

# Check heap usage
for pid in $(jps -q); do
    echo "PID: $pid"
    jstat -gc $pid
done

# Monitor system resources
watch -n 5 'free -h && echo && ps aux --sort=-%mem | head -10'
```

## Getting Help

### 1. Enable Debug Logging

```yaml
logging:
  level:
    com.banking: DEBUG
    org.springframework: DEBUG
    org.springframework.cloud: TRACE
    feign: DEBUG
```

### 2. Actuator Endpoints

```bash
# Health check
curl http://localhost:8081/actuator/health

# Environment info
curl http://localhost:8081/actuator/env

# Metrics
curl http://localhost:8081/actuator/metrics

# Thread dump
curl http://localhost:8081/actuator/threaddump
```

### 3. Useful Resources

- Spring Boot Documentation: https://spring.io/projects/spring-boot
- Spring Cloud Documentation: https://spring.io/projects/spring-cloud
- Stack Overflow: Tag questions with `spring-boot`, `microservices`
- GitHub Issues: Check project repository for known issues

## Emergency Procedures

### 1. Complete System Restart

```bash
# Stop all services
./stop-services.sh

# Clean temporary files
rm -rf logs/*.log
rm -rf target/
rm -rf *.db

# Rebuild and restart
mvn clean install
./start-services.sh
```

### 2. Database Reset

```bash
# For H2 databases
rm -rf *.db

# For persistent databases
# Execute schema recreation scripts
```

### 3. Configuration Backup and Restore

```bash
# Backup current configuration
tar -czf config-backup-$(date +%Y%m%d).tar.gz src/main/resources/application*

# Restore from backup
tar -xzf config-backup-20250623.tar.gz
```
