#!/bin/bash

# Modern ESB Phase 1 Deployment Script
# This script deploys the foundational infrastructure for the modern ESB system

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to check if kubectl is available
check_prerequisites() {
    print_status "Checking prerequisites..."

    if ! command -v kubectl &> /dev/null; then
        print_error "kubectl is not installed or not in PATH"
        exit 1
    fi

    if ! command -v helm &> /dev/null; then
        print_error "helm is not installed or not in PATH"
        exit 1
    fi

    # Check if we can connect to the cluster
    if ! kubectl cluster-info &> /dev/null; then
        print_error "Cannot connect to Kubernetes cluster"
        exit 1
    fi

    print_success "Prerequisites check passed"
}

# Function to install Istio
install_istio() {
    print_status "Installing Istio service mesh..."

    # Add Istio Helm repository
    helm repo add istio https://istio-release.storage.googleapis.com/charts
    helm repo update

    # Install Istio CRDs
    kubectl apply -f https://raw.githubusercontent.com/istio/istio/release-1.17/manifests/charts/base/crds.yaml

    # Install Istio base chart
    helm install istio-base istio/base -n istio-system --create-namespace

    # Install Istio discovery chart
    helm install istiod istio/istiod -n istio-system --wait

    # Install Istio gateway
    helm install istio-ingressgateway istio/gateway -n istio-system --wait

    # Apply our custom Istio configuration
    kubectl apply -f ../infrastructure/kubernetes/istio-installation.yaml

    print_success "Istio installation completed"
}

# Function to deploy monitoring stack
deploy_monitoring() {
    print_status "Deploying monitoring and observability stack..."

    # Add Prometheus Helm repository
    helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
    helm repo update

    # Deploy Prometheus Operator
    helm install prometheus prometheus-community/kube-prometheus-stack \
        -n esb-monitoring --create-namespace \
        --set grafana.adminPassword=admin123 \
        --set prometheus.prometheusSpec.storageSpec.volumeClaimTemplate.spec.resources.requests.storage=20Gi \
        --set prometheus.prometheusSpec.retention=15d \
        --wait

    # Apply our custom monitoring configuration
    kubectl apply -f ../infrastructure/kubernetes/monitoring-stack.yaml

    print_success "Monitoring stack deployment completed"
}

# Function to deploy message broker infrastructure
deploy_message_broker() {
    print_status "Deploying message broker infrastructure..."

    # Add Bitnami Helm repository
    helm repo add bitnami https://charts.bitnami.com/bitnami
    helm repo update

    # Deploy Zookeeper
    helm install zookeeper bitnami/zookeeper \
        -n esb-platform --create-namespace \
        --set persistence.enabled=true \
        --set persistence.size=10Gi \
        --set auth.enabled=false \
        --wait

    # Deploy Kafka
    helm install kafka bitnami/kafka \
        -n esb-platform --create-namespace \
        --set persistence.enabled=true \
        --set persistence.size=20Gi \
        --set replicaCount=3 \
        --set zookeeper.enabled=false \
        --set externalZookeeper.servers=zookeeper.esb-platform.svc.cluster.local:2181 \
        --wait

    # Deploy Redis
    helm install redis bitnami/redis \
        -n esb-platform --create-namespace \
        --set auth.enabled=true \
        -set auth.password=redispassword123 \
        --set master.persistence.enabled=true \
        --set master.persistence.size=8Gi \
        --wait

    # Apply our custom message broker configuration
    kubectl apply -f ../infrastructure/kubernetes/message-broker.yaml

    print_success "Message broker infrastructure deployment completed"
}

# Function to deploy PostgreSQL
deploy_database() {
    print_status "Deploying PostgreSQL database..."

    # Deploy PostgreSQL using Helm
    helm install postgres bitnami/postgresql \
        -n esb-platform --create-namespace \
        --set auth.postgresPassword=postgresadmin123 \
        --set auth.database=esb_platform \
        --set primary.persistence.enabled=true \
        --set primary.persistence.size=20Gi \
        --set primary.resources.requests.memory=512Mi \
        --set primary.resources.requests.cpu=250m \
        --set primary.resources.limits.memory=2Gi \
        --set primary.resources.limits.cpu=1000m \
        --wait

    # Apply our custom database configuration
    kubectl apply -f ../infrastructure/kubernetes/postgresql.yaml

    print_success "PostgreSQL deployment completed"
}

# Function to deploy security services
deploy_security() {
    print_status "Deploying security services..."

    # Deploy Keycloak
    helm install keycloak bitnami/keycloak \
        -n esb-security --create-namespace \
        --set auth.adminUser=admin \
        --set auth.adminPassword=adminpassword123 \
        --set postgresql.enabled=false \
        --set externalDatabase.host=keycloak-db.esb-security.svc.cluster.local \
        --set externalDatabase.user=keycloak \
        --set externalDatabase.password=keycloak_db_password123 \
        --set externalDatabase.database=keycloak \
        --set extraEnvVars[0].name=KC_PROXY \
        --set extraEnvVars[0].value=edge \
        --set replicaCount=2 \
        --wait

    # Deploy HashiCorp Vault
    helm install vault hashicorp/vault \
        -n esb-security \
        --set server.dev.enabled=false \
        --set server.ha.enabled=false \
        --set server.standalone.enabled=true \
        --set ui.enabled=true \
        --set global.openshift=false \
        --set injector.enabled=false \
        --wait

    # Deploy Consul
    helm install consul hashicorp/consul \
        -n esb-security \
        --set global.name=consul \
        --set server.replicas=1 \
        --set ui.enabled=true \
        --set connectInject.enabled=false \
        --wait

    # Apply our custom security configuration
    kubectl apply -f ../infrastructure/kubernetes/security-services.yaml

    print_success "Security services deployment completed"
}

