# Banking Microservices Application

## Overview

This is a comprehensive Spring Boot microservices-based banking application that demonstrates modern microservices architecture patterns. The system provides core banking functionalities including user management, account operations, transactions, and loan services.

## Architecture

The application follows a microservices architecture with the following key components:

- **Service Discovery**: Eureka Server for service registration and discovery
- **API Gateway**: Spring Cloud Gateway for routing and load balancing
- **Configuration Management**: Spring Cloud Config Server
- **Individual Services**: User, Account, Transaction, and Loan services
- **Centralized Logging**: Dedicated logging service for audit trails
- **Security**: JWT-based authentication and authorization

## Services Overview

| Service             | Port | Purpose                          | Database |
| ------------------- | ---- | -------------------------------- | -------- |
| Eureka Server       | 8761 | Service Discovery                | N/A      |
| Config Server       | 8888 | Configuration Management         | N/A      |
| API Gateway         | 8080 | Request Routing                  | N/A      |
| User Service        | 8081 | User Management & Authentication | H2       |
| Account Service     | 8082 | Account Operations               | H2       |
| Transaction Service | 8084 | Transaction Processing           | H2       |
| Loan Service        | 8086 | Loan Management                  | H2       |
| Logging Service     | 8085 | Centralized Logging              | H2       |

## Quick Start

### Prerequisites

- Java 17+
- Maven 3.6+
- Git

### Setup and Run

1. **Clone the repository**

   ```bash
   git clone <repository-url>
   cd banking-microservices
   ```

2. **Build all services**

   ```bash
   mvn clean install
   ```

3. **Start services in order**

   ```bash
   # 1. Start Eureka Server
   cd eureka-server && mvn spring-boot:run &

   # 2. Start Config Server
   cd ../config-server && mvn spring-boot:run &

   # 3. Start API Gateway
   cd ../api-gateway && mvn spring-boot:run &

   # 4. Start Core Services
   cd ../user-service && mvn spring-boot:run &
   cd ../account-service && mvn spring-boot:run &
   cd ../transaction-service && mvn spring-boot:run &
   cd ../loan-service && mvn spring-boot:run &
   cd ../logging-service && mvn spring-boot:run &
   ```

4. **Access the application**
   - Eureka Dashboard: http://localhost:8761
   - API Gateway: http://localhost:8080
   - Service Health Checks: http://localhost:8080/{service-name}/actuator/health

## API Documentation

### Authentication

All protected endpoints require JWT authentication. Include the token in the Authorization header:

```
Authorization: Bearer <jwt-token>
```

### Core Endpoints

#### User Service (via Gateway: http://localhost:8080/user-service)

- **POST** `/api/users/register` - Register new user
- **POST** `/api/users/login` - User login
- **GET** `/api/users/profile` - Get user profile
- **PUT** `/api/users/profile` - Update user profile

#### Account Service (via Gateway: http://localhost:8080/account-service)

- **POST** `/api/accounts` - Create new account
- **GET** `/api/accounts` - Get user accounts
- **GET** `/api/accounts/{id}` - Get account by ID
- **PUT** `/api/accounts/{id}` - Update account

#### Transaction Service (via Gateway: http://localhost:8080/transaction-service)

- **POST** `/api/transactions/transfer` - Transfer money
- **POST** `/api/transactions/deposit` - Deposit money
- **POST** `/api/transactions/withdraw` - Withdraw money
- **GET** `/api/transactions/account/{accountId}` - Get account transactions

#### Loan Service (via Gateway: http://localhost:8080/loan-service)

- **POST** `/api/loans/apply` - Apply for loan
- **PUT** `/api/loans/{id}/approve` - Approve loan
- **PUT** `/api/loans/{id}/disburse` - Disburse loan
- **GET** `/api/loans/user/{userId}` - Get loans by user
- **GET** `/api/loans/account/{accountId}` - Get loans by account

## Security

- JWT-based authentication
- Role-based access control (ADMIN, CUSTOMER)
- Password encryption using BCrypt
- Secure inter-service communication

## Testing

### Unit Tests

```bash
mvn test
```

### Integration Tests

```bash
mvn verify
```

### API Testing with Postman

Import the collection: `Banking-Microservices-API.postman_collection.json`

## Monitoring and Health Checks

- Spring Boot Actuator endpoints for health monitoring
- Eureka dashboard for service status
- Custom health indicators for database connectivity

## Configuration

- Externalized configuration through Config Server
- Environment-specific properties
- JWT secret configuration
- Database connection settings

## Development Guidelines

1. Follow Spring Boot best practices
2. Use proper package structure
3. Implement DTOs for data transfer
4. Use validation annotations
5. Follow RESTful API conventions
6. Consider transaction boundaries in microservices

## Troubleshooting

### Common Issues

1. **Service not registering with Eureka**

   - Check Eureka server is running
   - Verify service configuration

2. **JWT Token Issues**

   - Ensure token is not expired
   - Verify JWT secret configuration

3. **Database Connection Issues**
   - Check H2 console: http://localhost:{port}/h2-console
   - Verify database URL configuration

## Contributing

1. Fork the repository
2. Create feature branch
3. Commit changes
4. Create pull request

## License

This project is licensed under the MIT License.
