# Database Setup Guide - Warehouse Management System

## Overview

This guide provides instructions for setting up the PostgreSQL database for the Warehouse Management System.

## Database Configuration

The application is configured to use PostgreSQL with the following default settings:

### Development Environment
- **Database Name:** `warehouse_management`
- **Username:** `postgres`
- **Password:** `postgres`
- **Host:** `localhost` (configurable via `DB_HOST` environment variable)
- **Port:** `5432` (configurable via `DB_PORT` environment variable)
- **Connection Pool:** 2-10 connections

### Production Environment
- **Database Name:** `warehouse_management`
- **Username:** Configurable via `DB_USERNAME` environment variable (default: `postgres`)
- **Password:** Configurable via `DB_PASSWORD` environment variable (default: `postgres`)
- **Host:** Configurable via `DB_HOST` environment variable (default: `localhost`)
- **Port:** Configurable via `DB_PORT` environment variable (default: `5432`)
- **Connection Pool:** 5-20 connections

---

## Quick Start

### Option 1: Using Docker (Recommended)

#### 1. Start PostgreSQL Container

```bash
docker run --name warehouse-postgres \
  -e POSTGRES_DB=warehouse_management \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  -d postgres:15-alpine
```

#### 2. Verify Container is Running

```bash
docker ps | grep warehouse-postgres
```

#### 3. Run the Application

```bash
cd java-assignment
./mvnw quarkus:dev
```

The application will:
- Connect to PostgreSQL
- Create database schema automatically
- Load initial data from `import.sql`
- Start on `http://localhost:8080`

---

### Option 2: Using Local PostgreSQL Installation

#### 1. Install PostgreSQL

**Ubuntu/Debian:**
```bash
sudo apt update
sudo apt install postgresql postgresql-contrib
```

**macOS (using Homebrew):**
```bash
brew install postgresql@15
brew services start postgresql@15
```

