#!/bin/bash

# Build script for all EcoScooter microservices

set -e

echo "======================================"
echo "Building EcoScooter Microservices"
echo "======================================"

# Build with Maven
echo "Building with Maven..."
mvn clean package -DskipTests

echo ""
echo "======================================"
echo "Building Docker Images"
echo "======================================"

SERVICES=(
    "infra-discovery"
    "infra-config"
    "infra-gateway"
    "auth-service"
    "scooter-service"
    "rental-service"
    "billing-service"
)

VERSION="1.0.0"

for SERVICE in "${SERVICES[@]}"
do
    echo "Building Docker image for $SERVICE..."
    docker build \
        --build-arg SERVICE_NAME=$SERVICE \
        -t ecoscooter/$SERVICE:$VERSION \
        -t ecoscooter/$SERVICE:latest \
        .
    echo "✓ $SERVICE built successfully"
done

echo ""
echo "======================================"
echo "Build Complete!"
echo "======================================"
echo ""
echo "Images created:"
docker images | grep ecoscooter

echo ""
echo "To push images to registry:"
echo "docker push ecoscooter/<service-name>:$VERSION"

