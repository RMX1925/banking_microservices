#!/bin/bash

# Role-Based Access Control (RBAC) Comprehensive Test
# This script thoroughly tests that CUSTOMER users cannot access ADMIN endpoints

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}🔐 Banking Microservices - Role-Based Access Control Test${NC}"
echo -e "${BLUE}=========================================================${NC}"
echo

# Check if user service is running
if ! curl -s http://localhost:8081/actuator/health > /dev/null; then
    echo -e "${RED}❌ User service is not running on port 8081${NC}"
    echo "Please start the user service first."
    exit 1
fi

echo -e "${GREEN}✅ User service is running${NC}"
echo

# Create test users
echo -e "${YELLOW}📝 Setting up test users...${NC}"

# Create a customer user
echo "Creating CUSTOMER user..."
CUSTOMER_RESPONSE=$(curl -s -X POST http://localhost:8081/api/users/register \
  -H 'Content-Type: application/json' \
  -d '{
    "username": "rbac_customer",
    "email": "rbac.customer@banking.com",
    "password": "customer123",
    "firstName": "RBAC",
    "lastName": "Customer",
    "phoneNumber": "7777777777",
    "role": "CUSTOMER"
  }')

if echo "$CUSTOMER_RESPONSE" | grep -q "USER_ALREADY_EXISTS"; then
    echo "Customer user already exists, getting token via login..."
    CUSTOMER_TOKEN=$(curl -s -X POST http://localhost:8081/api/users/login \
      -H 'Content-Type: application/json' \
      -d '{"username": "rbac_customer", "password": "customer123"}' | jq -r '.token')
else
    CUSTOMER_TOKEN=$(echo "$CUSTOMER_RESPONSE" | jq -r '.token')
    echo "✅ Customer user created successfully"
fi

# Get admin token
echo "Getting ADMIN user token..."
ADMIN_TOKEN=$(curl -s -X POST http://localhost:8081/api/users/login \
  -H 'Content-Type: application/json' \
  -d '{"username": "admin", "password": "Admin123!"}' | jq -r '.token')

if [ "$ADMIN_TOKEN" = "null" ]; then
    echo -e "${RED}❌ Failed to get admin token. Please ensure admin user exists.${NC}"
    exit 1
fi

echo "✅ Admin token obtained"
echo

# Test function
test_endpoint() {
    local endpoint="$1"
    local method="$2"
    local token="$3"
    local expected_status="$4"
    local description="$5"
    
    local actual_status=$(curl -s -w "%{http_code}" -o /dev/null -X "$method" "$endpoint" -H "Authorization: Bearer $token")
    
    if [ "$actual_status" = "$expected_status" ]; then
        echo -e "   ✅ ${description}: HTTP ${actual_status} (Expected ${expected_status})"
        return 0
    else
        echo -e "   ❌ ${description}: HTTP ${actual_status} (Expected ${expected_status})"
        return 1
    fi
}

# Start testing
TOTAL_TESTS=0
PASSED_TESTS=0

echo -e "${YELLOW}🧪 TESTING CUSTOMER ACCESS TO ADMIN ENDPOINTS (Should ALL return 403 Forbidden)${NC}"
echo "============================================================================="

# Test 1: Admin Dashboard
TOTAL_TESTS=$((TOTAL_TESTS + 1))
if test_endpoint "http://localhost:8081/api/users/admin/dashboard/stats" "GET" "$CUSTOMER_TOKEN" "403" "Customer accessing Admin Dashboard"; then
    PASSED_TESTS=$((PASSED_TESTS + 1))
fi

# Test 2: Get All Users
TOTAL_TESTS=$((TOTAL_TESTS + 1))
if test_endpoint "http://localhost:8081/api/users/admin/users" "GET" "$CUSTOMER_TOKEN" "403" "Customer accessing User List"; then
    PASSED_TESTS=$((PASSED_TESTS + 1))
fi

# Test 3: Get Users by Role
TOTAL_TESTS=$((TOTAL_TESTS + 1))
if test_endpoint "http://localhost:8081/api/users/admin/users/by-role/ADMIN" "GET" "$CUSTOMER_TOKEN" "403" "Customer accessing Users by Role"; then
    PASSED_TESTS=$((PASSED_TESTS + 1))
fi

