#!/bin/bash

# 🎓 Central Logging Setup and Demo Script for Banking Microservices

echo "🏦 Banking Microservices - Central Logging Setup"
echo "================================================"

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_step() {
    echo -e "${BLUE}📋 Step $1: $2${NC}"
}

print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠️  $1${NC}"
}

print_error() {
    echo -e "${RED}❌ $1${NC}"
}

# Step 1: Create logs directory
print_step "1" "Creating logs directory structure"
mkdir -p logs
chmod 755 logs
print_success "Logs directory created"

# Step 2: Add JSON logging dependency to all services
print_step "2" "Checking JSON logging dependencies"

services=("user-service" "account-service" "transaction-service")

for service in "${services[@]}"; do
    pom_file="${service}/pom.xml"
    if [ -f "$pom_file" ]; then
        if grep -q "logstash-logback-encoder" "$pom_file"; then
            print_success "JSON logging dependency already exists in $service"
        else
            print_warning "JSON logging dependency missing in $service"
            echo "You need to add this dependency to $pom_file:"
            echo "<dependency>"
            echo "    <groupId>net.logstash.logback</groupId>"
            echo "    <artifactId>logstash-logback-encoder</artifactId>"
            echo "    <version>7.3</version>"
            echo "</dependency>"
            echo ""
        fi
    else
        print_error "POM file not found for $service"
    fi
done

# Step 3: Test simple logging first
print_step "3" "Testing simple logging"

echo "🔧 Building all services..."
mvn clean install -DskipTests

if [ $? -eq 0 ]; then
    print_success "All services built successfully"
else
    print_error "Build failed. Please fix compilation errors first."
    exit 1
fi

# Step 4: Start services and generate logs
print_step "4" "Starting services to generate sample logs"

echo "Starting User Service..."
cd user-service
mvn spring-boot:run &
USER_PID=$!
cd ..

echo "Waiting 10 seconds for User Service to start..."
sleep 10

echo "Starting Account Service..."
cd account-service  
mvn spring-boot:run &
ACCOUNT_PID=$!
cd ..

echo "Waiting 10 seconds for Account Service to start..."
sleep 10

echo "Starting Transaction Service..."
cd transaction-service
mvn spring-boot:run &
TRANSACTION_PID=$!
cd ..

print_success "All services started in background"

# Step 5: Generate test traffic to create logs
print_step "5" "Generating test traffic to create sample logs"

sleep 15  # Wait for all services to fully start

echo "Creating sample data..."

# Create a user
echo "Creating test user..."
curl -X POST http://localhost:8081/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "password": "SecurePass123",
    "phoneNumber": "1234567890"
  }' > /dev/null 2>&1

# Create an account
echo "Creating test account..."
curl -X POST http://localhost:8082/api/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "accountType": "SAVINGS",
    "initialDeposit": 1000.00
  }' > /dev/null 2>&1

# Make a transaction
echo "Creating test transaction..."
curl -X POST http://localhost:8083/api/transactions/deposit \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": 1,
    "amount": 500.00,
    "description": "Test deposit"
  }' > /dev/null 2>&1

print_success "Sample data created"

# Step 6: Show generated logs
print_step "6" "Showing generated log files"

echo "📁 Log files created:"
ls -la logs/

echo ""
echo "📊 Sample log entries:"
echo "====================="

if [ -f "logs/user-service.log" ]; then
    echo "🔹 User Service Logs (last 5 lines):"
    tail -5 logs/user-service.log
    echo ""
fi

if [ -f "logs/account-service.log" ]; then
    echo "🔹 Account Service Logs (last 5 lines):"
    tail -5 logs/account-service.log
    echo ""
fi

if [ -f "logs/transaction-service.log" ]; then
    echo "🔹 Transaction Service Logs (last 5 lines):"
    tail -5 logs/transaction-service.log
    echo ""
fi

# Step 7: Central logging setup options
print_step "7" "Central Logging Setup Options"

echo ""
echo "🌟 You now have local log files! Next steps for central logging:"
echo ""
echo "Option 1: File-based aggregation (Simple)"
echo "  - All logs are in ./logs/ directory"
echo "  - Use 'tail -f logs/*.log' to monitor all services"
echo "  - Use log analysis tools like grep, awk"
echo ""
echo "Option 2: ELK Stack (Advanced)"
echo "  - Run: docker-compose -f docker-compose-central-logging.yml up -d"
echo "  - Access Kibana at: http://localhost:5601"
echo "  - Search and visualize logs"
echo ""
echo "Option 3: Real-time monitoring"
echo "  - Use: ./monitor-logs.sh (we'll create this next)"
echo ""

