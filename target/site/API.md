# API Documentation

## Authentication

### User Registration

```http
POST /user-service/api/users/register
Content-Type: application/json

{
  "username": "johndoe",
  "password": "password123",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "phoneNumber": "1234567890"
}
```

**Response:**

```json
{
  "id": 1,
  "username": "johndoe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "phoneNumber": "1234567890",
  "role": "CUSTOMER",
  "createdAt": "2025-06-23T10:00:00"
}
```

### User Login

```http
POST /user-service/api/users/login
Content-Type: application/json

{
  "username": "johndoe",
  "password": "password123"
}
```

**Response:**

```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "user": {
    "id": 1,
    "username": "johndoe",
    "role": "CUSTOMER"
  }
}
```

## Account Management

### Create Account

```http
POST /account-service/api/accounts
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "accountType": "SAVINGS",
  "initialBalance": 1000.00
}
```

**Response:**

```json
{
  "id": 1,
  "accountNumber": "ACC-1234567890",
  "accountType": "SAVINGS",
  "balance": 1000.0,
  "status": "ACTIVE",
  "createdAt": "2025-06-23T10:00:00"
}
```

### Get User Accounts

```http
GET /account-service/api/accounts
Authorization: Bearer <jwt-token>
```

**Response:**

```json
[
  {
    "id": 1,
    "accountNumber": "ACC-1234567890",
    "accountType": "SAVINGS",
    "balance": 1000.0,
    "status": "ACTIVE",
    "createdAt": "2025-06-23T10:00:00"
  }
]
```

## Transaction Operations

### Transfer Money

```http
POST /transaction-service/api/transactions/transfer
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "fromAccountId": 1,
  "toAccountId": 2,
  "amount": 500.00,
  "description": "Transfer to friend"
}
```

**Response:**

```json
{
  "id": 1,
  "transactionNumber": "TXN-1234567890",
  "fromAccountId": 1,
  "toAccountId": 2,
  "amount": 500.0,
  "transactionType": "TRANSFER",
  "status": "COMPLETED",
  "description": "Transfer to friend",
  "createdAt": "2025-06-23T10:00:00"
}
```

### Deposit Money

```http
POST /transaction-service/api/transactions/deposit
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "accountId": 1,
  "amount": 1000.00,
  "description": "Salary deposit"
}
```

### Withdraw Money

```http
POST /transaction-service/api/transactions/withdraw
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "accountId": 1,
  "amount": 200.00,
  "description": "ATM withdrawal"
}
```

### Get Account Transactions

```http
GET /transaction-service/api/transactions/account/1
Authorization: Bearer <jwt-token>
```

**Response:**

```json
[
  {
    "id": 1,
    "transactionNumber": "TXN-1234567890",
    "fromAccountId": 1,
    "toAccountId": 2,
    "amount": 500.0,
    "transactionType": "TRANSFER",
    "status": "COMPLETED",
    "description": "Transfer to friend",
    "createdAt": "2025-06-23T10:00:00"
  }
]
```

## Loan Management

### Apply for Loan

```http
POST /loan-service/api/loans/apply
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "accountId": 1,
  "loanType": "PERSONAL",
  "principalAmount": 10000.00,
  "interestRate": 8.5,
  "termMonths": 24
}
```

**Response:**

```json
{
  "id": 1,
  "loanNumber": "LOAN-1234567890",
  "userId": 1,
  "accountId": 1,
  "loanType": "PERSONAL",
  "principalAmount": 10000.0,
  "outstandingAmount": 10000.0,
  "interestRate": 8.5,
  "termMonths": 24,
  "status": "PENDING",
  "appliedAt": "2025-06-23T10:00:00"
}
```

### Approve Loan (Admin Only)

```http
PUT /loan-service/api/loans/1/approve
Authorization: Bearer <admin-jwt-token>
```

### Disburse Loan (Admin Only)

```http
PUT /loan-service/api/loans/1/disburse
Authorization: Bearer <admin-jwt-token>
```

### Get Loans by User

```http
GET /loan-service/api/loans/user/1
Authorization: Bearer <jwt-token>
```

### Get Loans by Account

```http
GET /loan-service/api/loans/account/1
Authorization: Bearer <jwt-token>
```

**Response:**

```json
[
  {
    "id": 1,
    "loanNumber": "LOAN-1234567890",
    "userId": 1,
    "accountId": 1,
    "loanType": "PERSONAL",
    "principalAmount": 10000.0,
    "outstandingAmount": 10000.0,
    "interestRate": 8.5,
    "termMonths": 24,
    "status": "APPROVED",
    "appliedAt": "2025-06-23T10:00:00",
    "approvedAt": "2025-06-23T11:00:00"
  }
]
```

## Error Responses

All endpoints return standardized error responses:

```json
{
  "code": "ERROR_CODE",
  "error": "Error Type",
  "message": "Detailed error message",
  "timestamp": "2025-06-23T10:00:00",
  "status": 400
}
```

## Status Codes

- **200 OK** - Successful request
- **201 Created** - Resource created successfully
- **400 Bad Request** - Invalid request data
- **401 Unauthorized** - Authentication required
- **403 Forbidden** - Insufficient permissions
- **404 Not Found** - Resource not found
- **409 Conflict** - Resource already exists
- **500 Internal Server Error** - Server error

## Rate Limiting

API endpoints are subject to rate limiting:

- 100 requests per minute for authenticated users
- 20 requests per minute for unauthenticated endpoints

## Pagination

List endpoints support pagination:

```http
GET /api/endpoint?page=0&size=20&sort=createdAt,desc
```

## Swagger/OpenAPI

Access interactive API documentation:

- User Service: http://localhost:8081/swagger-ui.html
- Account Service: http://localhost:8082/swagger-ui.html
- Transaction Service: http://localhost:8084/swagger-ui.html
- Loan Service: http://localhost:8086/swagger-ui.html

Or through the gateway:

- http://localhost:8080/user-service/swagger-ui.html
- http://localhost:8080/account-service/swagger-ui.html
- http://localhost:8080/transaction-service/swagger-ui.html
- http://localhost:8080/loan-service/swagger-ui.html
