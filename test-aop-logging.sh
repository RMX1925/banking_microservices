#!/bin/bash

echo "🚀 Banking Microservices AOP Logging Test Script"
echo "================================================="

# Function to check if a service is running
check_service() {
    local port=$1
    local service_name=$2
    
    if curl -s -f "http://localhost:$port/actuator/health" > /dev/null 2>&1; then
        echo "✅ $service_name is running on port $port"
        return 0
    else
        echo "❌ $service_name is not running on port $port"
        return 1
    fi
}

# Function to test AOP logging endpoints
test_aop_logging() {
    local port=$1
    local service_name=$2
    
    echo ""
    echo "🧪 Testing AOP Logging for $service_name"
    echo "----------------------------------------"
    
    # Test execution logging
    echo "Testing execution logging..."
    curl -s "http://localhost:$port/api/test/aop/execution?input=test-$service_name" | jq '.' || echo "Response: $(curl -s "http://localhost:$port/api/test/aop/execution?input=test-$service_name")"
    
    # Test performance logging
    echo "Testing performance logging..."
    curl -s "http://localhost:$port/api/test/aop/performance" | jq '.' || echo "Response: $(curl -s "http://localhost:$port/api/test/aop/performance")"
    
    # Test security logging
    echo "Testing security logging..."
    curl -s "http://localhost:$port/api/test/aop/security?resource=test-resource" | jq '.' || echo "Response: $(curl -s "http://localhost:$port/api/test/aop/security?resource=test-resource")"
    
    # Test exception logging
    echo "Testing exception logging..."
    curl -s "http://localhost:$port/api/test/aop/exception" | jq '.' || echo "Response: $(curl -s "http://localhost:$port/api/test/aop/exception")"
    
    echo ""
}

# Function to test business logic with AOP
test_business_logic_aop() {
    echo ""
    echo "🏦 Testing Business Logic with AOP Annotations"
    echo "=============================================="
    
    # Test user registration (should trigger execution, performance, and security logging)
    echo "Testing user registration with AOP..."
    curl -s -X POST "http://localhost:8081/api/users/register" \
        -H "Content-Type: application/json" \
        -d '{
            "username": "testuser_aop",
            "email": "testuser.aop@example.com",
            "password": "TestPass123!",
            "firstName": "Test",
            "lastName": "User"
        }' | jq '.' || echo "Registration response received"
    
    # Test user login (should trigger execution, performance, and security logging)
    echo "Testing user login with AOP..."
    curl -s -X POST "http://localhost:8081/api/users/login" \
        -H "Content-Type: application/json" \
        -d '{
            "username": "testuser_aop",
            "password": "TestPass123!"
        }' | jq '.' || echo "Login response received"
    
    echo ""
}

# Function to compile and test a service
compile_and_test_service() {
    local service_dir=$1
    local service_name=$2
    local port=$3
    
    echo ""
    echo "🔨 Compiling $service_name"
    echo "=========================="
    
    cd "$service_dir" || exit 1
    
    # Clean and compile
    if mvn clean compile -q; then
        echo "✅ $service_name compiled successfully"
        
        # Start the service in background
        echo "🚀 Starting $service_name..."
        mvn spring-boot:run > /dev/null 2>&1 &
        SERVICE_PID=$!
        
        # Wait for service to start
        echo "⏳ Waiting for $service_name to start..."
        sleep 30
        
        # Check if service is running
        if check_service "$port" "$service_name"; then
            # Test AOP logging if endpoints exist
            test_aop_logging "$port" "$service_name"
        fi
        
        # Stop the service
        echo "🛑 Stopping $service_name..."
        kill $SERVICE_PID 2>/dev/null
        wait $SERVICE_PID 2>/dev/null
        
    else
        echo "❌ $service_name compilation failed"
    fi
    
    cd ..
}

# Main execution
echo "Starting AOP Implementation Testing..."
echo ""

# Test each service
compile_and_test_service "user-service" "User Service" "8081"
compile_and_test_service "account-service" "Account Service" "8082"
compile_and_test_service "transaction-service" "Transaction Service" "8083"

# Test business logic if user service is available
echo ""
echo "🧪 Testing Business Logic AOP Integration"
echo "========================================="

cd "user-service" || exit 1
mvn spring-boot:run > /dev/null 2>&1 &
USER_SERVICE_PID=$!

echo "⏳ Waiting for User Service to start for business logic testing..."
sleep 30

if check_service "8081" "User Service"; then
    test_business_logic_aop
fi

# Cleanup
echo "🧹 Cleaning up..."
kill $USER_SERVICE_PID 2>/dev/null
wait $USER_SERVICE_PID 2>/dev/null

echo ""
echo "🎉 AOP Logging Test Script Completed!"
echo "Check the console logs above for AOP logging output."
echo ""
echo "📝 Expected AOP Log Patterns:"
echo "  - [EXECUTION] Method entry/exit logs"
echo "  - [PERFORMANCE] Execution time measurements"
echo "  - [SECURITY] Security operation logs"
echo "  - [EXCEPTION] Exception handling logs"
