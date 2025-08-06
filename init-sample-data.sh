#!/bin/bash

# Sample data initialization script for Banking Microservices
# This script creates sample users, accounts, and transactions for testing

API_BASE_URL="http://localhost:8080"

echo "🔧 Initializing sample data for Banking Microservices"
echo "====================================================="

# Wait for services to be ready
sleep 5

# Function to make API calls with error handling
api_call() {
    local method=$1
    local endpoint=$2
    local data=$3
    local description=$4
    local token=$5
    
    echo "📤 $description..."
    
    local auth_header=""
    if [ ! -z "$token" ]; then
        auth_header="-H \"Authorization: Bearer $token\""
    fi
    
    local response
    if [ "$method" = "POST" ]; then
        response=$(curl -s -X POST "$API_BASE_URL$endpoint" \
            -H "Content-Type: application/json" \
            $auth_header \
            -d "$data")
    elif [ "$method" = "GET" ]; then
        response=$(curl -s -X GET "$API_BASE_URL$endpoint" \
            $auth_header)
    fi
    
    echo "   Response: $response"
    echo "$response"
}

# 1. Register users
echo ""
echo "👤 Creating sample users..."

USER1_RESPONSE=$(api_call "POST" "/api/users/register" '{
    "username": "alice_smith",
    "email": "alice@example.com",
    "password": "password123",
    "firstName": "Alice",
    "lastName": "Smith",
    "phoneNumber": "555-0101"
}' "Registering Alice Smith")

USER2_RESPONSE=$(api_call "POST" "/api/users/register" '{
    "username": "bob_johnson",
    "email": "bob@example.com",
    "password": "password123",
    "firstName": "Bob",
    "lastName": "Johnson",
    "phoneNumber": "555-0102"
}' "Registering Bob Johnson")

USER3_RESPONSE=$(api_call "POST" "/api/users/register" '{
    "username": "carol_davis",
    "email": "carol@example.com",
    "password": "password123",
    "firstName": "Carol",
    "lastName": "Davis",
    "phoneNumber": "555-0103"
}' "Registering Carol Davis")

# Extract tokens (basic extraction - in real scenario you'd use jq)
ALICE_TOKEN=$(echo $USER1_RESPONSE | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
BOB_TOKEN=$(echo $USER2_RESPONSE | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
CAROL_TOKEN=$(echo $USER3_RESPONSE | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

echo ""
echo "🏛️ Creating sample accounts..."

# 2. Create accounts for users
ALICE_SAVINGS=$(api_call "POST" "/api/accounts" '{
    "userId": 1,
    "accountType": "SAVINGS",
    "initialDeposit": 5000.00,
    "currencyCode": "USD"
}' "Creating Alice'\''s Savings Account" "$ALICE_TOKEN")

ALICE_CHECKING=$(api_call "POST" "/api/accounts" '{
    "userId": 1,
    "accountType": "CHECKING",
    "initialDeposit": 2000.00,
    "currencyCode": "USD"
}' "Creating Alice'\''s Checking Account" "$ALICE_TOKEN")

BOB_SAVINGS=$(api_call "POST" "/api/accounts" '{
    "userId": 2,
    "accountType": "SAVINGS",
    "initialDeposit": 3000.00,
    "currencyCode": "USD"
}' "Creating Bob'\''s Savings Account" "$BOB_TOKEN")

BOB_BUSINESS=$(api_call "POST" "/api/accounts" '{
    "userId": 2,
    "accountType": "BUSINESS",
    "initialDeposit": 10000.00,
    "currencyCode": "USD"
}' "Creating Bob'\''s Business Account" "$BOB_TOKEN")

CAROL_CHECKING=$(api_call "POST" "/api/accounts" '{
    "userId": 3,
    "accountType": "CHECKING",
    "initialDeposit": 1500.00,
    "currencyCode": "USD"
}' "Creating Carol'\''s Checking Account" "$CAROL_TOKEN")

echo ""
echo "💰 Creating sample transactions..."

# 3. Create sample transactions
sleep 2

# Deposits
api_call "POST" "/api/transactions/deposit" '{
    "accountId": 1,
    "amount": 1000.00,
    "description": "Salary deposit",
    "currencyCode": "USD"
}' "Processing salary deposit for Alice" "$ALICE_TOKEN"

api_call "POST" "/api/transactions/deposit" '{
    "accountId": 3,
    "amount": 2500.00,
    "description": "Freelance payment",
    "currencyCode": "USD"
}' "Processing freelance payment for Bob" "$BOB_TOKEN"

sleep 1

# Withdrawals
api_call "POST" "/api/transactions/withdraw" '{
    "accountId": 2,
    "amount": 300.00,
    "description": "ATM withdrawal",
    "currencyCode": "USD"
}' "Processing ATM withdrawal for Alice" "$ALICE_TOKEN"

api_call "POST" "/api/transactions/withdraw" '{
    "accountId": 5,
    "amount": 200.00,
    "description": "Cash withdrawal",
    "currencyCode": "USD"
}' "Processing cash withdrawal for Carol" "$CAROL_TOKEN"

sleep 1

# Transfers
api_call "POST" "/api/transactions/transfer" '{
    "fromAccountId": 1,
    "toAccountId": 2,
    "amount": 500.00,
    "description": "Transfer to checking",
    "currencyCode": "USD"
}' "Processing transfer from Alice'\''s savings to checking" "$ALICE_TOKEN"

api_call "POST" "/api/transactions/transfer" '{
    "fromAccountId": 4,
    "toAccountId": 3,
    "amount": 1000.00,
    "description": "Business to personal transfer",
    "currencyCode": "USD"
}' "Processing business to personal transfer for Bob" "$BOB_TOKEN"

echo ""
echo "✅ Sample data initialization completed!"
echo ""
echo "📊 Summary:"
echo "   - Created 3 users (alice_smith, bob_johnson, carol_davis)"
echo "   - Created 5 accounts (2 for Alice, 2 for Bob, 1 for Carol)"
echo "   - Processed 6 transactions (2 deposits, 2 withdrawals, 2 transfers)"
echo ""
echo "🔗 You can now test the APIs using:"
echo "   - Eureka Dashboard: http://localhost:8761"
echo "   - API Gateway: http://localhost:8080"
echo "   - Swagger UIs:"
echo "     • User Service: http://localhost:8081/swagger-ui.html"
echo "     • Account Service: http://localhost:8082/swagger-ui.html"
echo "     • Transaction Service: http://localhost:8083/swagger-ui.html"
echo ""
echo "🔑 Sample login credentials:"
echo "   Username: alice_smith, Password: password123"
echo "   Username: bob_johnson, Password: password123"
echo "   Username: carol_davis, Password: password123"