# Test 4: Search Users
TOTAL_TESTS=$((TOTAL_TESTS + 1))
if test_endpoint "http://localhost:8081/api/users/admin/users/search?status=ACTIVE" "GET" "$CUSTOMER_TOKEN" "403" "Customer searching Users"; then
    PASSED_TESTS=$((PASSED_TESTS + 1))
fi

# Test 5: Update User Role
TOTAL_TESTS=$((TOTAL_TESTS + 1))
if test_endpoint "http://localhost:8081/api/users/admin/users/1/role?role=ADMIN" "PUT" "$CUSTOMER_TOKEN" "403" "Customer updating User Role"; then
    PASSED_TESTS=$((PASSED_TESTS + 1))
fi

# Test 6: Update User Status
TOTAL_TESTS=$((TOTAL_TESTS + 1))
if test_endpoint "http://localhost:8081/api/users/admin/users/1/status?status=SUSPENDED" "PUT" "$CUSTOMER_TOKEN" "403" "Customer updating User Status"; then
    PASSED_TESTS=$((PASSED_TESTS + 1))
fi

# Test 7: Reset Password
TOTAL_TESTS=$((TOTAL_TESTS + 1))
if test_endpoint "http://localhost:8081/api/users/admin/users/1/reset-password" "POST" "$CUSTOMER_TOKEN" "403" "Customer resetting Password"; then
    PASSED_TESTS=$((PASSED_TESTS + 1))
fi

# Test 8: Unlock Account
TOTAL_TESTS=$((TOTAL_TESTS + 1))
if test_endpoint "http://localhost:8081/api/users/admin/users/1/unlock" "POST" "$CUSTOMER_TOKEN" "403" "Customer unlocking Account"; then
    PASSED_TESTS=$((PASSED_TESTS + 1))
fi

# Test 9: Get Recent Users
TOTAL_TESTS=$((TOTAL_TESTS + 1))
if test_endpoint "http://localhost:8081/api/users/admin/users/recent" "GET" "$CUSTOMER_TOKEN" "403" "Customer accessing Recent Users"; then
    PASSED_TESTS=$((PASSED_TESTS + 1))
fi

# Test 10: Delete User
TOTAL_TESTS=$((TOTAL_TESTS + 1))
if test_endpoint "http://localhost:8081/api/users/admin/users/1" "DELETE" "$CUSTOMER_TOKEN" "403" "Customer deleting User"; then
    PASSED_TESTS=$((PASSED_TESTS + 1))
fi

echo
echo -e "${YELLOW}🧪 TESTING ADMIN ACCESS TO ADMIN ENDPOINTS (Should ALL return 200 or appropriate success codes)${NC}"
echo "======================================================================================"

# Test 11: Admin Dashboard
TOTAL_TESTS=$((TOTAL_TESTS + 1))
if test_endpoint "http://localhost:8081/api/users/admin/dashboard/stats" "GET" "$ADMIN_TOKEN" "200" "Admin accessing Admin Dashboard"; then
    PASSED_TESTS=$((PASSED_TESTS + 1))
fi

# Test 12: Get All Users
TOTAL_TESTS=$((TOTAL_TESTS + 1))
if test_endpoint "http://localhost:8081/api/users/admin/users" "GET" "$ADMIN_TOKEN" "200" "Admin accessing User List"; then
    PASSED_TESTS=$((PASSED_TESTS + 1))
fi

# Test 13: Get Users by Role
TOTAL_TESTS=$((TOTAL_TESTS + 1))
if test_endpoint "http://localhost:8081/api/users/admin/users/by-role/ADMIN" "GET" "$ADMIN_TOKEN" "200" "Admin accessing Users by Role"; then
    PASSED_TESTS=$((PASSED_TESTS + 1))
fi

# Test 14: Search Users
TOTAL_TESTS=$((TOTAL_TESTS + 1))
if test_endpoint "http://localhost:8081/api/users/admin/users/search?status=ACTIVE" "GET" "$ADMIN_TOKEN" "200" "Admin searching Users"; then
    PASSED_TESTS=$((PASSED_TESTS + 1))
fi

# Test 15: Get Recent Users
TOTAL_TESTS=$((TOTAL_TESTS + 1))
if test_endpoint "http://localhost:8081/api/users/admin/users/recent" "GET" "$ADMIN_TOKEN" "200" "Admin accessing Recent Users"; then
    PASSED_TESTS=$((PASSED_TESTS + 1))
