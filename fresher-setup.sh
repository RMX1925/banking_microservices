#!/bin/bash

# 🎓 Fresher-Friendly Setup Script for Banking Microservices
# This script helps new developers get started quickly and safely

echo "🎓 Welcome to Banking Microservices - Fresher Edition!"
echo "====================================================="

# Colors for pretty output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Helper functions
print_header() {
    echo -e "${BLUE}📚 $1${NC}"
    echo "----------------------------------------"
}

print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠️  $1${NC}"
}

print_info() {
    echo -e "${YELLOW}ℹ️  $1${NC}"
}

print_error() {
    echo -e "${RED}❌ $1${NC}"
}

# Welcome message
cat << 'EOF'
🏦 This is a REAL banking application built with:
   • Spring Boot (Web framework)
   • Microservices (Multiple small applications)
   • JWT Security (Token-based authentication)
   • H2 Database (In-memory database)
   • REST APIs (Web services)

🎯 Perfect for learning enterprise development!
EOF

echo ""

# Step 1: Check prerequisites
print_header "Step 1: Checking Your Environment"

# Check Java
if command -v java &> /dev/null; then
    java_version=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2)
    if [[ "$java_version" > "17" ]] || [[ "$java_version" == "17"* ]]; then
        print_success "Java $java_version found (✓ Java 17+ required)"
    else
        print_error "Java version is $java_version, but Java 17+ is required"
        exit 1
    fi
else
    print_error "Java not found. Please install Java 17+"
    exit 1
fi

# Check Maven
if command -v mvn &> /dev/null; then
    mvn_version=$(mvn -version 2>&1 | head -n 1 | grep -o '[0-9]\+\.[0-9]\+\.[0-9]\+')
    print_success "Maven $mvn_version found"
else
    print_error "Maven not found. Please install Maven 3.6+"
    exit 1
fi

echo ""

# Step 2: Project overview
print_header "Step 2: Understanding the Project Structure"

echo "📁 Your project contains these microservices:"
echo ""
echo "🔍 eureka-server/     → Service Discovery (helps services find each other)"
echo "🚪 api-gateway/       → Entry point for all requests"
echo "👤 user-service/      → Manages users (register, login)"
echo "💰 account-service/   → Manages bank accounts"
echo "💳 transaction-service/ → Handles money transfers"
echo "📝 logging-service/   → Tracks all activities"

services=("eureka-server" "api-gateway" "user-service" "account-service" "transaction-service" "logging-service")

echo ""
echo "🔍 Checking which services are available:"
for service in "${services[@]}"; do
    if [ -d "$service" ]; then
        print_success "$service found"
    else
        print_warning "$service directory not found"
    fi
done

echo ""

# Step 3: Choose learning path
print_header "Step 3: Choose Your Learning Path"

echo "Which path would you like to take?"
echo ""
echo "1) 🎯 Quick Start (just run everything and explore)"
echo "2) 🎓 Learning Mode (step-by-step with explanations)"
echo "3) 🧪 Workshop Mode (hands-on exercises)"
echo "4) 📚 Documentation Only (just show me the guides)"
echo ""

read -p "Enter your choice (1-4): " choice

case $choice in
    1)
        print_info "Starting Quick Start mode..."
        learning_mode="quick"
        ;;
    2)
        print_info "Starting Learning Mode..."
        learning_mode="learning"
        ;;
    3)
        print_info "Starting Workshop Mode..."
        learning_mode="workshop"
        ;;
    4)
        print_info "Documentation mode selected..."
        learning_mode="docs"
        ;;
    *)
        print_warning "Invalid choice, defaulting to Learning Mode"
        learning_mode="learning"
        ;;
esac

echo ""

