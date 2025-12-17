#!/bin/bash

# Cleanup script for EcoScooter Kubernetes deployment

set -e

echo "======================================"
echo "Cleaning up EcoScooter from Kubernetes"
echo "======================================"

echo ""
echo "Uninstalling Helm releases..."
SERVICES=(
    "infra-discovery"
    "infra-config"
    "infra-gateway"
    "auth-service"
    "scooter-service"
    "rental-service"
    "billing-service"
)

for SERVICE in "${SERVICES[@]}"
do
    echo "Uninstalling $SERVICE..."
    helm uninstall $SERVICE 2>/dev/null || echo "  (not found, skipping)"
done

echo ""
echo "Deleting stateful services..."
kubectl delete -f k8s/stateful/graylog.yaml 2>/dev/null || true
kubectl delete -f k8s/stateful/grafana.yaml 2>/dev/null || true
kubectl delete -f k8s/stateful/prometheus.yaml 2>/dev/null || true
kubectl delete -f k8s/stateful/jaeger.yaml 2>/dev/null || true
kubectl delete -f k8s/stateful/kafka-zookeeper.yaml 2>/dev/null || true
kubectl delete -f k8s/stateful/redis.yaml 2>/dev/null || true
kubectl delete -f k8s/stateful/postgresql.yaml 2>/dev/null || true

echo ""
echo "Deleting PVCs..."
kubectl delete pvc --all

echo ""
echo "======================================"
echo "Cleanup Complete!"
echo "======================================"

echo ""
echo "Remaining resources:"
kubectl get all

