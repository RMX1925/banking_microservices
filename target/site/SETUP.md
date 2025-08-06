# Development Setup Guide

## Prerequisites

### Required Software

- **Java 17+** (OpenJDK or Oracle JDK)
- **Maven 3.6+**
- **Git**
- **IDE** (IntelliJ IDEA, Eclipse, or VS Code)
- **Postman** (for API testing)

### Optional Tools

- **Docker** (for containerized deployment)
- **Redis** (for caching in production)
- **PostgreSQL/MySQL** (for production databases)

## Environment Setup

### 1. Java Installation

```bash
# Check Java version
java -version

# If Java 17 is not installed:
# On macOS with Homebrew
brew install openjdk@17

# On Ubuntu/Debian
sudo apt update
sudo apt install openjdk-17-jdk

# On Windows
# Download from https://adoptium.net/
```

### 2. Maven Installation

```bash
# Check Maven version
mvn -version

# On macOS with Homebrew
brew install maven

# On Ubuntu/Debian
sudo apt install maven

# On Windows
# Download from https://maven.apache.org/download.cgi
```

### 3. IDE Configuration

#### IntelliJ IDEA

1. Install Spring Boot plugin
2. Configure Java SDK to Java 17
3. Import as Maven project
4. Enable annotation processing

#### VS Code

1. Install Java Extension Pack
2. Install Spring Boot Extension Pack
3. Configure Java runtime

#### Eclipse

1. Install Spring Tools Suite (STS)
2. Import as Maven project

## Project Setup

### 1. Clone Repository

```bash
git clone <repository-url>
cd banking-microservices
```

### 2. Build Project

```bash
# Build all modules
mvn clean install

# Skip tests if needed
mvn clean install -DskipTests
```

### 3. Database Setup

#### H2 Console Access

Each service has its own H2 database accessible via:

- User Service: http://localhost:8081/h2-console
- Account Service: http://localhost:8082/h2-console
- Transaction Service: http://localhost:8084/h2-console
- Loan Service: http://localhost:8086/h2-console
- Logging Service: http://localhost:8085/h2-console

**Connection Details:**

- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (leave empty)

## Running the Application

### 1. Start Services in Order

#### Option A: Manual Start

```bash
# 1. Eureka Server (Service Discovery)
cd eureka-server
mvn spring-boot:run
# Wait for startup (check http://localhost:8761)

# 2. Config Server (Configuration Management)
cd ../config-server
mvn spring-boot:run
# Wait for startup

# 3. API Gateway
cd ../api-gateway
mvn spring-boot:run
# Wait for startup

# 4. Core Services (can be started in parallel)
cd ../user-service && mvn spring-boot:run &
cd ../account-service && mvn spring-boot:run &
cd ../transaction-service && mvn spring-boot:run &
cd ../loan-service && mvn spring-boot:run &
cd ../logging-service && mvn spring-boot:run &
```

#### Option B: Using Scripts

```bash
# Make scripts executable
chmod +x start-services.sh
chmod +x stop-services.sh

# Start all services
./start-services.sh

# Stop all services
./stop-services.sh
```

#### Option C: Using VS Code Tasks

1. Open VS Code
2. Use Ctrl+Shift+P → "Tasks: Run Task"
3. Select appropriate service tasks

### 2. Verify Services

#### Check Eureka Dashboard

- URL: http://localhost:8761
- Verify all services are registered

#### Health Checks

```bash
# Direct service health checks
curl http://localhost:8081/actuator/health  # User Service
curl http://localhost:8082/actuator/health  # Account Service
curl http://localhost:8084/actuator/health  # Transaction Service
curl http://localhost:8086/actuator/health  # Loan Service
curl http://localhost:8085/actuator/health  # Logging Service

# Through API Gateway
curl http://localhost:8080/user-service/actuator/health
curl http://localhost:8080/account-service/actuator/health
curl http://localhost:8080/transaction-service/actuator/health
curl http://localhost:8080/loan-service/actuator/health
```

## Development Workflow

### 1. Code Structure

```
banking-microservices/
├── eureka-server/           # Service Discovery
├── config-server/          # Configuration Management
├── api-gateway/            # API Gateway
├── user-service/           # User Management
├── account-service/        # Account Operations
├── transaction-service/    # Transaction Processing
├── loan-service/           # Loan Management
├── logging-service/        # Centralized Logging
├── docs/                   # Documentation
├── postman/               # API Testing Collections
└── scripts/               # Utility Scripts
```

### 2. Adding New Features

#### For Existing Services

1. Create feature branch
2. Add DTOs in `dto` package
3. Update entities if needed
4. Add repository methods
5. Implement service layer
6. Add controller endpoints
7. Write unit tests
8. Update API documentation

#### For New Services

1. Create new Maven module
2. Add dependencies in `pom.xml`
3. Configure `application.properties`
4. Implement service structure
5. Register with Eureka
6. Add to API Gateway routes
7. Update documentation

### 3. Testing

#### Unit Tests

```bash
# Run tests for specific service
cd user-service
mvn test

# Run all tests
mvn test -f pom.xml
```

#### Integration Tests

```bash
# Run integration tests
mvn verify
```

#### API Testing

1. Import Postman collection
2. Set environment variables
3. Run test scenarios

### 4. Debugging

#### Service Logs

```bash
# View logs
tail -f logs/application.log

# Or check console output when running with mvn spring-boot:run
```

#### Database Issues

1. Check H2 console for data
2. Verify connection strings
3. Check for port conflicts

#### Service Communication Issues

1. Verify Eureka registration
2. Check service discovery
3. Test inter-service communication

## Configuration Management

### Environment-Specific Properties

```
application.yml              # Default configuration
application-dev.yml          # Development environment
application-test.yml         # Test environment
application-prod.yml         # Production environment
```

### Common Configuration

- JWT secret keys
- Database connections
- Service ports
- Eureka configuration

## Docker Development (Optional)

### 1. Build Docker Images

```bash
# Build all services
docker-compose build

# Build specific service
docker build -t banking/user-service ./user-service
```

### 2. Run with Docker Compose

```bash
# Start all services
docker-compose up

# Start in background
docker-compose up -d

# Stop services
docker-compose down
```

## Common Issues and Solutions

### 1. Port Conflicts

```bash
# Check ports in use
netstat -tulpn | grep LISTEN

# Kill process on specific port
kill $(lsof -t -i:8080)
```

### 2. Service Registration Issues

- Ensure Eureka server is running first
- Check network connectivity
- Verify service configuration

### 3. JWT Token Issues

- Check token expiration
- Verify JWT secret configuration
- Ensure proper header format

### 4. Database Connection Issues

- Check H2 console access
- Verify JDBC URL
- Check for data initialization issues

## Best Practices

### 1. Code Standards

- Follow Spring Boot conventions
- Use proper package structure
- Implement proper exception handling
- Add comprehensive logging

### 2. Security

- Never commit secrets to version control
- Use environment variables for sensitive data
- Implement proper input validation
- Follow OWASP security guidelines

### 3. Performance

- Use proper JPA relationships
- Implement pagination for large datasets
- Add caching where appropriate
- Monitor service performance

### 4. Testing

- Write unit tests for business logic
- Add integration tests for APIs
- Test service interactions
- Validate error scenarios