# Documentation Mode
if [ "$learning_mode" = "docs" ]; then
    print_header "📚 Available Learning Resources"
    
    echo "Here are all the guides available for you:"
    echo ""
    echo "📖 FRESHER-LEARNING-PLATFORM.md    → Complete learning guide"
    echo "🛠️  HANDS-ON-WORKSHOP.md           → Practical workshop (2-3 hours)"
    echo "🎓 FRESHER_GUIDE.md                → Quick start guide"
    echo "📝 COMPLETE-LOGGING-TUTORIAL.md    → Logging tutorial"
    echo "🔧 ENHANCED-LOGGING-INTEGRATION-GUIDE.md → Advanced logging"
    echo "📊 README.md                       → Technical overview"
    
    echo ""
    echo "🚀 Recommended reading order for freshers:"
    echo "1. FRESHER-LEARNING-PLATFORM.md (start here!)"
    echo "2. HANDS-ON-WORKSHOP.md (practical exercises)"
    echo "3. COMPLETE-LOGGING-TUTORIAL.md (when ready for logging)"
    
    echo ""
    echo "💡 Pro tip: Start with the hands-on workshop - learning by doing is best!"
    
    exit 0
fi

# Step 4: Build the project
print_header "Step 4: Building the Project"

echo "🔨 Building all services (this may take 2-3 minutes on first run)..."
echo "💡 This downloads dependencies and compiles the code"

mvn clean install -DskipTests

if [ $? -eq 0 ]; then
    print_success "All services built successfully!"
else
    print_error "Build failed. Please check the error messages above."
    echo ""
    print_info "Common solutions:"
    echo "  • Make sure you have Java 17+"
    echo "  • Check your internet connection (Maven downloads dependencies)"
    echo "  • Try running 'mvn clean install' again"
    exit 1
fi

echo ""

# Step 5: Start services based on mode
if [ "$learning_mode" = "quick" ]; then
    print_header "Step 5: Quick Start - Running All Services"
    
    echo "🚀 Starting all services at once..."
    echo "📊 You can monitor them at http://localhost:8761 (Eureka Dashboard)"
    
    # Start all services in background
    ./start-services.sh
    
    echo ""
    print_success "All services are starting up!"
    echo ""
    echo "🌐 Important URLs:"
    echo "  • Service Dashboard: http://localhost:8761"
    echo "  • API Gateway: http://localhost:8080"
    echo "  • User Service: http://localhost:8081/swagger-ui.html"
    echo "  • Account Service: http://localhost:8082/swagger-ui.html"
    echo ""
    echo "⏳ Wait 30 seconds for all services to start, then open the URLs above"
    
elif [ "$learning_mode" = "learning" ]; then
    print_header "Step 5: Learning Mode - Understanding Each Service"
    
    echo "🎓 Let's start services one by one so you can understand them:"
    echo ""
    
    echo "First, let's start the Service Discovery (Eureka Server):"
    echo "💡 This helps services find each other"
    
    read -p "Press Enter to start Eureka Server..."
    
    echo "Starting Eureka Server..."
    cd eureka-server
    mvn spring-boot:run &
    eureka_pid=$!
    cd ..
    
    echo "✅ Eureka Server started (PID: $eureka_pid)"
    echo "🌐 Open http://localhost:8761 to see the service dashboard"
    echo ""
    
    echo "⏳ Waiting 15 seconds for Eureka to start up..."
    sleep 15
    
    echo "Next, let's start the API Gateway:"
    echo "💡 This is the front door - all requests go through here"
    
    read -p "Press Enter to start API Gateway..."
    
    echo "Starting API Gateway..."
    cd api-gateway
    mvn spring-boot:run &
    gateway_pid=$!
    cd ..
    
    echo "✅ API Gateway started (PID: $gateway_pid)"
    echo "🌐 Gateway is available at http://localhost:8080"
    echo ""
    
    echo "⏳ Waiting 15 seconds for Gateway to register with Eureka..."
    sleep 15
    
    echo "Now let's start the User Service:"
    echo "💡 This handles user registration and login"
    
    read -p "Press Enter to start User Service..."
    
    echo "Starting User Service..."
    cd user-service
    mvn spring-boot:run &
    user_pid=$!
    cd ..
    
    echo "✅ User Service started (PID: $user_pid)"
    echo "🌐 API docs: http://localhost:8081/swagger-ui.html"
    echo ""
    
    echo "⏳ Waiting for User Service to be ready..."
    sleep 20
    
    print_success "Basic services are now running!"
    echo ""
    echo "🎯 What to do next:"
    echo "  1. Visit http://localhost:8761 to see all running services"
    echo "  2. Visit http://localhost:8081/swagger-ui.html to see User Service APIs"
    echo "  3. Try creating a user account using the API"
    echo "  4. Read HANDS-ON-WORKSHOP.md for step-by-step exercises"
    
