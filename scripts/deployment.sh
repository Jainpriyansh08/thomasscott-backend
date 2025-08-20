#!/bin/bash

# Exit on error
set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Logging function
log() {
    echo -e "${GREEN}[$(date +'%Y-%m-%d %H:%M:%S')] $1${NC}"
}

error() {
    echo -e "${RED}[$(date +'%Y-%m-%d %H:%M:%S')] ERROR: $1${NC}"
    exit 1
}

warn() {
    echo -e "${YELLOW}[$(date +'%Y-%m-%d %H:%M:%S')] WARNING: $1${NC}"
}

# Check if .env file exists in parent directory
if [ ! -f "../.env" ]; then
    error ".env file not found in parent directory. Please create it with the required environment variables."
fi

# Create symbolic link to .env if it doesn't exist
if [ ! -f ".env" ]; then
    log "Creating symbolic link to .env file..."
    ln -s ../.env .env || error "Failed to create symbolic link to .env"
fi

# Clean up Docker resources
log "Cleaning up Docker resources..."
docker system prune -f || warn "Failed to prune Docker system"
docker volume prune -f || warn "Failed to prune Docker volumes"
docker network prune -f || warn "Failed to prune Docker networks"

# Stop existing containers
log "Stopping existing containers..."
docker compose -f docker-compose.prod.yml down || warn "No containers to stop"

# Pull latest changes
log "Pulling latest changes..."
git pull origin main || error "Failed to pull latest changes"

# Build and start containers
log "Building and starting containers..."
docker compose -f docker-compose.prod.yml up -d --build || error "Failed to start containers"

# Wait for services to be healthy
log "Waiting for services to be healthy..."
MAX_RETRIES=30
RETRY_COUNT=0
while [ $RETRY_COUNT -lt $MAX_RETRIES ]; do
    if curl -s http://localhost:8080/catalogue/actuator/health | grep -q "UP"; then
        log "Application is healthy!"
        break
    fi
    RETRY_COUNT=$((RETRY_COUNT + 1))
    sleep 10
    log "Waiting for application to be healthy... (Attempt $RETRY_COUNT/$MAX_RETRIES)"
done

if [ $RETRY_COUNT -eq $MAX_RETRIES ]; then
    error "Application failed to become healthy after $MAX_RETRIES attempts"
fi

# Check database migrations
log "Checking database migrations..."
docker compose -f docker-compose.prod.yml exec -T app ./mvnw liquibase:status || warn "Failed to check database migrations"

# Final health check
log "Performing final health check..."
if curl -s http://localhost:8080/catalogue/actuator/health | grep -q "UP"; then
    log "Deployment completed successfully!"
else
    error "Deployment completed but health check failed"
fi

# Clean up unused images after successful deployment
log "Cleaning up unused images..."
docker image prune -f || warn "Failed to prune unused images"

# Show container logs
log "Container logs:"
docker compose -f docker-compose.prod.yml logs --tail=50 