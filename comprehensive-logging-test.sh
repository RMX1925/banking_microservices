#!/bin/bash

echo "🧪 Testing Integrated Logging System"
echo "===================================="

# Test logging service directly first
echo "1. Testing logging service directly..."
DIRECT_RESPONSE=$(curl -s -X POST "http://localhost:8084/api/logs" \
  -H "Content-Type: application/json" \
  -d '{
    "serviceName": "direct-test",
    "logLevel": "INFO",
    "message": "Direct test message",
    "userId": null,
    "correlationId": "direct-test-123",
    "timestamp": "2025-06-15T10:00:00"
  }')

echo "Direct logging response: $DIRECT_RESPONSE"

# Test account service logging
echo -e "\n2. Testing account service logging..."
ACCOUNT_RESPONSE=$(curl -s -X POST "http://localhost:8082/api/test/log?message=Account%20service%20test")
echo "Account service response: $ACCOUNT_RESPONSE"

# Check logs
echo -e "\n3. Checking logs in logging service..."
sleep 3
LOGS_RESPONSE=$(curl -s "http://localhost:8084/api/logs")
echo "Current logs: $LOGS_RESPONSE"

# Test with actual account operation
echo -e "\n4. Testing with actual account operation..."
ACCOUNT_CREATE_RESPONSE=$(curl -s -X POST "http://localhost:8082/api/accounts" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 100,
    "accountType": "CHECKING",
    "initialDeposit": 1000.00
  }')

echo "Account creation response: $ACCOUNT_CREATE_RESPONSE"

# Check logs again
echo -e "\n5. Checking logs after account creation..."
sleep 3
FINAL_LOGS=$(curl -s "http://localhost:8084/api/logs")
echo "Final logs: $FINAL_LOGS"
