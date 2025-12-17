#!/bin/bash

# Test runner script for EcoScooter microservices

set -e

echo "======================================"
echo "Running EcoScooter Tests"
echo "======================================"

SERVICES=(
    "auth-service"
    "scooter-service"
    "rental-service"
    "billing-service"
)

TOTAL_TESTS=0
TOTAL_PASSED=0
TOTAL_FAILED=0

for SERVICE in "${SERVICES[@]}"
do
    echo ""
    echo "======================================"
    echo "Testing: $SERVICE"
    echo "======================================"
    
    if mvn test -pl $SERVICE -q; then
        echo "✅ $SERVICE tests PASSED"
    else
        echo "❌ $SERVICE tests FAILED"
        ((TOTAL_FAILED++))
    fi
done

echo ""
echo "======================================"
echo "Test Summary"
echo "======================================"
echo "Services tested: ${#SERVICES[@]}"
echo ""
echo "For detailed results, check:"
echo "  - target/surefire-reports/"
echo ""
echo "To generate coverage report:"
echo "  mvn test jacoco:report"
echo ""

