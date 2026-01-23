# Deployment Directory

This directory contains all deployment scripts and configurations for one-click deployment.

## Quick Start

### Development Deployment (Database Only)
```bash
cd deployment
chmod +x deploy.sh
./deploy.sh dev
```

### Production Deployment (Full Stack)
```bash
cd deployment
./deploy.sh prod
```

### Interactive Menu
```bash
cd deployment
./deploy.sh
```

## Files

- `deploy.sh` - Main deployment script
- `docker-compose.yml` - Docker Compose configuration
- `Dockerfile` - Application container image
- `.env.dev` - Development environment variables
- `.env.prod` - Production environment variables
- `init-scripts/` - Database initialization scripts

## Commands

```bash
# Deploy development
./deploy.sh dev

# Deploy production
./deploy.sh prod

# Deploy with PgAdmin
./deploy.sh tools

# Stop all services
./deploy.sh stop

# Show logs
./deploy.sh logs

# Show status
./deploy.sh status

# Clean everything
./deploy.sh clean
```

## Ports

- Application: 8080
- PostgreSQL: 5432
- PgAdmin: 5050 (when using tools profile)
