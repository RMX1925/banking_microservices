#!/bin/bash

# Banking Microservices Startup Script
# This script starts all the microservices in the correct order

echo "🏦 Starting Banking Microservices Application"
echo "============================================="

# Function to check if a service is ready
check_service() {
    local url=$1
    local service_name=$2
    local max_attempts=30
    local attempt=1
    
    echo "⏳ Waiting for $service_name to be ready..."
    
    while [ $attempt -le $max_attempts ]; do
        if curl -s "$url" > /dev/null 2>&1; then
            echo "✅ $service_name is ready!"
            return 0
        fi
        echo "   Attempt $attempt/$max_attempts - $service_name not ready yet..."
        sleep 10
        ((attempt++))
    done
    
    echo "❌ $service_name failed to start within the expected time"
    return 1
}

# Step 1: Start Eureka Server
echo "🔍 Starting Eureka Server (Service Discovery)..."
cd eureka-server
mvn spring-boot:run > ../logs/eureka.log 2>&1 &
EUREKA_PID=$!
cd ..

# Wait for Eureka to be ready
check_service "http://localhost:8761/actuator/health" "Eureka Server"
if [ $? -ne 0 ]; then
    echo "Failed to start Eureka Server. Exiting."
    exit 1
fi

# Step 2: Start API Gateway
echo "🚪 Starting API Gateway..."
cd api-gateway
mvn spring-boot:run > ../logs/gateway.log 2>&1 &
GATEWAY_PID=$!
cd ..

# Wait for API Gateway to be ready
check_service "http://localhost:8080/actuator/health" "API Gateway"
if [ $? -ne 0 ]; then
    echo "Failed to start API Gateway. Exiting."
    exit 1
fi

# Step 3: Start User Service
echo "👤 Starting User Service..."
cd user-service
mvn spring-boot:run > ../logs/user.log 2>&1 &
USER_PID=$!
cd ..

# Wait for User Service to be ready
check_service "http://localhost:8081/actuator/health" "User Service"
if [ $? -ne 0 ]; then
    echo "Failed to start User Service. Exiting."
    exit 1
fi

# Step 4: Start Account Service
echo "🏛️  Starting Account Service..."
cd account-service
mvn spring-boot:run > ../logs/account.log 2>&1 &
ACCOUNT_PID=$!
cd ..

# Wait for Account Service to be ready
check_service "http://localhost:8082/actuator/health" "Account Service"
if [ $? -ne 0 ]; then
    echo "Failed to start Account Service. Exiting."
    exit 1
fi

# Step 6: Start Logging Service
echo "📝 Starting Logging Service..."
cd logging-service
mvn spring-boot:run > ../logs/logging.log 2>&1 &
LOGGING_PID=$!
cd ..

# Wait for Logging Service to be ready
check_service "http://localhost:8084/actuator/health" "Logging Service"
if [ $? -ne 0 ]; then
    echo "Failed to start Logging Service. Exiting."
    exit 1
fi

# Step 5: Start Transaction Service
echo "💰 Starting Transaction Service..."
cd transaction-service
mvn spring-boot:run > ../logs/transaction.log 2>&1 &
TRANSACTION_PID=$!
cd ..

# Wait for Transaction Service to be ready
check_service "http://localhost:8083/actuator/health" "Transaction Service"
if [ $? -ne 0 ]; then
    echo "Failed to start Transaction Service. Exiting."
    exit 1
fi

echo ""
echo "🎉 All services are now running!"
echo "================================="
echo "📊 Eureka Dashboard:     http://localhost:8761"
echo "🚪 API Gateway:          http://localhost:8080"
echo "👤 User Service:         http://localhost:8081"
echo "🏛️  Account Service:      http://localhost:8082"
echo "💰 Transaction Service:  http://localhost:8083"
echo "📝 Logging Service:      http://localhost:8084"
echo ""
echo "📖 API Documentation:"
echo "   User Service:      http://localhost:8081/swagger-ui.html"
echo "   Account Service:   http://localhost:8082/swagger-ui.html"
echo "   Transaction Service: http://localhost:8083/swagger-ui.html"
echo "   Logging Service:   http://localhost:8084/swagger-ui.html"
echo ""
echo "📁 Log files are available in the logs/ directory"
echo ""
echo "To stop all services, run: ./stop-services.sh"
echo "Or press Ctrl+C to stop this script and manually kill the processes"

# Save PIDs for cleanup script
mkdir -p logs
echo $EUREKA_PID > logs/eureka.pid
echo $GATEWAY_PID > logs/gateway.pid
echo $USER_PID > logs/user.pid
echo $ACCOUNT_PID > logs/account.pid
echo $LOGGING_PID > logs/logging.pid
echo $TRANSACTION_PID > logs/transaction.pid

# Wait for user input to stop
echo "Press Ctrl+C to stop all services..."
trap 'echo "Stopping all services..."; kill $EUREKA_PID $GATEWAY_PID $USER_PID $ACCOUNT_PID $LOGGING_PID $TRANSACTION_PID; exit' INT
wait