# Step 8: Create monitoring script
print_step "8" "Creating real-time log monitoring script"

cat > monitor-logs.sh << 'EOF'
#!/bin/bash

# Real-time log monitoring for Banking Microservices

echo "🎯 Real-time Banking Microservices Log Monitor"
echo "=============================================="
echo "Press Ctrl+C to stop monitoring"
echo ""

# Function to colorize logs by service
colorize_logs() {
    while IFS= read -r line; do
        if [[ $line == *"user-service"* ]]; then
            echo -e "\033[0;34m[USER-SERVICE]\033[0m $line"
        elif [[ $line == *"account-service"* ]]; then
            echo -e "\033[0;32m[ACCOUNT-SERVICE]\033[0m $line"
        elif [[ $line == *"transaction-service"* ]]; then
            echo -e "\033[0;33m[TRANSACTION-SERVICE]\033[0m $line"
        elif [[ $line == *"BANKING_EVENT"* ]]; then
            echo -e "\033[1;35m[🏦 BANKING-EVENT]\033[0m $line"
        elif [[ $line == *"ERROR"* ]]; then
            echo -e "\033[0;31m[❌ ERROR]\033[0m $line"
        elif [[ $line == *"WARN"* ]]; then
            echo -e "\033[1;33m[⚠️  WARNING]\033[0m $line"
        else
            echo "$line"
        fi
    done
}

# Monitor all log files
tail -f logs/*.log 2>/dev/null | colorize_logs

EOF

chmod +x monitor-logs.sh
print_success "Real-time monitoring script created: ./monitor-logs.sh"

# Step 9: Start ELK stack option
print_step "9" "ELK Stack Setup (Optional)"

echo ""
echo "To start the ELK stack for advanced central logging:"
echo "1. Make sure Docker is running"
echo "2. Run: docker-compose -f docker-compose-central-logging.yml up -d"
echo "3. Wait 2-3 minutes for services to start"
echo "4. Access Kibana at: http://localhost:5601"
echo "5. Create index pattern: banking-logs-*"
echo ""

read -p "Do you want to start ELK stack now? (y/n): " start_elk

if [ "$start_elk" = "y" ] || [ "$start_elk" = "Y" ]; then
    echo "Starting ELK stack..."
    docker-compose -f docker-compose-central-logging.yml up -d
    
    if [ $? -eq 0 ]; then
        print_success "ELK stack started successfully!"
        echo "🌐 Kibana will be available at: http://localhost:5601"
        echo "📊 Elasticsearch at: http://localhost:9200"
        echo "⏳ Please wait 2-3 minutes for all services to be ready"
    else
        print_error "Failed to start ELK stack. Check Docker installation."
    fi
fi

# Cleanup function
cleanup() {
    echo ""
    print_step "CLEANUP" "Stopping services"
    
    if [ ! -z "$USER_PID" ]; then
        kill $USER_PID 2>/dev/null
        print_success "User Service stopped"
    fi
    
    if [ ! -z "$ACCOUNT_PID" ]; then
        kill $ACCOUNT_PID 2>/dev/null
        print_success "Account Service stopped"
    fi
    
    if [ ! -z "$TRANSACTION_PID" ]; then
        kill $TRANSACTION_PID 2>/dev/null
        print_success "Transaction Service stopped"
    fi
    
    echo ""
    echo "🎓 Central Logging Demo Completed!"
    echo "📁 Check the logs/ directory for all generated log files"
    echo "🔧 Use ./monitor-logs.sh for real-time monitoring"
    echo "🌐 Use ELK stack for advanced visualization"
}

# Set up cleanup on script exit
trap cleanup EXIT

echo ""
echo "✨ Central logging setup completed!"
echo ""
echo "📋 What you can do now:"
echo "  1. Check logs: ls -la logs/"
echo "  2. View real-time logs: ./monitor-logs.sh"
echo "  3. Analyze logs: grep 'BANKING_EVENT' logs/*.log"
echo "  4. Search errors: grep 'ERROR' logs/*.log"
echo "  5. Monitor performance: grep 'SLOW' logs/*.log"
echo ""
echo "Press Enter to continue (services will keep running)..."
read

print_success "Services are running in background. Check logs/ directory for output."
echo "Use 'ps aux | grep spring-boot' to see running services"
echo "Use 'kill PID' to stop individual services"
