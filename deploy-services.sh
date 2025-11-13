#!/bin/bash

# Fast Deployment Script for Modern ESB Services
set -e

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${BLUE}🚀 Deploying Modern ESB Services...${NC}"

# Replace IMAGE_TAG in all service manifests
sed -i 's/IMAGE_TAG/latest/g' infrastructure/kubernetes/services/*.yaml

# Deploy services
services=("message-router" "connector-service" "transformation-service" "telco-protocol-service")

for service in "${services[@]}"; do
    echo -e "${YELLOW}Deploying ${service}...${NC}"
    kubectl apply -f infrastructure/kubernetes/services/${service}.yaml
    echo -e "${GREEN}✅ ${service} deployed${NC}"
done

# Wait for deployments
echo -e "${BLUE}⏳ Waiting for services to be ready...${NC}"

for service in "${services[@]}"; do
    kubectl rollout status deployment/${service} -n esb-core --timeout=300s
    kubectl wait --for=condition=ready pod -l app=${service} -n esb-core --timeout=300s
    echo -e "${GREEN}✅ ${service} is ready${NC}"
done

# Get LoadBalancer IPs
echo -e "${BLUE}🌐 Service URLs:${NC}"

# Get external IP for Kong API Gateway
KONG_IP=$(kubectl get svc kong-proxy -n esb-gateway -o jsonpath='{.status.loadBalancer.ingress[0].ip}')
echo -e "🔗 API Gateway: http://${KONG_IP}"

# Get internal service URLs
echo -e "🔗 Message Router: http://message-router.esb-core.svc.cluster.local:8080"
echo -e "🔗 Connector Service: http://connector-service.esb-core.svc.cluster.local:8080"
echo -e "🔗 Transformation Service: http://transformation-service.esb-core.svc.cluster.local:8080"
echo -e "🔗 Telco Protocol Service: http://telco-protocol-service.esb-telco.svc.cluster.local:8080"

echo -e "${GREEN}🎉 All services deployed successfully!${NC}"

# Test API Gateway
echo -e "${BLUE}🧪 Testing API Gateway...${NC}"
curl -X GET http://${KONG_IP}/api/v1/router/health || echo "API Gateway not ready yet"

echo -e "${GREEN}✅ Deployment complete!${NC}"