# Function to deploy API Gateway
deploy_api_gateway() {
    print_status "Deploying Kong API Gateway..."

    # Add Kong Helm repository
    helm repo add kong https://charts.konghq.com
    helm repo update

    # Deploy Kong with database
    helm install kong kong/kong \
        -n esb-gateway --create-namespace \
        --set ingressController.enabled=false \
        --set env.DATABASE=postgres \
        --set env.KONG_PG_HOST=kong-db.esb-gateway.svc.cluster.local \
        --set env.KONG_PG_DATABASE=kong \
        --set env.KONG_PG_USER=kong \
        --set env.KONG_PG_PASSWORD=kong_password \
        --set env.KONG_ADMIN_ACCESS_LOG=/dev/stdout \
        --set env.KONG_ADMIN_ERROR_LOG=/dev/stderr \
        --set env.KONG_PROXY_ACCESS_LOG=/dev/stdout \
        --set env.KONG_PROXY_ERROR_LOG=/dev/stderr \
        --set env.KONG_ADMIN_LISTEN=0.0.0.0:8001 \
        --set replicaCount=2 \
        --wait

    # Apply our custom API Gateway configuration
    kubectl apply -f ../infrastructure/kubernetes/api-gateway.yaml

    print_success "API Gateway deployment completed"
}

# Function to configure namespaces and network policies
configure_namespaces() {
    print_status "Configuring namespaces and network policies..."

    # Apply cluster configuration
    kubectl apply -f ../infrastructure/kubernetes/cluster-config.yaml

    print_success "Namespaces and network policies configured"
}

# Function to wait for deployments to be ready
wait_for_deployments() {
    print_status "Waiting for all deployments to be ready..."

    # Wait for Istio components
    kubectl wait --for=condition=ready pod -l app=istiod -n istio-system --timeout=300s
    kubectl wait --for=condition=ready pod -l app=istio-ingressgateway -n istio-system --timeout=300s

    # Wait for monitoring components
    kubectl wait --for=condition=ready pod -l app.kubernetes.io/name=prometheus -n esb-monitoring --timeout=300s
    kubectl wait --for=condition=ready pod -l app.kubernetes.io/name=grafana -n esb-monitoring --timeout=300s

    # Wait for message broker components
    kubectl wait --for=condition=ready pod -l app=kafka -n esb-platform --timeout=300s
    kubectl wait --for=condition=ready pod -l app=redis -n esb-platform --timeout=300s

    # Wait for database
    kubectl wait --for=condition=ready pod -l app=postgres -n esb-platform --timeout=300s

    # Wait for security services
    kubectl wait --for=condition=ready pod -l app=keycloak -n esb-security --timeout=300s

    # Wait for API Gateway
    kubectl wait --for=condition=ready pod -l app.kong -n esb-gateway --timeout=300s

    print_success "All deployments are ready"
}

# Function to display deployment summary
display_summary() {
    print_status "Phase 1 Deployment Summary"
    echo "================================"
    echo ""
    echo "✅ Infrastructure Components Deployed:"
    echo "   - Kubernetes namespaces and network policies"
    echo "   - Istio service mesh"
    echo "   - Prometheus + Grafana monitoring stack"
    echo "   - Apache Kafka + Redis message brokers"
    echo "   - PostgreSQL database"
    echo "   - Keycloak identity management"
    echo "   - HashiCorp Vault secrets management"
    echo "   - Consul service discovery"
    echo "   - Kong API Gateway"
    echo ""
    echo "🌐 Access URLs:"
    echo "   - Grafana: http://$(kubectl get svc grafana -n esb-monitoring -o jsonpath='{.status.loadBalancer.ingress[0].ip}'):80"
    echo "   - Prometheus: http://$(kubectl get svc prometheus-server -n esb-monitoring -o jsonpath='{.status.loadBalancer.ingress[0].ip}'):80"
    echo "   - Keycloak: http://$(kubectl get svc keycloak -n esb-security -o jsonpath='{.status.loadBalancer.ingress[0].ip}'):80"
    echo "   - Kong Admin: http://$(kubectl get svc kong-admin -n esb-gateway -o jsonpath='{.status.loadBalancer.ingress[0].ip}'):8001"
    echo "   - Consul UI: http://$(kubectl get svc consul -n esb-security -o jsonpath='{.status.loadBalancer.ingress[0].ip}'):8500"
    echo ""
    echo "🔑 Default Credentials:"
    echo "   - Grafana: admin / admin123"
    echo "   - Keycloak: admin / adminpassword123"
    echo "   - PostgreSQL: esb_user / esb_password123"
    echo "   - Redis: redispassword123"
    echo ""
    echo "📝 Next Steps:"
    echo "   1. Verify all pods are running: kubectl get pods --all-namespaces"
    echo "   2. Configure Istio ingress gateway and DNS"
    echo "   3. Set up monitoring dashboards"
    echo "   4. Configure Keycloak realms and clients"
    echo "   5. Proceed to Phase 2: Core ESB Services deployment"
    echo ""
}

# Main execution function
main() {
    echo "🚀 Modern ESB Phase 1 Deployment Script"
    echo "======================================="
    echo ""

    check_prerequisites

    print_status "Starting Phase 1 deployment..."

    # Deploy in logical order
    configure_namespaces
    install_istio
    deploy_monitoring
    deploy_message_broker
    deploy_database
    deploy_security
    deploy_api_gateway

    wait_for_deployments

    print_success "Phase 1 deployment completed successfully!"
    echo ""
    display_summary
}

# Handle script interruption
trap 'print_error "Deployment interrupted"; exit 1' INT TERM

# Execute main function
main "$@"