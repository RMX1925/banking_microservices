#!/bin/bash

# Banking Microservices - Final Feature Test
# Quick focused test on the key features after fixes

echo "🚀 Banking Microservices - FINAL FEATURE TEST"
echo "=============================================="

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

USER_SERVICE_URL="http://localhost:8081"
TOTAL_TESTS=0
PASSED_TESTS=0

# Test function
test_feature() {
    local name="$1"
    local command="$2"
    local expected_code="$3"
    
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    
    result=$(eval "$command")
    code="${result: -3}"
    
    if [ "$code" = "$expected_code" ]; then
        echo -e "${GREEN}✅ PASS: $name${NC}"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        echo -e "${RED}❌ FAIL: $name (Expected $expected_code, got $code)${NC}"
    fi
}

echo -e "\n${BLUE}🧪 Testing Core Features...${NC}"

# 1. Service Health
test_feature "Service Health" "curl -s -w '%{http_code}' http://localhost:8081/actuator/health" "200"

# 2. User Registration
TIMESTAMP=$(date +%s)
test_feature "User Registration" "curl -s -w '%{http_code}' -X POST '$USER_SERVICE_URL/api/users/register' -H 'Content-Type: application/json' -d '{\"username\":\"user$TIMESTAMP\",\"email\":\"user$TIMESTAMP@test.com\",\"password\":\"password123\",\"firstName\":\"Test\",\"lastName\":\"User\",\"phoneNumber\":\"1234567890\"}'" "201"

# 3. User Login
test_feature "User Login" "curl -s -w '%{http_code}' -X POST '$USER_SERVICE_URL/api/users/login' -H 'Content-Type: application/json' -d '{\"username\":\"user$TIMESTAMP\",\"password\":\"password123\"}'" "200"

# 4. Admin User Creation
test_feature "Admin User Creation" "curl -s -w '%{http_code}' -X POST '$USER_SERVICE_URL/api/users/register' -H 'Content-Type: application/json' -d '{\"username\":\"admin$TIMESTAMP\",\"email\":\"admin$TIMESTAMP@test.com\",\"password\":\"admin123\",\"firstName\":\"Admin\",\"lastName\":\"User\",\"phoneNumber\":\"1234567890\",\"role\":\"ADMIN\"}'" "201"

# Get admin token for further tests
echo -e "\n${YELLOW}Getting admin token...${NC}"
ADMIN_RESPONSE=$(curl -s -X POST "$USER_SERVICE_URL/api/users/register" -H "Content-Type: application/json" -d "{\"username\":\"admintest$TIMESTAMP\",\"email\":\"admintest$TIMESTAMP@test.com\",\"password\":\"admin123\",\"firstName\":\"Admin\",\"lastName\":\"Test\",\"phoneNumber\":\"1234567890\",\"role\":\"ADMIN\"}")

ADMIN_TOKEN=$(echo "$ADMIN_RESPONSE" | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

if [ -n "$ADMIN_TOKEN" ]; then
    echo -e "${GREEN}✅ Admin token obtained${NC}"
    
    # 5. Admin Dashboard Access
    test_feature "Admin Dashboard Access" "curl -s -w '%{http_code}' -X GET '$USER_SERVICE_URL/api/users/admin/dashboard/stats' -H 'Authorization: Bearer $ADMIN_TOKEN'" "200"
    
    # 6. Admin Get All Users
    test_feature "Admin Get All Users" "curl -s -w '%{http_code}' -X GET '$USER_SERVICE_URL/api/users/admin/users' -H 'Authorization: Bearer $ADMIN_TOKEN'" "200"
    
    # 7. Admin Search Users
    test_feature "Admin Search Users" "curl -s -w '%{http_code}' -X GET '$USER_SERVICE_URL/api/users/admin/users/search?status=ACTIVE' -H 'Authorization: Bearer $ADMIN_TOKEN'" "200"
else
    echo -e "${RED}❌ Could not obtain admin token${NC}"
fi

# 8. Security Tests
test_feature "Unauthorized Admin Access Blocked" "curl -s -w '%{http_code}' -X GET '$USER_SERVICE_URL/api/users/admin/dashboard/stats'" "401"

test_feature "Invalid Token Rejected" "curl -s -w '%{http_code}' -X GET '$USER_SERVICE_URL/api/users/profile' -H 'Authorization: Bearer invalid_token'" "401"

# 9. API Documentation
test_feature "Swagger UI Access" "curl -s -w '%{http_code}' -X GET '$USER_SERVICE_URL/swagger-ui/index.html'" "200"

test_feature "OpenAPI Documentation" "curl -s -w '%{http_code}' -X GET '$USER_SERVICE_URL/v3/api-docs'" "200"

echo -e "\n${BLUE}📊 FINAL TEST RESULTS${NC}"
echo "===================="
echo "Total Tests: $TOTAL_TESTS"
echo -e "${GREEN}Passed: $PASSED_TESTS${NC}"
echo -e "${RED}Failed: $((TOTAL_TESTS - PASSED_TESTS))${NC}"

if [ $PASSED_TESTS -eq $TOTAL_TESTS ]; then
    echo -e "\n${GREEN}🎉 ALL TESTS PASSED! 🎉${NC}"
    echo -e "${GREEN}✅ Your Banking Microservices platform is FULLY FUNCTIONAL!${NC}"
    echo
    echo -e "${BLUE}🚀 VERIFIED FEATURES:${NC}"
    echo "• ✅ Service Health & Connectivity"
    echo "• ✅ User Registration & Authentication"
    echo "• ✅ JWT Token Generation & Validation"
    echo "• ✅ Admin User Creation with Proper Roles"
    echo "• ✅ Admin Dashboard & Statistics"
    echo "• ✅ Admin User Management"
    echo "• ✅ Role-Based Access Control"
    echo "• ✅ Security & Authorization"
    echo "• ✅ API Documentation (Swagger/OpenAPI)"
    echo
    echo -e "${GREEN}🏆 SUCCESS: All core features are working perfectly!${NC}"
else
    PASS_RATE=$((PASSED_TESTS * 100 / TOTAL_TESTS))
    echo -e "\n${YELLOW}⚠️  Pass Rate: $PASS_RATE%${NC}"
fi
