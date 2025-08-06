#!/bin/bash

# Banking Microservices - Automated Postman Test Runner
# This script runs all Postman collections using Newman CLI

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configuration
COLLECTIONS_DIR="postman-collections"
ENVIRONMENT_FILE="Banking-Microservices-Local.postman_environment.json"
RESULTS_DIR="test-results"
TIMESTAMP=$(date +"%Y%m%d_%H%M%S")

# Check if Newman is installed
if ! command -v newman &> /dev/null; then
    echo -e "${RED}Error: Newman CLI is not installed.${NC}"
    echo "Install it with: npm install -g newman"
    exit 1
fi

# Create results directory
mkdir -p "$RESULTS_DIR"

echo -e "${BLUE}================================================${NC}"
echo -e "${BLUE}Banking Microservices - Postman Test Runner${NC}"
echo -e "${BLUE}================================================${NC}"
echo "Timestamp: $TIMESTAMP"
echo "Results directory: $RESULTS_DIR"
echo

# Function to run a collection
run_collection() {
    local collection_file="$1"
    local collection_name="$2"
    local output_file="$RESULTS_DIR/${collection_name}_${TIMESTAMP}.json"
    
    echo -e "${YELLOW}Running: $collection_name${NC}"
    echo "Collection: $collection_file"
    echo "Output: $output_file"
    echo
    
    if newman run "$COLLECTIONS_DIR/$collection_file" \
        -e "$ENVIRONMENT_FILE" \
        --reporters cli,json \
        --reporter-json-export "$output_file" \
        --color on \
        --disable-unicode; then
        echo -e "${GREEN}✓ $collection_name completed successfully${NC}"
        return 0
    else
        echo -e "${RED}✗ $collection_name failed${NC}"
        return 1
    fi
}

# Function to check service health before running tests
check_services() {
    echo -e "${YELLOW}Checking service health...${NC}"
    
    services=(
        "http://localhost:8761|Eureka Server"
        "http://localhost:8888/actuator/health|Config Server"
        "http://localhost:8080/actuator/health|API Gateway"
        "http://localhost:8081/actuator/health|User Service"
        "http://localhost:8082/actuator/health|Account Service"
        "http://localhost:8083/actuator/health|Transaction Service"
        "http://localhost:8084/actuator/health|Logging Service"
    )
    
    all_healthy=true
    
    for service in "${services[@]}"; do
        IFS='|' read -r url name <<< "$service"
        if curl -s -f "$url" > /dev/null 2>&1; then
            echo -e "${GREEN}✓ $name is healthy${NC}"
        else
            echo -e "${RED}✗ $name is not responding${NC}"
            all_healthy=false
        fi
    done
    
    if [ "$all_healthy" = false ]; then
        echo -e "${RED}Some services are not healthy. Please start all services first.${NC}"
        echo "Run: ./start-services.sh"
        exit 1
    fi
    
    echo -e "${GREEN}All services are healthy!${NC}"
    echo
}

# Parse command line arguments
SKIP_HEALTH_CHECK=false
RUN_SPECIFIC=""
COLLECTIONS_TO_RUN=""

while [[ $# -gt 0 ]]; do
    case $1 in
        --skip-health-check)
            SKIP_HEALTH_CHECK=true
            shift
            ;;
        --collection)
            RUN_SPECIFIC="$2"
            shift 2
            ;;
        --help)
            echo "Usage: $0 [OPTIONS]"
            echo
            echo "Options:"
            echo "  --skip-health-check    Skip service health checks"
            echo "  --collection NAME      Run only specific collection"
            echo "  --help                 Show this help message"
            echo
            echo "Available collections:"
            echo "  eureka                 Eureka Server tests"
            echo "  config                 Config Server tests"
            echo "  user                   User Service tests"
            echo "  account                Account Service tests"
            echo "  transaction            Transaction Service tests"
            echo "  logging                Logging Service tests"
            echo "  gateway                API Gateway tests"
            echo "  e2e                    End-to-End tests"
            echo "  all                    All collections (default)"
            exit 0
            ;;
        *)
            echo "Unknown option: $1"
            echo "Use --help for usage information"
            exit 1
            ;;
    esac
