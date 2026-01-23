#!/bin/bash

###############################################################################
# Health Check Script
# Verifies all services are running correctly
###############################################################################

set -e

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

APP_URL="${APP_URL:-http://localhost:8080}"
DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-5432}"

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}Health Check - Warehouse Management${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Check PostgreSQL
echo -n "Checking PostgreSQL... "
if docker exec warehouse-postgres pg_isready -U postgres > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Running${NC}"
else
    echo -e "${RED}✗ Not Running${NC}"
fi

# Check Application
echo -n "Checking Application... "
if curl -sf "$APP_URL/q/health/live" > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Running${NC}"
else
    echo -e "${RED}✗ Not Running${NC}"
fi

# Check Readiness
echo -n "Checking Readiness... "
if curl -sf "$APP_URL/q/health/ready" > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Ready${NC}"
else
    echo -e "${YELLOW}⚠ Not Ready${NC}"
fi

echo ""
echo -e "${BLUE}Detailed Health Status:${NC}"
curl -s "$APP_URL/q/health" | jq '.' 2>/dev/null || echo "Install jq for formatted output"

echo ""
echo -e "${BLUE}Service URLs:${NC}"
echo "  • Application: $APP_URL"
echo "  • Health: $APP_URL/q/health"
echo "  • Swagger: $APP_URL/q/swagger-ui"
echo "  • Database: $DB_HOST:$DB_PORT"
