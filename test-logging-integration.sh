#!/bin/bash

# Test script for Banking Microservices with Logging Integration
echo "🧪 Testing Banking Microservices with Integrated Logging"
echo "========================================================="

API_GATEWAY="http://localhost:8080"
LOGGING_SERVICE="http://localhost:8084"

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${BLUE}1. Creating a new user...${NC}"
USER_RESPONSE=$(curl -s -X POST "$API_GATEWAY/api/users" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phone": "1234567890",
    "address": "123 Main St, City, State"
  }')

echo "User created: $USER_RESPONSE"
USER_ID=$(echo $USER_RESPONSE | grep -o '"id":[0-9]*' | grep -o '[0-9]*')
echo -e "${GREEN}User ID: $USER_ID${NC}"

echo -e "\n${BLUE}2. Creating an account for the user...${NC}"
ACCOUNT_RESPONSE=$(curl -s -X POST "$API_GATEWAY/api/accounts" \
  -H "Content-Type: application/json" \
  -d "{
    \"userId\": $USER_ID,
    \"accountType\": \"CHECKING\",
    \"initialDeposit\": 1000.00
  }")

echo "Account created: $ACCOUNT_RESPONSE"
ACCOUNT_ID=$(echo $ACCOUNT_RESPONSE | grep -o '"id":[0-9]*' | grep -o '[0-9]*')
echo -e "${GREEN}Account ID: $ACCOUNT_ID${NC}"

echo -e "\n${BLUE}3. Making a deposit transaction...${NC}"
DEPOSIT_RESPONSE=$(curl -s -X POST "$API_GATEWAY/api/transactions/deposit" \
  -H "Content-Type: application/json" \
  -d "{
    \"accountId\": $ACCOUNT_ID,
    \"amount\": 500.00,
    \"description\": \"Test deposit transaction\"
  }")

echo "Deposit transaction: $DEPOSIT_RESPONSE"

echo -e "\n${BLUE}4. Making a withdrawal transaction...${NC}"
WITHDRAWAL_RESPONSE=$(curl -s -X POST "$API_GATEWAY/api/transactions/withdraw" \
  -H "Content-Type: application/json" \
  -d "{
    \"accountId\": $ACCOUNT_ID,
    \"amount\": 200.00,
    \"description\": \"Test withdrawal transaction\"
  }")

echo "Withdrawal transaction: $WITHDRAWAL_RESPONSE"

echo -e "\n${BLUE}5. Checking account balance...${NC}"
BALANCE_RESPONSE=$(curl -s -X GET "$API_GATEWAY/api/accounts/$ACCOUNT_ID/balance")
echo -e "${GREEN}Current balance: $BALANCE_RESPONSE${NC}"

echo -e "\n${YELLOW}6. Checking logged events in the logging service...${NC}"
sleep 2  # Wait for async logs to be processed

echo -e "\n${BLUE}Fetching logs from account-service:${NC}"
ACCOUNT_LOGS=$(curl -s -X GET "$LOGGING_SERVICE/api/logs/service/account-service")
echo "$ACCOUNT_LOGS" | head -c 500

echo -e "\n\n${BLUE}Fetching logs from transaction-service:${NC}"
TRANSACTION_LOGS=$(curl -s -X GET "$LOGGING_SERVICE/api/logs/service/transaction-service")
echo "$TRANSACTION_LOGS" | head -c 500

echo -e "\n\n${BLUE}Fetching ERROR level logs:${NC}"
ERROR_LOGS=$(curl -s -X GET "$LOGGING_SERVICE/api/logs/level/ERROR")
echo "$ERROR_LOGS"

echo -e "\n\n${BLUE}Fetching logs statistics:${NC}"
STATS=$(curl -s -X GET "$LOGGING_SERVICE/api/logs/stats")
echo "$STATS"

echo -e "\n\n${GREEN}✅ Test completed! Check the logs above to see the integrated logging in action.${NC}"
echo -e "${YELLOW}💡 You can also view the logging service UI at: http://localhost:8084/swagger-ui.html${NC}"
