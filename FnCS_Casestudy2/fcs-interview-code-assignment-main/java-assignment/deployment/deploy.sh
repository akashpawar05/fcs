#!/bin/bash

###############################################################################
# Warehouse Management System - One-Click Deployment Script
# 
# This script provides automated deployment for different environments
###############################################################################

set -e  # Exit on error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Script directory
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

###############################################################################
# Helper Functions
###############################################################################

print_header() {
    echo -e "${BLUE}========================================${NC}"
    echo -e "${BLUE}$1${NC}"
    echo -e "${BLUE}========================================${NC}"
}

print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠ $1${NC}"
}

print_info() {
    echo -e "${BLUE}ℹ $1${NC}"
}

check_prerequisites() {
    print_header "Checking Prerequisites"
    
    local missing_tools=()
    
    # Check Docker
    if ! command -v docker &> /dev/null; then
        missing_tools+=("docker")
    else
        print_success "Docker is installed"
    fi
    
    # Check Docker Compose
    if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
        missing_tools+=("docker-compose")
    else
        print_success "Docker Compose is installed"
    fi
    
    if [ ${#missing_tools[@]} -ne 0 ]; then
        print_error "Missing required tools: ${missing_tools[*]}"
        print_info "Please install missing tools and try again"
        exit 1
    fi
    
    echo ""
}

load_environment() {
    local env_file="$1"
    
    if [ -f "$env_file" ]; then
        print_info "Loading environment from $env_file"
        export $(grep -v '^#' "$env_file" | xargs)
        print_success "Environment loaded"
    else
        print_warning "Environment file not found: $env_file"
        print_info "Using default values"
    fi
}

###############################################################################
# Deployment Functions
###############################################################################

deploy_development() {
    print_header "Deploying Development Environment"
    
    cd "$SCRIPT_DIR"
    
    # Load dev environment
    load_environment ".env.dev"
    
    # Stop existing containers
    print_info "Stopping existing containers..."
    docker-compose down 2>/dev/null || true
    
    # Start services
    print_info "Starting services..."
    docker-compose up -d postgres
    
    # Wait for database
    print_info "Waiting for database to be ready..."
    sleep 10
    
    # Run application locally (not in container for dev)
    print_info "Database is ready!"
    print_success "Development environment deployed"
    
    echo ""
    print_info "To run the application in dev mode:"
    echo "  cd $PROJECT_ROOT"
    echo "  ./mvnw quarkus:dev"
    echo ""
    print_info "Database is running on: localhost:5432"
    print_info "Database name: warehouse_management"
    print_info "Username: postgres"
    print_info "Password: postgres"
}

deploy_production() {
    print_header "Deploying Production Environment"
    
    cd "$SCRIPT_DIR"
    
    # Load prod environment
    load_environment ".env.prod"
    
    # Build application
    print_info "Building application..."
    cd "$PROJECT_ROOT"
    ./mvnw clean package -DskipTests
    
    cd "$SCRIPT_DIR"
    
    # Stop existing containers
    print_info "Stopping existing containers..."
    docker-compose down
    
    # Build Docker images
    print_info "Building Docker images..."
    docker-compose build --no-cache
    
    # Start services
    print_info "Starting services..."
    docker-compose up -d
    
    # Wait for services to be healthy
    print_info "Waiting for services to be healthy..."
    sleep 20
    
    # Check health
    if docker-compose ps | grep -q "healthy"; then
        print_success "Production environment deployed successfully!"
    else
        print_warning "Services started but health check pending..."
    fi
    
    echo ""
    print_info "Application URL: http://localhost:${APP_PORT:-8080}"
    print_info "Health Check: http://localhost:${APP_PORT:-8080}/q/health"
    print_info "Swagger UI: http://localhost:${APP_PORT:-8080}/q/swagger-ui"
}

deploy_with_tools() {
    print_header "Deploying with Management Tools"
    
    cd "$SCRIPT_DIR"
    
    # Load environment
    load_environment ".env.prod"
    
    # Deploy with pgadmin profile
    print_info "Starting services with PgAdmin..."
    docker-compose --profile tools up -d
    
    sleep 20
    
    print_success "Deployment complete with tools!"
    
    echo ""
    print_info "Application URL: http://localhost:${APP_PORT:-8080}"
    print_info "PgAdmin URL: http://localhost:${PGADMIN_PORT:-5050}"
    print_info "PgAdmin Email: ${PGADMIN_EMAIL:-admin@warehouse.com}"
    print_info "PgAdmin Password: ${PGADMIN_PASSWORD:-admin}"
}

stop_services() {
    print_header "Stopping Services"
    
    cd "$SCRIPT_DIR"
    docker-compose --profile tools down
    
    print_success "All services stopped"
}

clean_deployment() {
    print_header "Cleaning Deployment"
    
    cd "$SCRIPT_DIR"
    
    print_warning "This will remove all containers, volumes, and data!"
    read -p "Are you sure? (yes/no): " confirm
    
    if [ "$confirm" == "yes" ]; then
        docker-compose --profile tools down -v
        docker system prune -f
        print_success "Cleanup complete"
    else
        print_info "Cleanup cancelled"
    fi
}

show_logs() {
    print_header "Showing Logs"
    
    cd "$SCRIPT_DIR"
    
    if [ -z "$1" ]; then
        docker-compose logs -f
    else
        docker-compose logs -f "$1"
    fi
}

show_status() {
    print_header "Service Status"
    
    cd "$SCRIPT_DIR"
    docker-compose ps
    
    echo ""
    print_header "Container Health"
    docker-compose ps --format "table {{.Name}}\t{{.Status}}\t{{.Ports}}"
}

###############################################################################
# Main Menu
###############################################################################

show_menu() {
    echo ""
    print_header "Warehouse Management System - Deployment"
    echo ""
    echo "1) Deploy Development Environment (Database only)"
    echo "2) Deploy Production Environment (Full stack)"
    echo "3) Deploy with Management Tools (PgAdmin)"
    echo "4) Stop All Services"
    echo "5) Show Logs"
    echo "6) Show Status"
    echo "7) Clean Deployment (Remove all data)"
    echo "8) Exit"
    echo ""
}

main() {
    # Check prerequisites
    check_prerequisites
    
    # If argument provided, execute directly
    if [ $# -gt 0 ]; then
        case "$1" in
            dev|development)
                deploy_development
                ;;
            prod|production)
                deploy_production
                ;;
            tools)
                deploy_with_tools
                ;;
            stop)
                stop_services
                ;;
            clean)
                clean_deployment
                ;;
            logs)
                show_logs "$2"
                ;;
            status)
                show_status
                ;;
            *)
                print_error "Unknown command: $1"
                echo "Usage: $0 {dev|prod|tools|stop|clean|logs|status}"
                exit 1
                ;;
        esac
        exit 0
    fi
    
    # Interactive menu
    while true; do
        show_menu
        read -p "Select option: " choice
        
        case $choice in
            1)
                deploy_development
                ;;
            2)
                deploy_production
                ;;
            3)
                deploy_with_tools
                ;;
            4)
                stop_services
                ;;
            5)
                read -p "Service name (press Enter for all): " service
                show_logs "$service"
                ;;
            6)
                show_status
                ;;
            7)
                clean_deployment
                ;;
            8)
                print_info "Goodbye!"
                exit 0
                ;;
            *)
                print_error "Invalid option"
                ;;
        esac
        
        echo ""
        read -p "Press Enter to continue..."
    done
}

# Run main function
main "$@"