**Windows:**
Download and install from [PostgreSQL Official Website](https://www.postgresql.org/download/windows/)

#### 2. Create Database

```bash
# Connect to PostgreSQL
sudo -u postgres psql

# Create database
CREATE DATABASE warehouse_management;

# Create user (if needed)
CREATE USER postgres WITH PASSWORD 'postgres';

# Grant privileges
GRANT ALL PRIVILEGES ON DATABASE warehouse_management TO postgres;

# Exit
\q
```

#### 3. Verify Connection

```bash
psql -h localhost -U postgres -d warehouse_management -c "SELECT version();"
```

#### 4. Run the Application

```bash
cd java-assignment
./mvnw quarkus:dev
```

---

## Environment Variables

You can override database settings using environment variables:

```bash
# Development
export DB_HOST=localhost
export DB_PORT=5432
export DB_USERNAME=postgres
export DB_PASSWORD=postgres

# Run application
./mvnw quarkus:dev
```

```bash
# Production
export DB_HOST=your-db-host.com
export DB_PORT=5432
export DB_USERNAME=your_username
export DB_PASSWORD=your_password

# Run application
./mvnw quarkus:run
```

---

## Database Schema

The application uses Hibernate ORM to automatically manage the database schema.

### Schema Management Modes

**Development Mode (`drop-and-create`):**
- Drops existing schema on startup
- Creates fresh schema
- Loads initial data from `import.sql`
- **⚠️ WARNING:** All data is lost on restart!

**Production Mode (`validate`):**
- Validates schema against entities
- Does NOT modify schema
- Fails if schema doesn't match
- **Recommended for production**

### Entities

The application manages the following entities:

1. **Store** - Retail store information
2. **Product** - Product catalog
3. **Warehouse (DbWarehouse)** - Warehouse units with:
   - `id` (Primary Key)
   - `businessUnitCode` (Unique identifier)
   - `location` (Location identifier)
   - `capacity` (Maximum capacity)
   - `stock` (Current stock level)
   - `createdAt` (Creation timestamp)
   - `archivedAt` (Archive timestamp, null for active)

---

## Initial Data

The application loads initial data from `src/main/resources/import.sql` on startup (in development mode).

**Sample Data Included:**
- Stores
- Products
- Sample warehouses (if any)

---

## Database Operations

### Connect to Database

```bash
# Using psql
psql -h localhost -U postgres -d warehouse_management

# Using Docker
docker exec -it warehouse-postgres psql -U postgres -d warehouse_management
```

### Useful SQL Commands

```sql
-- List all tables
\dt

-- Describe warehouse table
\d warehouse

-- View all warehouses
SELECT * FROM warehouse;

-- View active warehouses
SELECT * FROM warehouse WHERE archived_at IS NULL;

-- View archived warehouses
SELECT * FROM warehouse WHERE archived_at IS NOT NULL;

-- Count warehouses by location
SELECT location, COUNT(*) 
FROM warehouse 
WHERE archived_at IS NULL 
GROUP BY location;

-- Check total capacity by location
SELECT location, SUM(capacity) as total_capacity
FROM warehouse 
WHERE archived_at IS NULL 
GROUP BY location;
```

---

## Troubleshooting

### Issue: Connection Refused

**Symptoms:**
```
Connection to localhost:5432 refused
```

**Solutions:**
1. Verify PostgreSQL is running:
   ```bash
   # Docker
   docker ps | grep postgres
   
   # Linux
   sudo systemctl status postgresql
   
   # macOS
   brew services list | grep postgresql
   ```

2. Check port is correct:
   ```bash
   netstat -an | grep 5432
   ```

3. Verify firewall settings allow connection to port 5432

### Issue: Authentication Failed

**Symptoms:**
```
FATAL: password authentication failed for user "postgres"
```

**Solutions:**
1. Verify credentials in `application.properties`
2. Check environment variables are set correctly
3. Reset PostgreSQL password:
   ```bash
   sudo -u postgres psql
   ALTER USER postgres PASSWORD 'postgres';
   ```

### Issue: Database Does Not Exist

**Symptoms:**
```
FATAL: database "warehouse_management" does not exist
```

**Solutions:**
1. Create the database:
   ```bash
   sudo -u postgres psql -c "CREATE DATABASE warehouse_management;"
   ```

2. Or let Quarkus Dev Services create it automatically:
   ```properties
   # In application.properties
   quarkus.devservices.enabled=true
   ```

### Issue: Schema Validation Failed

**Symptoms:**
```
Schema-validation: missing table [warehouse]
```

**Solutions:**
1. In development, use `drop-and-create`:
   ```properties
   quarkus.hibernate-orm.database.generation=drop-and-create
   ```

2. In production, run migrations or create schema manually

---

## Production Deployment

### 1. Prepare Database

```sql
-- Create production database
CREATE DATABASE warehouse_management;

-- Create application user
CREATE USER warehouse_app WITH PASSWORD 'secure_password_here';

-- Grant necessary privileges
GRANT CONNECT ON DATABASE warehouse_management TO warehouse_app;
GRANT USAGE ON SCHEMA public TO warehouse_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO warehouse_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO warehouse_app;

-- Set default privileges for future tables
ALTER DEFAULT PRIVILEGES IN SCHEMA public 
GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO warehouse_app;

ALTER DEFAULT PRIVILEGES IN SCHEMA public 
GRANT USAGE, SELECT ON SEQUENCES TO warehouse_app;
```

### 2. Run Database Migrations

For production, it's recommended to use a migration tool like Flyway or Liquibase instead of Hibernate's auto-generation.

### 3. Configure Application

```bash
# Set production environment variables
export DB_HOST=production-db-host.com
export DB_PORT=5432
export DB_USERNAME=warehouse_app
export DB_PASSWORD=secure_password_here
export QUARKUS_PROFILE=prod

# Run application
./mvnw clean package -Pnative
./target/java-code-assignment-1.0.0-SNAPSHOT-runner
```

---

## Backup and Restore

### Backup Database

```bash
# Full backup
pg_dump -h localhost -U postgres warehouse_management > warehouse_backup.sql

# Compressed backup
pg_dump -h localhost -U postgres warehouse_management | gzip > warehouse_backup.sql.gz

# Docker backup
docker exec warehouse-postgres pg_dump -U postgres warehouse_management > warehouse_backup.sql
```

### Restore Database

```bash
# Restore from backup
psql -h localhost -U postgres warehouse_management < warehouse_backup.sql

# Restore compressed backup
gunzip -c warehouse_backup.sql.gz | psql -h localhost -U postgres warehouse_management

# Docker restore
cat warehouse_backup.sql | docker exec -i warehouse-postgres psql -U postgres warehouse_management
```

---

## Monitoring

### Connection Pool Monitoring

The application uses HikariCP for connection pooling. Monitor via:

1. **Application Logs:**
   ```
   grep "HikariPool" logs/application.log
   ```

2. **Health Checks:**
   ```bash
   curl http://localhost:8080/q/health
   ```

3. **Metrics (if enabled):**
   ```bash
   curl http://localhost:8080/q/metrics
   ```

### Database Performance

```sql
-- Active connections
SELECT count(*) FROM pg_stat_activity WHERE datname = 'warehouse_management';

-- Long-running queries
SELECT pid, now() - pg_stat_activity.query_start AS duration, query 
FROM pg_stat_activity 
WHERE datname = 'warehouse_management' AND state = 'active'
ORDER BY duration DESC;

-- Table sizes
SELECT 
    schemaname,
    tablename,
    pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) AS size
FROM pg_tables
WHERE schemaname = 'public'
ORDER BY pg_total_relation_size(schemaname||'.'||tablename) DESC;
```

---

## Security Best Practices

1. **Use Strong Passwords:**
   - Never use default passwords in production
   - Use password managers or secret management tools

2. **Limit Privileges:**
   - Application user should have minimal required privileges
   - Don't use superuser accounts for applications

3. **Enable SSL/TLS:**
   ```properties
   quarkus.datasource.jdbc.url=jdbc:postgresql://host:5432/warehouse_management?ssl=true&sslmode=require
   ```

4. **Network Security:**
   - Use private networks for database connections
   - Configure PostgreSQL `pg_hba.conf` appropriately
   - Use firewalls to restrict access

5. **Regular Backups:**
   - Automate daily backups
   - Test restore procedures regularly
   - Store backups securely off-site

---

## Additional Resources

- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Quarkus Datasource Guide](https://quarkus.io/guides/datasource)
- [Hibernate ORM Guide](https://quarkus.io/guides/hibernate-orm)
- [Docker PostgreSQL Image](https://hub.docker.com/_/postgres)

---

## Support

For issues or questions:
1. Check application logs: `logs/application.log`
2. Check PostgreSQL logs
3. Review this documentation
4. Consult Quarkus and PostgreSQL documentation
