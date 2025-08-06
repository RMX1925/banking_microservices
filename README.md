# Banking Microservices Application

A comprehensive banking application built with Spring Boot microservices architecture, featuring user management, account operations, and transaction processing.

## Architecture

This application follows a microservices architecture pattern with the following components:

### Core Services

1. **Eureka Server** (Port 8761) - Service Discovery
2. **API Gateway** (Port 8080) - Single entry point for all client requests
3. **User Service** (Port 8081) - User registration, authentication, and management
4. **Account Service** (Port 8082) - Bank account management and operations
5. **Transaction Service** (Port 8083) - Transaction processing and history
6. **Logging Service** (Port 8084) - Centralized logging and audit trail

### Technology Stack

- **Spring Boot 3.3.0** - Application framework
- **Spring Cloud 2023.0.1** - Microservices infrastructure
- **Java 17** - Programming language
- **Maven** - Dependency management
- **H2 Database** - In-memory database for development
- **Spring Security** - Authentication and authorization
- **JWT** - Token-based authentication
- **OpenFeign** - Inter-service communication
- **Spring Cloud Gateway** - API Gateway
- **Eureka** - Service discovery
- **OpenAPI/Swagger** - API documentation
- **MapStruct** - Object mapping
- **Lombok** - Boilerplate code reduction

## Features

### User Management

- User registration and authentication
- JWT-based security
- Role-based access control (CUSTOMER, ADMIN)
- User profile management

### Account Management

- Multiple account types (SAVINGS, CHECKING, BUSINESS, CREDIT)
- Account creation and management
- Balance inquiries
- Account status management
- Different interest rates by account type

### Transaction Processing

- Deposits and withdrawals
- Account-to-account transfers
- Transaction history and reporting
- Real-time balance updates
- Transaction status tracking

### System Features

- Service discovery and registration
- API gateway with routing and security
- Local configuration management using application.properties
- Comprehensive error handling
- Actuator endpoints for monitoring
- API documentation with Swagger
- Centralized logging service

## Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Running the Application

#### Option 1: Use the startup script (Recommended)

```bash
./start-services.sh
```

This script will automatically start all services in the correct order and wait for each service to be ready before starting the next one.

#### Option 2: Manual startup

1. **Start Eureka Server first:**

   ```bash
   cd eureka-server
   mvn spring-boot:run
   ```

2. **Start the API Gateway:**

   ```bash
   cd api-gateway
   mvn spring-boot:run
   ```

3. **Start the business services:**

   ```bash
   # Start User Service
   cd user-service
   mvn spring-boot:run

   # Start Account Service
   cd account-service
   mvn spring-boot:run

   # Start Transaction Service
   cd transaction-service
   mvn spring-boot:run

   # Start Logging Service
   cd logging-service
   mvn spring-boot:run
   ```

### Service URLs

- **Eureka Dashboard**: http://localhost:8761
- **API Gateway**: http://localhost:8080
- **User Service**: http://localhost:8081
- **Account Service**: http://localhost:8082
- **Transaction Service**: http://localhost:8083
- **Logging Service**: http://localhost:8084

### API Documentation

Once the services are running, you can access the Swagger UI for each service:

- **User Service API**: http://localhost:8081/swagger-ui.html
- **Account Service API**: http://localhost:8082/swagger-ui.html
- **Transaction Service API**: http://localhost:8083/swagger-ui.html
- **Logging Service API**: http://localhost:8084/swagger-ui.html

## API Examples

### User Registration

```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "email": "john@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe",
    "phoneNumber": "1234567890"
  }'
```

### User Login

```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "password": "password123"
  }'
```

### Create Account

```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "userId": 1,
    "accountType": "SAVINGS",
    "initialDeposit": 1000.00,
    "currencyCode": "USD"
  }'
```

### Make Deposit

```bash
curl -X POST http://localhost:8080/api/transactions/deposit \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "accountId": 1,
    "amount": 500.00,
    "description": "Salary deposit",
    "currencyCode": "USD"
  }'
```

### Transfer Money

```bash
curl -X POST http://localhost:8080/api/transactions/transfer \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "fromAccountId": 1,
    "toAccountId": 2,
    "amount": 200.00,
    "description": "Transfer to savings",
    "currencyCode": "USD"
  }'
```

## Development

### Database

The application uses H2 in-memory database for development. You can access the H2 console at:

- http://localhost:8081/h2-console (User Service)
- http://localhost:8082/h2-console (Account Service)
- http://localhost:8083/h2-console (Transaction Service)
- http://localhost:8084/h2-console (Logging Service)

**Connection Details:**

- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: `password`

### Building the Project

```bash
# Build all services
mvn clean install

# Build individual service
cd user-service
mvn clean install
```

### Testing

```bash
# Run tests for all services
mvn test

# Run tests for individual service
cd user-service
mvn test
```

## Configuration

The application uses local configuration files (`application.properties`) for each service, eliminating the need for a centralized config server. This provides better service independence and simpler deployment.

### Configuration Files

Each service has its own `application.properties` file located in `src/main/resources/`:

- `eureka-server/src/main/resources/application.properties`
- `api-gateway/src/main/resources/application.properties`
- `user-service/src/main/resources/application.properties`
- `account-service/src/main/resources/application.properties`
- `transaction-service/src/main/resources/application.properties`
- `logging-service/src/main/resources/application.properties`

### Environment-specific Configuration

You can create environment-specific configuration files:

- `application.properties` - Default configuration
- `application-dev.properties` - Development environment
- `application-prod.properties` - Production environment

Use Spring profiles to activate different environments:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## Monitoring

Each service includes Spring Boot Actuator for monitoring and health checks:

- **Health Check**: http://localhost:808X/actuator/health
- **Metrics**: http://localhost:808X/actuator/metrics
- **Info**: http://localhost:808X/actuator/info

## Security

The application implements JWT-based authentication:

1. Users register/login through the User Service
2. JWT tokens are issued upon successful authentication
3. API Gateway validates tokens for protected endpoints
4. Inter-service communication is secured

## Scalability

The microservices architecture allows for:

- Independent scaling of services
- Technology diversity (different databases, frameworks per service)
- Fault isolation
- Independent deployments

## Future Enhancements

- [ ] Database persistence (PostgreSQL/MySQL)
- [ ] Redis caching
- [ ] Event-driven architecture with message queues
- [ ] Circuit breakers (Hystrix/Resilience4j)
- [ ] Distributed tracing (Sleuth/Zipkin)
- [ ] Docker containerization
- [ ] Kubernetes deployment
- [ ] Comprehensive test coverage
- [ ] Performance monitoring
- [ ] Log aggregation (ELK Stack)

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details.