elif [ "$learning_mode" = "workshop" ]; then
    print_header "Step 5: Workshop Mode - Hands-On Learning"
    
    echo "🛠️  Starting workshop environment..."
    echo "📖 Opening the workshop guide: HANDS-ON-WORKSHOP.md"
    
    # Start all services for workshop
    ./start-services.sh
    
    echo ""
    print_success "Workshop environment ready!"
    echo ""
    echo "📚 Next steps:"
    echo "  1. Open HANDS-ON-WORKSHOP.md in your favorite editor"
    echo "  2. Import the Postman collection for API testing"
    echo "  3. Follow the workshop exercises step by step"
    echo ""
    echo "🌐 Important URLs for the workshop:"
    echo "  • Service Dashboard: http://localhost:8761"
    echo "  • API Gateway: http://localhost:8080"
    echo "  • User Service Docs: http://localhost:8081/swagger-ui.html"
    echo "  • Account Service Docs: http://localhost:8082/swagger-ui.html"
fi

echo ""

# Step 6: Next steps and resources
print_header "🎉 Congratulations! You're Ready to Learn!"

echo "📚 Available learning resources:"
echo ""
echo "📖 FRESHER-LEARNING-PLATFORM.md    → Complete step-by-step guide"
echo "🛠️  HANDS-ON-WORKSHOP.md           → 2-3 hour practical workshop"
echo "📝 COMPLETE-LOGGING-TUTORIAL.md    → Learn about logging"
echo "🎓 FRESHER_GUIDE.md                → Quick reference guide"

echo ""
echo "🚀 Recommended next steps:"
echo "1. Wait 30 seconds for all services to start up"
echo "2. Visit http://localhost:8761 to see the service dashboard"
echo "3. Try the User Service API at http://localhost:8081/swagger-ui.html"
echo "4. Follow the HANDS-ON-WORKSHOP.md for guided exercises"

echo ""
echo "🆘 Need help?"
echo "• Check the logs in the logs/ directory"
echo "• All services have detailed documentation"
echo "• Look for 🎓 comments in the code - they're for freshers!"

echo ""
echo "🛑 To stop all services later, run: ./stop-services.sh"

echo ""
print_success "Happy learning! Welcome to enterprise software development! 🎯"

# Cleanup function for learning mode
if [ "$learning_mode" = "learning" ]; then
    cleanup() {
        echo ""
        print_info "Cleaning up started services..."
        
        if [ ! -z "$user_pid" ]; then
            kill $user_pid 2>/dev/null
            print_success "User Service stopped"
        fi
        
        if [ ! -z "$gateway_pid" ]; then
            kill $gateway_pid 2>/dev/null
            print_success "API Gateway stopped"
        fi
        
        if [ ! -z "$eureka_pid" ]; then
            kill $eureka_pid 2>/dev/null
            print_success "Eureka Server stopped"
        fi
        
        echo ""
        echo "👋 Thanks for learning with us!"
    }
    
    trap cleanup EXIT
    
    echo "Press Ctrl+C when you're done exploring..."
    wait
fi
