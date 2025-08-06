#!/bin/bash

# Banking Microservices API Test Runner
# This script runs the complete API test suite using Newman (Postman CLI)

echo "🏦 Banking Microservices API Test Runner"
echo "========================================"

# Check if Newman is installed
if ! command -v newman &> /dev/null; then
    echo "❌ Newman (Postman CLI) is not installed."
    echo "   Install it with: npm install -g newman"
    echo "   Or use the Postman GUI to import the collection files."
    exit 1
fi

# Check if services are running
echo "🔍 Checking if services are running..."

if ! curl -s http://localhost:8080/actuator/health > /dev/null; then
    echo "❌ API Gateway is not running. Please start the services first."
    echo "   Run: ./start-services.sh"
    exit 1
fi

echo "✅ API Gateway is running"

# Run the complete test suite
echo ""
echo "🧪 Running Banking Microservices API Tests..."
echo "============================================="

newman run Banking-Microservices-API.postman_collection.json \
    -e Banking-Microservices-Local.postman_environment.json \
    --reporters cli,html \
    --reporter-html-export test-results.html \
    --verbose

echo ""
echo "📊 Test Results:"
echo "   HTML Report: test-results.html"
echo "   Collection: Banking-Microservices-API.postman_collection.json"
echo "   Environment: Banking-Microservices-Local.postman_environment.json"
