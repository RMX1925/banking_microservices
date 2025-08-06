# Banking Microservices API Testing Guide

This directory contains comprehensive Postman collections and testing tools for the Banking Microservices application.

## 📁 Files Included

- `Banking-Microservices-API.postman_collection.json` - Complete API collection
- `Banking-Microservices-Local.postman_environment.json` - Local environment variables
- `run-api-tests.sh` - Automated test runner script

## 🚀 Quick Start

### Option 1: Using Postman GUI

1. **Import Collection:**

   - Open Postman
   - Click "Import" button
   - Select `Banking-Microservices-API.postman_collection.json`

2. **Import Environment:**

   - Click "Import" button
   - Select `Banking-Microservices-Local.postman_environment.json`
   - Select the "Banking Microservices - Local" environment

3. **Start Testing:**
   - Ensure all services are running (`./start-services.sh`)
   - Execute requests in the following order:
     1. **User Service** → Register User
     2. **User Service** → Login User (saves auth token automatically)
     3. **Account Service** → Create Account
     4. **Transaction Service** → Make transactions

### Option 2: Using Newman CLI

1. **Install Newman:**

   ```bash
   npm install -g newman
   ```

2. **Run Tests:**
   ```bash
   ./run-api-tests.sh
   ```

## 📋 API Collection Structure

### 🔐 User Service

- **Register User** - Create new user account
- **Login User** - Authenticate and get JWT token
- **Get User Profile** - Retrieve current user info
- **Get User by ID** - Fetch user details

### 🏦 Account Service

- **Create Account** - Create savings account
- **Create Checking Account** - Create checking account for transfers
- **Get Account by ID** - Retrieve account details
- **Get Accounts by User ID** - List all user accounts
- **Get Account Balance** - Check current balance
- **Credit Account** - Add funds to account
- **Debit Account** - Remove funds from account

### 💰 Transaction Service

- **Make Deposit** - Deposit money to account
- **Make Withdrawal** - Withdraw money from account
- **Transfer Money** - Transfer between accounts
- **Get Transaction by ID** - Retrieve transaction details
- **Get Account Transaction History** - Account transaction list
- **Get User Transaction History** - All user transactions

### 🏥 Health Checks

- **Eureka Server Health** - Service discovery status
- **API Gateway Health** - Gateway status and registered services
- **User Service Health** - User service status
- **Account Service Health** - Account service status
- **Transaction Service Health** - Transaction service status

## 🔧 Environment Variables

The collection uses these variables (automatically managed):

| Variable            | Description              | Auto-Set                   |
| ------------------- | ------------------------ | -------------------------- |
| `baseUrl`           | API Gateway URL          | ✅                         |
| `authToken`         | JWT authentication token | ✅ (from login)            |
| `userId`            | User ID                  | ✅ (from registration)     |
| `accountId`         | Primary account ID       | ✅ (from account creation) |
| `checkingAccountId` | Checking account ID      | ✅ (from checking account) |
| `transactionId`     | Transaction ID           | ✅ (from transactions)     |

## 📊 Test Flow

### Complete Test Sequence:

1. **Setup Phase:**

   ```
   Health Checks → Ensure all services are running
   ```

2. **User Management:**

   ```
   Register User → Login User → Get User Profile
   ```

3. **Account Management:**

   ```
   Create Savings Account → Create Checking Account → Get Account Details
   ```

4. **Transaction Operations:**

   ```
   Make Deposit → Check Balance → Make Withdrawal → Transfer Money
   ```

5. **History & Reporting:**
   ```
   Get Transaction History → Get Account History → Get User History
   ```

## 🧪 Sample Test Data

### User Registration:

```json
{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe",
  "phoneNumber": "1234567890"
}
```

### Account Creation:

```json
{
  "userId": "{{userId}}",
  "accountType": "SAVINGS",
  "initialDeposit": 1000.0,
  "currencyCode": "USD"
}
```

### Transaction Example:

```json
{
  "accountId": "{{accountId}}",
  "amount": 500.0,
  "description": "Salary deposit",
  "currencyCode": "USD"
}
```

## 🔍 Testing Tips

1. **Run in Order:** Execute User Service → Account Service → Transaction Service
2. **Check Responses:** Verify HTTP status codes and response structure
3. **Monitor Services:** Use health check endpoints to verify service status
4. **Authentication:** JWT token is automatically captured and used
5. **Variables:** Collection variables are auto-populated from responses

## 🐛 Troubleshooting

### Common Issues:

1. **401 Unauthorized:**

   - Ensure you've logged in successfully
   - Check that JWT token is in `authToken` variable

2. **Service Unavailable:**

   - Verify all services are running: `./start-services.sh`
   - Check health endpoints

3. **404 Not Found:**

   - Ensure correct base URL (http://localhost:8080)
   - Verify service registration in Eureka (http://localhost:8761)

4. **Invalid Account/User ID:**
   - Run requests in sequence to populate variables
   - Check that registration and account creation succeeded

## 📈 Expected Results

### Successful Registration:

```http
HTTP/1.1 201 Created
{
    "id": 1,
    "username": "johndoe",
    "email": "john@example.com",
    "firstName": "John",
    "lastName": "Doe"
}
```

### Successful Login:

```http
HTTP/1.1 200 OK
{
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "type": "Bearer",
    "username": "johndoe"
}
```

### Successful Account Creation:

```http
HTTP/1.1 201 Created
{
    "id": 1,
    "accountNumber": "ACC-001",
    "accountType": "SAVINGS",
    "balance": 1000.00,
    "status": "ACTIVE"
}
```

## 🔗 Service URLs

- **API Gateway:** http://localhost:8080
- **Eureka Dashboard:** http://localhost:8761
- **User Service Swagger:** http://localhost:8081/swagger-ui.html
- **Account Service Swagger:** http://localhost:8082/swagger-ui.html
- **Transaction Service Swagger:** http://localhost:8083/swagger-ui.html

## 📝 Notes

- All monetary amounts are in decimal format (e.g., 1000.00)
- Account types: SAVINGS, CHECKING, BUSINESS, CREDIT
- Transaction types: DEPOSIT, WITHDRAWAL, TRANSFER
- Currency codes follow ISO 4217 standard (USD, EUR, etc.)
- JWT tokens have expiration - re-login if needed
