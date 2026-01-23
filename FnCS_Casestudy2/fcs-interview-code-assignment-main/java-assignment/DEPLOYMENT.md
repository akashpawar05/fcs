# Warehouse Management System - Deployment Guide

## 🚀 One-Click Deployment

This project includes comprehensive deployment automation for quick and easy setup.

---

## Quick Start (Fastest Way)

### Option 1: Interactive Quick Start

```bash
chmod +x quick-start.sh
./quick-start.sh
```

This will guide you through the setup process.

### Option 2: Direct Commands

**Development (Database only):**
```bash
cd deployment
chmod +x deploy.sh
./deploy.sh dev
```

**Production (Full stack):**
```bash
cd deployment
./deploy.sh prod
```

---

## Deployment Options

### 1. Development Deployment

**What it does:**
- Starts PostgreSQL database in Docker
- Allows you to run the application locally with hot reload

**Command:**
```bash
./deployment/deploy.sh dev
```

**Then run the app:**
```bash
./mvnw quarkus:dev
```

**Access:**
- Application: http://localhost:8080
- Database: localhost:5432

---

### 2. Production Deployment

**What it does:**
- Builds optimized Docker image
- Starts PostgreSQL database
- Starts application in production mode
- Includes health checks and monitoring

**Command:**
```bash
./deployment/deploy.sh prod
```

**Access:**
- Application: http://localhost:8080
- Health: http://localhost:8080/q/health
- Swagger: http://localhost:8080/q/swagger-ui

---

### 3. Deployment with Management Tools

**What it does:**
- Everything from production deployment
- Adds PgAdmin for database management

**Command:**
```bash
./deployment/deploy.sh tools
```

**Access:**
- Application: http://localhost:8080
- PgAdmin: http://localhost:5050
  - Email: admin@warehouse.com
  - Password: admin (change in .env.prod)

---

## Deployment Script Commands

The `deploy.sh` script supports both interactive menu and direct commands:

### Interactive Menu
```bash
cd deployment
./deploy.sh
```

### Direct Commands

| Command | Description |
|---------|-------------|
| `./deploy.sh dev` | Deploy development environment |
| `./deploy.sh prod` | Deploy production environment |
| `./deploy.sh tools` | Deploy with PgAdmin |
| `./deploy.sh stop` | Stop all services |
| `./deploy.sh logs` | Show all logs |
| `./deploy.sh logs <service>` | Show specific service logs |
| `./deploy.sh status` | Show service status |
| `./deploy.sh clean` | Remove all containers and data |

---

## Configuration

### Environment Files

**Development:** `deployment/.env.dev`
```bash
DB_NAME=warehouse_management
DB_USERNAME=postgres
DB_PASSWORD=postgres
DB_PORT=5432
APP_PORT=8080
```

**Production:** `deployment/.env.prod`
```bash
DB_NAME=warehouse_management
DB_USERNAME=postgres
DB_PASSWORD=change_me_in_production  # ⚠️ Change this!
DB_PORT=5432
APP_PORT=8080
PGADMIN_EMAIL=admin@warehouse.com
PGADMIN_PASSWORD=change_me_in_production  # ⚠️ Change this!
```

### Custom Configuration

You can override any setting using environment variables:

```bash
export DB_PASSWORD=my_secure_password
export APP_PORT=9090
./deployment/deploy.sh prod
```

---

## Deployment Structure

```
deployment/
├── deploy.sh              # Main deployment script
├── docker-compose.yml     # Docker Compose configuration
├── Dockerfile            # Application container image
├── .env.dev              # Development environment
├── .env.prod             # Production environment
├── health-check.sh       # Health verification script
├── init-scripts/         # Database initialization
│   └── 01-init.sql
└── README.md             # Deployment documentation
```

---

## Health Checks

### Manual Health Check

```bash
cd deployment
./health-check.sh
```

### API Endpoints

```bash
# Overall health
curl http://localhost:8080/q/health

# Liveness (is app running?)
curl http://localhost:8080/q/health/live

# Readiness (is app ready to serve?)
curl http://localhost:8080/q/health/ready
```

---

## Viewing Logs

### All Services
```bash
cd deployment
./deploy.sh logs
```

### Specific Service
```bash
./deploy.sh logs warehouse-app
./deploy.sh logs postgres
```

### Docker Commands
```bash
# Follow logs
docker-compose logs -f

# Last 100 lines
docker-compose logs --tail=100

# Specific service
docker-compose logs -f warehouse-app
```

---

## Troubleshooting

### Services Won't Start

**Check Docker:**
```bash
docker info
```

**Check ports:**
```bash
netstat -an | grep -E '8080|5432'
```

**View logs:**
```bash
cd deployment
./deploy.sh logs
```

### Database Connection Issues

**Check database is running:**
```bash
docker ps | grep postgres
```

**Test connection:**
```bash
docker exec -it warehouse-postgres psql -U postgres -d warehouse_management
```

### Application Not Responding

**Check health:**
```bash
./deployment/health-check.sh
```

**Restart services:**
```bash
cd deployment
./deploy.sh stop
./deploy.sh prod
```

---

## Stopping Services

### Stop All Services
```bash
cd deployment
./deploy.sh stop
```

### Stop Specific Service
```bash
docker-compose stop warehouse-app
```

---

## Cleaning Up

### Remove Containers (Keep Data)
```bash
cd deployment
./deploy.sh stop
```

### Remove Everything (Including Data)
```bash
cd deployment
./deploy.sh clean
```

**⚠️ Warning:** This will delete all data!

---

## Production Deployment Checklist

Before deploying to production:

- [ ] Change database password in `.env.prod`
- [ ] Change PgAdmin password in `.env.prod`
- [ ] Review `application.properties` settings
- [ ] Set up SSL/TLS for database connection
- [ ] Configure firewall rules
- [ ] Set up backup strategy
- [ ] Configure monitoring and alerting
- [ ] Review resource limits in `docker-compose.yml`
- [ ] Test disaster recovery procedures

---

## Advanced Usage

### Custom Docker Compose

```bash
# Use custom compose file
docker-compose -f deployment/docker-compose.yml -f docker-compose.override.yml up -d

# Scale application (if configured)
docker-compose up -d --scale warehouse-app=3
```

### Build Only

```bash
cd deployment
docker-compose build --no-cache
```

### Database Backup

```bash
# Backup
docker exec warehouse-postgres pg_dump -U postgres warehouse_management > backup.sql

# Restore
cat backup.sql | docker exec -i warehouse-postgres psql -U postgres warehouse_management
```

---

## CI/CD Integration

The deployment scripts can be integrated into CI/CD pipelines:

### GitHub Actions Example

```yaml
- name: Deploy to Production
  run: |
    cd deployment
    ./deploy.sh prod
```

### Jenkins Example

```groovy
stage('Deploy') {
    steps {
        sh 'cd deployment && ./deploy.sh prod'
    }
}
```

---

## Monitoring

### Container Stats

```bash
docker stats warehouse-app warehouse-postgres
```

### Resource Usage

```bash
docker-compose ps
docker system df
```

---

## Support

For issues:
1. Check logs: `./deploy.sh logs`
2. Check health: `./health-check.sh`
3. Review this documentation
4. Check Docker and Docker Compose versions

---

## Summary

**Fastest way to get started:**
```bash
./quick-start.sh
```

**Development:**
```bash
./deployment/deploy.sh dev
./mvnw quarkus:dev
```

**Production:**
```bash
./deployment/deploy.sh prod
```

**Stop:**
```bash
./deployment/deploy.sh stop
```

That's it! 🚀
