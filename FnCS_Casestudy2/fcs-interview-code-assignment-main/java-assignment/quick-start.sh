#!/bin/bash

###############################################################################
# Quick Start Script - Warehouse Management System
# 
# This script provides the fastest way to get started
###############################################################################

set -e

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}Warehouse Management System${NC}"
echo -e "${BLUE}Quick Start${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Navigate to deployment directory
cd "$(dirname "$0")/deployment"

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker and try again."
    exit 1
fi

echo "✓ Docker is running"
echo ""

# Ask user for deployment type
echo "Select deployment type:"
echo "1) Development (Database only - run app locally)"
echo "2) Production (Full stack in Docker)"
echo ""
read -p "Enter choice (1 or 2): " choice

case $choice in
    1)
        echo ""
        echo "🚀 Starting development environment..."
        ./deploy.sh dev
        echo ""
        echo -e "${GREEN}========================================${NC}"
        echo -e "${GREEN}Development Environment Ready!${NC}"
        echo -e "${GREEN}========================================${NC}"
        echo ""
        echo "Next steps:"
        echo "  1. Open a new terminal"
        echo "  2. Run: ./mvnw quarkus:dev"
        echo "  3. Open: http://localhost:8080"
        echo ""
        ;;
    2)
        echo ""
        echo "🚀 Starting production environment..."
        ./deploy.sh prod
        echo ""
        echo -e "${GREEN}========================================${NC}"
        echo -e "${GREEN}Production Environment Ready!${NC}"
        echo -e "${GREEN}========================================${NC}"
        echo ""
        echo "Access your application:"
        echo "  • Application: http://localhost:8080"
        echo "  • Health Check: http://localhost:8080/q/health"
        echo "  • Swagger UI: http://localhost:8080/q/swagger-ui"
        echo ""
        ;;
    *)
        echo "Invalid choice. Exiting."
        exit 1
        ;;
esac
