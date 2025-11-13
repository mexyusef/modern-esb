#!/bin/bash

# Fast Build Script for Modern ESB Services
set -e

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${BLUE}🚀 Building Modern ESB Services...${NC}"

# Build order
services=("esb-common" "message-router" "connector-service" "transformation-service" "telco-protocol-service")

for service in "${services[@]}"; do
    echo -e "${YELLOW}Building ${service}...${NC}"
    cd services/$service
    mvn clean package -DskipTests -q
    echo -e "${GREEN}✅ ${service} built successfully${NC}"
    cd ../..
done

# Build Docker images
echo -e "${BLUE}🐳 Building Docker images...${NC}"

docker build -t esb-modern/message-router:latest services/message-router/
docker build -t esb-modern/connector-service:latest services/connector-service/
docker build -t esb-modern/transformation-service:latest services/transformation-service/
docker build -t esb-modern/telco-protocol-service:latest services/telco-protocol-service/

echo -e "${GREEN}🎉 All services built successfully!${NC}"
echo "Run ./deploy-services.sh to deploy to Kubernetes"