done

# Check service health unless skipped
if [ "$SKIP_HEALTH_CHECK" = false ]; then
    check_services
fi

# Determine which collections to run
if [ -n "$RUN_SPECIFIC" ]; then
    case "$RUN_SPECIFIC" in
        eureka)
            COLLECTIONS_TO_RUN="Eureka-Server-Tests.postman_collection.json|Eureka Server"
            ;;
        config)
            COLLECTIONS_TO_RUN="Config-Server-Tests.postman_collection.json|Config Server"
            ;;
        user)
            COLLECTIONS_TO_RUN="User-Service-Tests.postman_collection.json|User Service"
            ;;
        account)
            COLLECTIONS_TO_RUN="Account-Service-Tests.postman_collection.json|Account Service"
            ;;
        transaction)
            COLLECTIONS_TO_RUN="Transaction-Service-Tests.postman_collection.json|Transaction Service"
            ;;
        logging)
            COLLECTIONS_TO_RUN="Logging-Service-Tests.postman_collection.json|Logging Service"
            ;;
        gateway)
            COLLECTIONS_TO_RUN="API-Gateway-Tests.postman_collection.json|API Gateway"
            ;;
        e2e)
            COLLECTIONS_TO_RUN="End-to-End-Tests.postman_collection.json|End-to-End"
            ;;
        all)
            RUN_SPECIFIC=""
            ;;
        *)
            echo -e "${RED}Unknown collection: $RUN_SPECIFIC${NC}"
            echo "Use --help to see available collections"
            exit 1
            ;;
    esac
fi

# Define all collections in order
if [ -z "$RUN_SPECIFIC" ]; then
    COLLECTIONS=(
        "Eureka-Server-Tests.postman_collection.json|Eureka Server"
        "Config-Server-Tests.postman_collection.json|Config Server"
        "User-Service-Tests.postman_collection.json|User Service"
        "Account-Service-Tests.postman_collection.json|Account Service"
        "Transaction-Service-Tests.postman_collection.json|Transaction Service"
        "Logging-Service-Tests.postman_collection.json|Logging Service"
        "API-Gateway-Tests.postman_collection.json|API Gateway"
        "End-to-End-Tests.postman_collection.json|End-to-End"
    )
else
    IFS='|' read -r collection_file collection_name <<< "$COLLECTIONS_TO_RUN"
    COLLECTIONS=("$COLLECTIONS_TO_RUN")
fi

# Run collections
failed_collections=()
successful_collections=()

echo -e "${BLUE}Starting test execution...${NC}"
echo

for collection in "${COLLECTIONS[@]}"; do
    IFS='|' read -r collection_file collection_name <<< "$collection"
    
    echo -e "${BLUE}================================================${NC}"
    if run_collection "$collection_file" "$collection_name"; then
        successful_collections+=("$collection_name")
    else
        failed_collections+=("$collection_name")
    fi
    echo -e "${BLUE}================================================${NC}"
    echo
done

# Summary
echo -e "${BLUE}================================================${NC}"
echo -e "${BLUE}                   SUMMARY                      ${NC}"
echo -e "${BLUE}================================================${NC}"

echo "Total collections: ${#COLLECTIONS[@]}"
echo -e "Successful: ${GREEN}${#successful_collections[@]}${NC}"
echo -e "Failed: ${RED}${#failed_collections[@]}${NC}"
echo

if [ ${#successful_collections[@]} -gt 0 ]; then
    echo -e "${GREEN}Successful collections:${NC}"
    for collection in "${successful_collections[@]}"; do
        echo -e "${GREEN}  ✓ $collection${NC}"
    done
    echo
fi

if [ ${#failed_collections[@]} -gt 0 ]; then
    echo -e "${RED}Failed collections:${NC}"
    for collection in "${failed_collections[@]}"; do
        echo -e "${RED}  ✗ $collection${NC}"
    done
    echo
    echo -e "${RED}Some tests failed. Check the detailed output above.${NC}"
    exit 1
else
    echo -e "${GREEN}All tests passed successfully! 🎉${NC}"
fi

echo "Test results saved in: $RESULTS_DIR"
echo "Timestamp: $TIMESTAMP"
