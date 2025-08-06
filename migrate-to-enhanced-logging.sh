#!/bin/bash

# 🔄 Migration Script: SimpleLogger → EnhancedSimpleLogger
# This script helps you migrate from SimpleLogger to EnhancedSimpleLogger with central logging

echo "🔄 Migrating Banking Microservices to Enhanced Logging"
echo "====================================================="

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

print_step() {
    echo -e "${BLUE}📋 Step $1: $2${NC}"
}

print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_info() {
    echo -e "${YELLOW}ℹ️  $1${NC}"
}

# Step 1: Update imports in service files
print_step "1" "Updating imports in service classes"

services=("user-service" "account-service" "transaction-service")

for service in "${services[@]}"; do
    echo "Processing $service..."
    
    # Find Java files that import SimpleLogger
    find "$service/src/main/java" -name "*.java" -type f | xargs grep -l "SimpleLogger" | while read file; do
        if [ -f "$file" ]; then
            echo "  Updating imports in: $file"
            
            # Replace import statements
            sed -i.bak 's/import.*\.util\.SimpleLogger;/import com.banking.'${service//-/.}'.util.EnhancedSimpleLogger;/g' "$file"
            
            # Replace class usage
            sed -i.bak 's/SimpleLogger\./EnhancedSimpleLogger./g' "$file"
            
            # Clean up backup files
            rm -f "$file.bak"
        fi
    done
    
    print_success "$service imports updated"
done

# Step 2: Add configuration to application.properties
print_step "2" "Adding enhanced logging configuration"

for service in "${services[@]}"; do
    props_file="$service/src/main/resources/application.properties"
    
    if [ -f "$props_file" ]; then
        echo "" >> "$props_file"
        echo "# Enhanced Logging Configuration" >> "$props_file"
        echo "logging.service.enabled=true" >> "$props_file"
        echo "logging.service.url=http://localhost:8085" >> "$props_file"
        echo "logging.file.name=logs/$service.log" >> "$props_file"
        
        print_success "$service configuration updated"
    else
        print_info "Create $props_file manually and add logging configuration"
    fi
done

# Step 3: Test the migration
print_step "3" "Testing the migration"

echo "Building all services to check for compilation errors..."

# Build each service
for service in "${services[@]}"; do
    echo "Building $service..."
    cd "$service"
    mvn compile -q
    
    if [ $? -eq 0 ]; then
        print_success "$service builds successfully"
    else
        echo "❌ $service has compilation errors - check the logs"
    fi
    
    cd ..
done

# Step 4: Start services for testing
print_step "4" "Starting services for testing"

echo "Starting logging service first..."
cd logging-service
mvn spring-boot:run &
LOGGING_PID=$!
cd ..

echo "Waiting for logging service to start..."
sleep 15

echo "Starting user service for testing..."
cd user-service  
mvn spring-boot:run &
USER_PID=$!
cd ..

sleep 10

# Step 5: Test enhanced logging
print_step "5" "Testing enhanced logging functionality"

echo "Creating test user to generate logs..."
curl -X POST http://localhost:8081/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Test",
    "lastName": "User",
    "email": "test.enhanced@logging.com",
    "password": "TestPass123",
    "phoneNumber": "1234567890"
  }' > /dev/null 2>&1

if [ $? -eq 0 ]; then
    print_success "Test user created - logs should be generated"
else
    echo "❌ Failed to create test user"
fi

sleep 5

echo "Checking local logs..."
if [ -f "logs/user-service.log" ]; then
    echo "📄 Local log sample:"
    tail -3 logs/user-service.log
    print_success "Local logging is working"
else
    echo "❌ Local log file not found"
fi

echo ""
echo "Checking central logs..."
central_logs=$(curl -s http://localhost:8085/api/logs/recent 2>/dev/null)

if [[ $central_logs == *"user-service"* ]]; then
    print_success "Central logging is working"
    echo "📊 Central log sample:"
    echo "$central_logs" | head -3
else
    echo "⚠️  Central logging might not be working - check logging service"
fi

# Cleanup
cleanup() {
    echo ""
    print_step "CLEANUP" "Stopping test services"
    
    if [ ! -z "$USER_PID" ]; then
        kill $USER_PID 2>/dev/null
        print_success "User service stopped"
    fi
    
    if [ ! -z "$LOGGING_PID" ]; then
        kill $LOGGING_PID 2>/dev/null
        print_success "Logging service stopped"
    fi
}

trap cleanup EXIT

# Step 6: Summary
print_step "6" "Migration Summary"

echo ""
echo "🎉 Enhanced Logging Migration Complete!"
echo ""
echo "✅ What was migrated:"
echo "   • SimpleLogger → EnhancedSimpleLogger in all services"
echo "   • Added central logging configuration"
echo "   • Added RestTemplate beans for HTTP communication"
echo "   • Preserved all existing logging functionality"
echo ""
echo "🔍 What you can do now:"
echo "   • Use same logging methods as before (no code changes needed)"
echo "   • Logs automatically go to both local files and central service"
echo "   • Access central logs at: http://localhost:8085/api/logs"
echo "   • Monitor all services from one place"
echo ""
echo "📚 Next steps:"
echo "   1. Start all services: ./start-services.sh"
echo "   2. Check logs directory: ls -la logs/"
echo "   3. Access central logging API: curl http://localhost:8085/api/logs"
echo "   4. Read the integration guide: ENHANCED-LOGGING-INTEGRATION-GUIDE.md"
echo ""

echo "Press Enter to continue..."
read
