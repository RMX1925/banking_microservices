#!/bin/bash

# Banking Microservices Javadoc Generation Script
# This script generates comprehensive Javadoc documentation for all services

echo "🚀 Banking Microservices Javadoc Generation"
echo "============================================="

# Set colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    print_error "Maven is not installed or not in PATH"
    exit 1
fi

print_status "Maven found: $(mvn --version | head -n 1)"

# Create documentation directory
DOCS_DIR="target/site/apidocs"
mkdir -p "$DOCS_DIR"

print_status "Starting Javadoc generation for all services..."

# Generate aggregate Javadoc for all modules
print_status "Generating aggregate Javadoc documentation..."
if mvn clean compile javadoc:aggregate -q; then
    print_success "Aggregate Javadoc generated successfully"
else
    print_error "Failed to generate aggregate Javadoc"
    exit 1
fi

# Generate individual service Javadocs
services=("user-service" "account-service" "transaction-service" "loan-service" "logging-service")

for service in "${services[@]}"; do
    if [ -d "$service" ]; then
        print_status "Generating Javadoc for $service..."
        cd "$service"
        
        if mvn javadoc:javadoc -q; then
            print_success "Javadoc generated for $service"
        else
            print_warning "Failed to generate Javadoc for $service"
        fi
        
        cd ..
    else
        print_warning "Service directory $service not found"
    fi
done

# Generate site documentation
print_status "Generating site documentation..."
if mvn site -q; then
    print_success "Site documentation generated"
else
    print_warning "Site generation had issues (non-critical)"
fi

# Copy additional documentation
print_status "Copying additional documentation..."
if [ -d "docs" ]; then
    cp -r docs/ target/site/
    print_success "Additional documentation copied"
fi

