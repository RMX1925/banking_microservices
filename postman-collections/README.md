# Banking Microservices - Postman Test Collections

This directory contains comprehensive Postman test collections for the Banking Microservices platform. Each collection is designed to test specific services and functionality.

## Collections Overview

### Individual Service Collections

1. **User-Service-Tests.postman_collection.json**

   - Tests user registration, login, profile management
   - Includes authentication token handling
   - Tests all CRUD operations for users

2. **Account-Service-Tests.postman_collection.json**

   - Tests account creation, balance management
   - Includes account type validation (SAVINGS, CHECKING)
   - Tests account transactions and history
   - Includes logging integration verification

3. **Transaction-Service-Tests.postman_collection.json**

   - Tests transaction creation (deposits, withdrawals, transfers)
   - Validates transaction processing and balance updates
   - Includes transaction history and filtering
   - Tests logging integration

4. **Logging-Service-Tests.postman_collection.json**

   - Tests log submission (sync/async)
   - Tests log retrieval with various filters
   - Tests log search, statistics, and cleanup
   - Validates logging service health

5. **API-Gateway-Tests.postman_collection.json**

   - Tests all services through the API Gateway
   - Validates routing and load balancing
   - Tests authentication through gateway
   - Includes cross-service workflow testing

6. **Eureka-Server-Tests.postman_collection.json**

   - Tests service registration and discovery
   - Validates Eureka dashboard accessibility
   - Tests service instance retrieval

7. **Config-Server-Tests.postman_collection.json**

   - Tests configuration retrieval for all services
   - Validates config server health
   - Tests service-specific configurations

8. **End-to-End-Tests.postman_collection.json**
   - Complete system test workflow
   - Tests entire user journey from registration to transactions
   - Validates logging integration across all services
   - Includes system health checks and final verification

## Environment Configuration

Import the environment file: `Banking-Microservices-Local.postman_environment.json`

This environment includes all necessary variables:

- `baseUrl`: http://localhost:8080 (API Gateway)
- `eurekaUrl`: http://localhost:8761 (Eureka Server)
- `configServerUrl`: http://localhost:8888 (Config Server)
- `userServiceUrl`: http://localhost:8081 (User Service)
- `accountServiceUrl`: http://localhost:8082 (Account Service)
- `transactionServiceUrl`: http://localhost:8083 (Transaction Service)
- `loggingServiceUrl`: http://localhost:8084 (Logging Service)

## How to Use

### Prerequisites

1. Ensure all services are running:

   ```bash
   ./start-services.sh
   ```

2. Wait for all services to register with Eureka (check http://localhost:8761)

### Running Individual Service Tests

1. Import the desired collection into Postman
2. Import the environment file
3. Select the "Banking Microservices - Local" environment
4. Run the collection using Postman's Collection Runner

### Running End-to-End Tests

1. Import `End-to-End-Tests.postman_collection.json`
2. Import the environment file
3. Select the "Banking Microservices - Local" environment
4. Run the entire collection in sequence

**Note**: The End-to-End collection is designed to run in order and creates test data that subsequent tests rely on.

### Running Tests via Command Line (Newman)

Install Newman CLI:

```bash
npm install -g newman
```

Run a specific collection:

```bash
newman run postman-collections/End-to-End-Tests.postman_collection.json \
  -e Banking-Microservices-Local.postman_environment.json \
  --reporters cli,json \
  --reporter-json-export results.json
```

Run all collections:

```bash
# Health checks first
newman run postman-collections/Eureka-Server-Tests.postman_collection.json -e Banking-Microservices-Local.postman_environment.json

# Individual services
newman run postman-collections/User-Service-Tests.postman_collection.json -e Banking-Microservices-Local.postman_environment.json
newman run postman-collections/Account-Service-Tests.postman_collection.json -e Banking-Microservices-Local.postman_environment.json
newman run postman-collections/Transaction-Service-Tests.postman_collection.json -e Banking-Microservices-Local.postman_environment.json
newman run postman-collections/Logging-Service-Tests.postman_collection.json -e Banking-Microservices-Local.postman_environment.json

# Gateway tests
newman run postman-collections/API-Gateway-Tests.postman_collection.json -e Banking-Microservices-Local.postman_environment.json

# End-to-end tests
newman run postman-collections/End-to-End-Tests.postman_collection.json -e Banking-Microservices-Local.postman_environment.json
```

## Test Features

### Automatic Variable Management

- Collections automatically capture and use authentication tokens
- User IDs, account IDs, and transaction IDs are stored and reused
- Timestamps and correlation IDs are generated automatically

### Comprehensive Validation

- HTTP status code validation
- Response structure validation
- Business logic validation (balances, transaction types, etc.)
- Logging integration verification

### Error Handling

- Tests for both success and failure scenarios
- Validation of error responses
- Authentication and authorization testing

## Test Data

### Default Test Users

Collections create test users with timestamps to avoid conflicts:

- Username: `testuser{timestamp}` or `e2euser{timestamp}`
- Email: `testuser{timestamp}@example.com`
- Password: `password123`

### Account Types

- SAVINGS: Initial balance $1000
- CHECKING: Initial balance $500

### Transaction Types

- DEPOSIT: Add money to account
- WITHDRAWAL: Remove money from account
- TRANSFER: Move money between accounts

## Troubleshooting

### Common Issues

1. **Services not responding**

   - Check if all services are running: `./start-services.sh`
   - Verify Eureka registration: http://localhost:8761

2. **Authentication failures**

   - Ensure user registration completed successfully
   - Check if token is being captured in collection variables

3. **Transaction failures**

   - Verify accounts exist and have sufficient balance
   - Check account IDs are captured correctly

4. **Logging integration issues**
   - Verify logging service is running on port 8084
   - Check if logs are being created by testing other endpoints first

### Logs and Debugging

- Check service logs in the `logs/` directory
- Use Postman Console for request/response debugging
- Verify environment variables are set correctly

## Collection Maintenance

### Adding New Tests

1. Follow the existing pattern for test structure
2. Include proper test assertions
3. Update collection variables as needed
4. Add documentation for new endpoints

### Updating for New Services

1. Add service URL to environment file
2. Create new collection following existing patterns
3. Add service to End-to-End collection if applicable
4. Update this README

## Performance Testing

Collections can be used for basic load testing:

1. Use Postman Collection Runner with iterations
2. Use Newman with `--iteration-count` parameter
3. Monitor service performance and logging during tests

For advanced load testing, consider tools like JMeter or K6 using the API endpoints documented in these collections.
