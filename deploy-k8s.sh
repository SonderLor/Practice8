#!/bin/bash

# Kubernetes deployment script for EcoScooter

set -e

echo "======================================"
echo "Deploying EcoScooter to Kubernetes"
echo "======================================"

# Check if minikube is running
if ! minikube status &> /dev/null; then
    echo "Starting Minikube..."
    minikube start --cpus=4 --memory=8192
fi

# Use Minikube's Docker daemon
eval $(minikube docker-env)

echo ""
echo "======================================"
echo "Deploying Stateful Services"
echo "======================================"

echo "Deploying PostgreSQL..."
kubectl apply -f k8s/stateful/postgresql.yaml

echo "Deploying Redis..."
kubectl apply -f k8s/stateful/redis.yaml

echo "Deploying Kafka & Zookeeper..."
kubectl apply -f k8s/stateful/kafka-zookeeper.yaml

echo "Deploying Jaeger..."
kubectl apply -f k8s/stateful/jaeger.yaml

echo "Deploying Prometheus..."
kubectl apply -f k8s/stateful/prometheus.yaml

echo "Deploying Grafana..."
kubectl apply -f k8s/stateful/grafana.yaml

echo "Deploying Graylog (MongoDB + Elasticsearch + Graylog)..."
kubectl apply -f k8s/stateful/graylog.yaml

echo ""
echo "Waiting for stateful services to be ready..."
sleep 30

echo ""
echo "======================================"
echo "Deploying Microservices via Helm"
echo "======================================"

SERVICES=(
    "infra-discovery:8761"
    "infra-config:8888"
    "infra-gateway:8080"
    "auth-service:8081"
    "scooter-service:8082"
    "rental-service:8083"
    "billing-service:8084"
)

for SERVICE_INFO in "${SERVICES[@]}"
do
    IFS=':' read -r SERVICE PORT <<< "$SERVICE_INFO"
    
    echo "Deploying $SERVICE..."
    helm upgrade --install $SERVICE ./k8s/helm/microservice \
        --set service.name=$SERVICE \
        --set service.port=$PORT \
        --set image.repository=ecoscooter/$SERVICE \
        --set image.tag=1.0.0 \
        --set image.pullPolicy=Never
    
    echo "✓ $SERVICE deployed"
done

echo ""
echo "======================================"
echo "Deployment Complete!"
echo "======================================"

echo ""
echo "Checking pod status..."
kubectl get pods

echo ""
echo "Services:"
kubectl get services

echo ""
echo "======================================"
echo "Access URLs (use port-forward):"
echo "======================================"
echo "Eureka:     kubectl port-forward svc/infra-discovery 8761:8761"
echo "API Gateway: kubectl port-forward svc/infra-gateway 8080:8080"
echo "Grafana:    kubectl port-forward svc/grafana 3000:3000"
echo "Jaeger:     kubectl port-forward svc/jaeger 16686:16686"
echo "Prometheus: kubectl port-forward svc/prometheus 9090:9090"
echo "Graylog:    kubectl port-forward svc/graylog 9000:9000"

