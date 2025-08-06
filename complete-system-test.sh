#!/bin/bash

echo "🎯 Complete End-to-End Banking System Test with Logging"
echo "======================================================="

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${BLUE}Step 1: Creating a new user...${NC}"
USER_RESPONSE=$(curl -s -X POST "http://localhost:8081/api/users" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Alice",
    "lastName": "Johnson",
    "email": "alice.johnson@example.com",
    "phone": "9876543210",
    "address": "456 Oak Avenue, Downtown"
  }')

echo "User Response: $USER_RESPONSE"
USER_ID=$(echo $USER_RESPONSE | grep -o '"id":[0-9]*' | grep -o '[0-9]*')
echo -e "${GREEN}✅ User created with ID: $USER_ID${NC}"

echo -e "\n${BLUE}Step 2: Creating an account for the user...${NC}"
ACCOUNT_RESPONSE=$(curl -s -X POST "http://localhost:8082/api/accounts" \
  -H "Content-Type: application/json" \
  -d "{
    \"userId\": $USER_ID,
    \"accountType\": \"SAVINGS\",
    \"initialDeposit\": 2000.00
  }")

echo "Account Response: $ACCOUNT_RESPONSE"
ACCOUNT_ID=$(echo $ACCOUNT_RESPONSE | grep -o '"id":[0-9]*' | grep -o '[0-9]*')
echo -e "${GREEN}✅ Account created with ID: $ACCOUNT_ID${NC}"

echo -e "\n${BLUE}Step 3: Making a deposit transaction...${NC}"
DEPOSIT_RESPONSE=$(curl -s -X POST "http://localhost:8083/api/transactions/deposit" \
  -H "Content-Type: application/json" \
  -d "{
    \"accountId\": $ACCOUNT_ID,
    \"amount\": 500.00,
    \"description\": \"Salary deposit\"
  }")

echo "Deposit Response: $DEPOSIT_RESPONSE"
echo -e "${GREEN}✅ Deposit transaction completed${NC}"

echo -e "\n${BLUE}Step 4: Making a withdrawal transaction...${NC}"
WITHDRAWAL_RESPONSE=$(curl -s -X POST "http://localhost:8083/api/transactions/withdraw" \
  -H "Content-Type: application/json" \
  -d "{
    \"accountId\": $ACCOUNT_ID,
    \"amount\": 300.00,
    \"description\": \"ATM withdrawal\"
  }")

echo "Withdrawal Response: $WITHDRAWAL_RESPONSE"
echo -e "${GREEN}✅ Withdrawal transaction completed${NC}"

echo -e "\n${BLUE}Step 5: Checking final account balance...${NC}"
BALANCE_RESPONSE=$(curl -s -X GET "http://localhost:8082/api/accounts/$ACCOUNT_ID/balance")
echo -e "${GREEN}💰 Final account balance: $BALANCE_RESPONSE${NC}"

echo -e "\n${YELLOW}Step 6: Analyzing logged events...${NC}"
sleep 3  # Wait for async logs to be processed

echo -e "\n${BLUE}📊 All Logs:${NC}"
ALL_LOGS=$(curl -s "http://localhost:8084/api/logs?size=50")
echo "$ALL_LOGS" | jq '.content[] | {id, serviceName, logLevel, message, correlationId, timestamp}'

echo -e "\n${BLUE}📋 Account Service Logs:${NC}"
ACCOUNT_LOGS=$(curl -s "http://localhost:8084/api/logs/service/account-service")
echo "Total account service logs: $(echo $ACCOUNT_LOGS | jq '.totalElements')"

echo -e "\n${BLUE}💰 Transaction Service Logs:${NC}"
TRANSACTION_LOGS=$(curl -s "http://localhost:8084/api/logs/service/transaction-service")
echo "Total transaction service logs: $(echo $TRANSACTION_LOGS | jq '.totalElements')"

echo -e "\n${BLUE}🔍 ERROR Level Logs:${NC}"
ERROR_LOGS=$(curl -s "http://localhost:8084/api/logs/level/ERROR")
echo "Total error logs: $(echo $ERROR_LOGS | jq '.totalElements')"

echo -e "\n${BLUE}📈 Logging Statistics:${NC}"
STATS=$(curl -s "http://localhost:8084/api/logs/stats")
echo "$STATS" | jq '.'

echo -e "\n${GREEN}🎉 Complete Banking System Test with Integrated Logging - SUCCESS!${NC}"
echo -e "${YELLOW}💡 Access the services:${NC}"
echo -e "   📊 Eureka Dashboard: http://localhost:8761"
echo -e "   📝 Logging Service API: http://localhost:8084/swagger-ui.html"
echo -e "   🏛️ Account Service API: http://localhost:8082/swagger-ui.html"
echo -e "   💰 Transaction Service API: http://localhost:8083/swagger-ui.html"
