#!/bin/bash

# Banking Microservices Stop Script
# This script stops all running microservices

echo "🛑 Stopping Banking Microservices Application"
echo "============================================="

# Function to stop a service by PID
stop_service() {
    local pid_file=$1
    local service_name=$2
    
    if [ -f "$pid_file" ]; then
        local pid=$(cat "$pid_file")
        if kill -0 "$pid" 2>/dev/null; then
            echo "🛑 Stopping $service_name (PID: $pid)..."
            kill "$pid"
            sleep 2
            if kill -0 "$pid" 2>/dev/null; then
                echo "   Force killing $service_name..."
                kill -9 "$pid"
            fi
            echo "✅ $service_name stopped"
        else
            echo "⚠️  $service_name is not running"
        fi
        rm -f "$pid_file"
    else
        echo "⚠️  No PID file found for $service_name"
    fi
}

# Create logs directory if it doesn't exist
mkdir -p logs

# Stop services in reverse order
stop_service "logs/transaction.pid" "Transaction Service"
stop_service "logs/logging.pid" "Logging Service"
stop_service "logs/account.pid" "Account Service"
stop_service "logs/user.pid" "User Service"
stop_service "logs/gateway.pid" "API Gateway"
stop_service "logs/config.pid" "Config Server"
stop_service "logs/eureka.pid" "Eureka Server"

# Also try to kill any remaining Java processes with our service names
echo "🔍 Checking for any remaining processes..."
pkill -f "eureka-server"
pkill -f "config-server"
pkill -f "api-gateway"
pkill -f "user-service"
pkill -f "account-service"
pkill -f "logging-service"
pkill -f "transaction-service"

echo ""
echo "✅ All services have been stopped!"
echo "Log files are preserved in the logs/ directory"