# Generate index page
print_status "Creating documentation index..."
cat > target/site/index.html << 'EOF'
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Banking Microservices Documentation</title>
    <style>
        body {
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
            line-height: 1.6;
            margin: 0;
            padding: 20px;
            background-color: #f5f5f5;
        }
        .container {
            max-width: 1200px;
            margin: 0 auto;
            background: white;
            padding: 30px;
            border-radius: 8px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        h1 {
            color: #2c3e50;
            border-bottom: 3px solid #3498db;
            padding-bottom: 10px;
        }
        h2 {
            color: #34495e;
            margin-top: 30px;
        }
        .grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
            gap: 20px;
            margin: 20px 0;
        }
        .card {
            border: 1px solid #ddd;
            border-radius: 6px;
            padding: 20px;
            background: #fafafa;
            transition: transform 0.2s;
        }
        .card:hover {
            transform: translateY(-2px);
            box-shadow: 0 4px 12px rgba(0,0,0,0.15);
        }
        .card h3 {
            margin-top: 0;
            color: #2980b9;
        }
        .btn {
            display: inline-block;
            padding: 8px 16px;
            background: #3498db;
            color: white;
            text-decoration: none;
            border-radius: 4px;
            margin-right: 10px;
            margin-bottom: 10px;
        }
        .btn:hover {
            background: #2980b9;
        }
        .version {
            background: #27ae60;
            color: white;
            padding: 2px 8px;
            border-radius: 3px;
            font-size: 12px;
        }
        footer {
            text-align: center;
            margin-top: 40px;
            padding-top: 20px;
            border-top: 1px solid #eee;
            color: #666;
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>🏦 Banking Microservices Documentation <span class="version">v1.0</span></h1>
        
        <p>Welcome to the comprehensive documentation for the Banking Microservices application. This system demonstrates modern microservices architecture using Spring Boot, Spring Cloud, and industry best practices.</p>
        
        <h2>📚 API Documentation</h2>
        <div class="grid">
            <div class="card">
                <h3>Complete API Reference</h3>
                <p>Comprehensive Javadoc documentation for all services, classes, and methods.</p>
                <a href="apidocs/index.html" class="btn">View Javadoc</a>
            </div>
            
            <div class="card">
                <h3>Service Documentation</h3>
                <p>Individual service documentation with examples and usage guidelines.</p>
                <a href="user-service/target/site/apidocs/index.html" class="btn">User Service</a>
                <a href="account-service/target/site/apidocs/index.html" class="btn">Account Service</a>
                <a href="transaction-service/target/site/apidocs/index.html" class="btn">Transaction Service</a>
                <a href="loan-service/target/site/apidocs/index.html" class="btn">Loan Service</a>
            </div>
        </div>
        
        <h2>📖 Project Documentation</h2>
        <div class="grid">
            <div class="card">
                <h3>Architecture Guide</h3>
                <p>System architecture, design patterns, and microservices communication.</p>
                <a href="docs/ARCHITECTURE.md" class="btn">View Architecture</a>
            </div>
            
            <div class="card">
                <h3>API Reference</h3>
                <p>REST API endpoints, request/response examples, and authentication.</p>
                <a href="docs/API.md" class="btn">View API Docs</a>
            </div>
            
            <div class="card">
                <h3>Security Guide</h3>
                <p>Security implementation, JWT authentication, and best practices.</p>
                <a href="docs/SECURITY.md" class="btn">View Security</a>
            </div>
            
            <div class="card">
                <h3>Setup Guide</h3>
                <p>Development environment setup and getting started instructions.</p>
                <a href="docs/SETUP.md" class="btn">View Setup</a>
            </div>
            
            <div class="card">
                <h3>Deployment Guide</h3>
                <p>Docker, Kubernetes, and cloud deployment instructions.</p>
                <a href="docs/DEPLOYMENT.md" class="btn">View Deployment</a>
            </div>
            
            <div class="card">
                <h3>Testing Guide</h3>
                <p>Testing strategies, examples, and best practices.</p>
                <a href="docs/TESTING.md" class="btn">View Testing</a>
            </div>
            
            <div class="card">
                <h3>Troubleshooting</h3>
                <p>Common issues, solutions, and debugging guidelines.</p>
                <a href="docs/TROUBLESHOOTING.md" class="btn">View Troubleshooting</a>
            </div>
            
            <div class="card">
                <h3>Javadoc Guide</h3>
                <p>Documentation standards and Javadoc best practices.</p>
                <a href="docs/JAVADOC.md" class="btn">View Javadoc Guide</a>
            </div>
        </div>
        
        <h2>🔧 Quick Links</h2>
        <div class="grid">
            <div class="card">
                <h3>Development</h3>
                <a href="docs/README.md" class="btn">Project README</a>
                <a href="docs/SETUP.md" class="btn">Setup Guide</a>
            </div>
            
            <div class="card">
                <h3>Operations</h3>
                <a href="docs/DEPLOYMENT.md" class="btn">Deployment</a>
                <a href="docs/TROUBLESHOOTING.md" class="btn">Troubleshooting</a>
            </div>
        </div>
        
        <footer>
            <p>Banking Microservices v1.0 - Generated on $(date)</p>
            <p>© 2025 Banking Team. All rights reserved.</p>
        </footer>
    </div>
</body>
</html>
EOF

print_success "Documentation index created"

# Print summary
echo
print_success "🎉 Javadoc generation completed!"
echo
print_status "Documentation locations:"
echo "  📁 Aggregate Javadoc: target/site/apidocs/index.html"
echo "  📁 Documentation Index: target/site/index.html"
echo "  📁 Individual Services: [service]/target/site/apidocs/index.html"
echo
print_status "To view documentation:"
echo "  🌐 Open target/site/index.html in your browser"
echo "  🌐 Or run: open target/site/index.html (macOS)"
echo "  🌐 Or run: xdg-open target/site/index.html (Linux)"
echo

# Open documentation if on macOS
if [[ "$OSTYPE" == "darwin"* ]]; then
    read -p "Open documentation in browser? (y/n): " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        open target/site/index.html
        print_success "Documentation opened in browser"
    fi
fi

exit 0
