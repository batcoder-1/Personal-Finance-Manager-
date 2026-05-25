# Docker Deployment Guide for Personal Finance Manager

## Prerequisites
- Docker and Docker Compose installed
- At least 512MB of available memory
- Port 8080 available on your host machine

## Quick Start

### 1. Build and Run with Docker Compose (Recommended)

```bash
cd /path/to/Personal-Finance-Manager-
docker-compose up -d
```

This will:
- Build the Docker image from the Dockerfile
- Start the container with the proper configuration
- Set up a health check

### 2. Verify the Application is Running

```bash
# Check container status
docker-compose ps

# View application logs
docker-compose logs -f app

# Test the application
curl http://localhost:8080/health
```

### 3. Access the Application

- **Main API**: http://localhost:8080
- **H2 Console**: http://localhost:8080/h2-console

## Docker Commands

### Build the Image
```bash
docker build -t personal-finance-manager:1.0.0 .
```

### Run Container
```bash
docker run -d \
  --name personal-finance-manager \
  -p 8080:8080 \
  -e JAVA_OPTS="-Xmx512m -Xms256m" \
  personal-finance-manager:1.0.0
```

### Stop and Remove Container
```bash
docker-compose down
```

### View Logs
```bash
docker-compose logs -f app
```

### Access Container Shell
```bash
docker-compose exec app sh
```

## Docker Compose Services

### Application Service (app)
- **Image**: Built from local Dockerfile
- **Container Name**: personal-finance-manager
- **Port**: 8080 (host) → 8080 (container)
- **Restart Policy**: unless-stopped
- **Network**: finance-network (bridge)
- **Health Check**: Enabled (30s interval)

## Environment Variables

The `.env` file contains all application configuration. You can modify it to customize:
- Database settings
- JPA/Hibernate configuration
- Logging levels
- JVM memory allocation
- Session configuration

For production deployment:
1. Update database URL to use a persistent database (PostgreSQL, MySQL, etc.)
2. Adjust JVM memory settings based on your host capacity
3. Update security configurations
4. Set appropriate logging levels

## Troubleshooting

### Container fails to start
```bash
# Check logs
docker-compose logs app

# Increase available memory
# Modify docker-compose.yml environment section:
# JAVA_OPTS=-Xmx1024m -Xms512m
```

### Port already in use
```bash
# Change port mapping in docker-compose.yml:
# ports:
#   - "8081:8080"
```

### Health check failing
```bash
# Wait for application to fully start (40 seconds)
# Check if endpoint is available
curl http://localhost:8080/actuator/health
```

## Production Considerations

1. **Database**: Switch from H2 in-memory to persistent database (PostgreSQL, MySQL)
2. **Environment Variables**: Use secrets manager for sensitive data
3. **Memory**: Adjust JVM heap size based on container memory limits
4. **Logging**: Send logs to external logging service
5. **Network**: Configure proper firewall rules
6. **Image Registry**: Push image to Docker Hub or private registry
7. **SSL/TLS**: Add reverse proxy (nginx) for HTTPS
8. **Backup**: Configure volume mounts for persistent data

## Example Production docker-compose.yml

To use a PostgreSQL database instead of H2, update docker-compose.yml:

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: finance_db
      POSTGRES_USER: finance_user
      POSTGRES_PASSWORD: strong_password
    volumes:
      - postgres_data:/var/lib/postgresql/data
    networks:
      - finance-network

  app:
    build:
      context: .
      dockerfile: Dockerfile
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/finance_db
      SPRING_DATASOURCE_USERNAME: finance_user
      SPRING_DATASOURCE_PASSWORD: strong_password
      SPRING_JPA_DATABASE_PLATFORM: org.hibernate.dialect.PostgreSQLDialect
    depends_on:
      - postgres
    ports:
      - "8080:8080"
    networks:
      - finance-network

volumes:
  postgres_data:

networks:
  finance-network:
```

## Useful Docker Commands

```bash
# Build without cache
docker-compose build --no-cache

# Scale services (if applicable)
docker-compose up -d --scale app=3

# Remove all containers, networks, images, volumes
docker-compose down -v --rmi all

# Check resource usage
docker stats

# Inspect container details
docker inspect personal-finance-manager
```