fi

echo
echo -e "${YELLOW}🧪 TESTING NO TOKEN ACCESS (Should return 401 Unauthorized)${NC}"
echo "============================================================"

# Test 16: No Token Dashboard Access
TOTAL_TESTS=$((TOTAL_TESTS + 1))
NO_TOKEN_STATUS=$(curl -s -w "%{http_code}" -o /dev/null -X GET "http://localhost:8081/api/users/admin/dashboard/stats")
if [ "$NO_TOKEN_STATUS" = "401" ]; then
    echo -e "   ✅ No token access blocked: HTTP ${NO_TOKEN_STATUS} (Expected 401)"
    PASSED_TESTS=$((PASSED_TESTS + 1))
else
    echo -e "   ❌ No token access not properly blocked: HTTP ${NO_TOKEN_STATUS} (Expected 401)"
fi

# Test 17: Invalid Token Access
TOTAL_TESTS=$((TOTAL_TESTS + 1))
INVALID_TOKEN_STATUS=$(curl -s -w "%{http_code}" -o /dev/null -X GET "http://localhost:8081/api/users/admin/dashboard/stats" -H "Authorization: Bearer invalid_token")
if [ "$INVALID_TOKEN_STATUS" = "401" ]; then
    echo -e "   ✅ Invalid token access blocked: HTTP ${INVALID_TOKEN_STATUS} (Expected 401)"
    PASSED_TESTS=$((PASSED_TESTS + 1))
else
    echo -e "   ❌ Invalid token access not properly blocked: HTTP ${INVALID_TOKEN_STATUS} (Expected 401)"
fi

echo
echo -e "${YELLOW}🧪 TESTING PUBLIC ENDPOINTS (Should be accessible by all)${NC}"
echo "========================================================="

# Test 18: Health Check
TOTAL_TESTS=$((TOTAL_TESTS + 1))
if test_endpoint "http://localhost:8081/actuator/health" "GET" "$CUSTOMER_TOKEN" "200" "Public Health Check"; then
    PASSED_TESTS=$((PASSED_TESTS + 1))
fi

# Test 19: Swagger UI
TOTAL_TESTS=$((TOTAL_TESTS + 1))
SWAGGER_STATUS=$(curl -s -w "%{http_code}" -o /dev/null "http://localhost:8081/swagger-ui.html")
if [ "$SWAGGER_STATUS" = "200" ] || [ "$SWAGGER_STATUS" = "302" ]; then
    echo -e "   ✅ Swagger UI accessible: HTTP ${SWAGGER_STATUS}"
    PASSED_TESTS=$((PASSED_TESTS + 1))
else
    echo -e "   ❌ Swagger UI not accessible: HTTP ${SWAGGER_STATUS}"
fi

echo
echo -e "${BLUE}📊 ROLE-BASED ACCESS CONTROL TEST RESULTS${NC}"
echo -e "${BLUE}===========================================${NC}"
echo
echo "Total Tests: $TOTAL_TESTS"
echo "Passed: $PASSED_TESTS"
echo "Failed: $((TOTAL_TESTS - PASSED_TESTS))"
echo "Pass Rate: $(( (PASSED_TESTS * 100) / TOTAL_TESTS ))%"

echo
if [ $PASSED_TESTS -eq $TOTAL_TESTS ]; then
    echo -e "${GREEN}🎉 ALL RBAC TESTS PASSED! 🎉${NC}"
    echo -e "${GREEN}✅ Role-based access control is working correctly${NC}"
    echo -e "${GREEN}✅ CUSTOMER users cannot access ADMIN endpoints${NC}"
    echo -e "${GREEN}✅ ADMIN users can access all authorized endpoints${NC}"
    echo -e "${GREEN}✅ Unauthorized access is properly blocked${NC}"
    echo -e "${GREEN}✅ Authentication and authorization systems are secure${NC}"
    echo
    echo -e "${GREEN}🛡️ SECURITY STATUS: FULLY OPERATIONAL AND SECURE! ✅${NC}"
else
    echo -e "${RED}❌ Some RBAC tests failed. Please review the security configuration.${NC}"
    exit 1
fi

echo
echo -e "${BLUE}🔐 Role-Based Access Control testing complete!${NC}"
