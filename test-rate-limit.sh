#!/bin/bash

# Script to test Rate Limiting in API Gateway

echo "======================================"
echo "Testing Rate Limiting"
echo "======================================"
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

GATEWAY_URL="http://localhost:8080"
ENDPOINT="/scooters/available"
TOTAL_REQUESTS=120
SUCCESS_COUNT=0
RATE_LIMITED_COUNT=0

echo "Target: ${GATEWAY_URL}${ENDPOINT}"
echo "Sending ${TOTAL_REQUESTS} requests..."
echo ""

for i in $(seq 1 $TOTAL_REQUESTS); do
    # Send request and capture HTTP status code
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" "${GATEWAY_URL}${ENDPOINT}" 2>/dev/null)
    
    if [ "$HTTP_CODE" -eq 200 ]; then
        ((SUCCESS_COUNT++))
        echo -ne "${GREEN}✓${NC}"
    elif [ "$HTTP_CODE" -eq 429 ]; then
        ((RATE_LIMITED_COUNT++))
        echo -ne "${RED}✗${NC}"
    else
        echo -ne "${YELLOW}?${NC}"
    fi
    
    # New line every 50 requests
    if [ $((i % 50)) -eq 0 ]; then
        echo " (${i}/${TOTAL_REQUESTS})"
    fi
done

echo ""
echo ""
echo "======================================"
echo "Results:"
echo "======================================"
echo -e "${GREEN}Success (200 OK):${NC}         ${SUCCESS_COUNT}"
echo -e "${RED}Rate Limited (429):${NC}       ${RATE_LIMITED_COUNT}"
echo "Other:                    $((TOTAL_REQUESTS - SUCCESS_COUNT - RATE_LIMITED_COUNT))"
echo ""
echo "Rate Limit Configuration:"
echo "  - replenishRate: 50 req/sec"
echo "  - burstCapacity: 100 requests"
echo ""

if [ $RATE_LIMITED_COUNT -gt 0 ]; then
    echo -e "${GREEN}✅ Rate Limiting is WORKING!${NC}"
else
    echo -e "${YELLOW}⚠️  No rate limiting detected. Make sure Redis is running.${NC}"
fi

echo ""
echo "To check Redis:"
echo "  redis-cli"
echo "  > KEYS request_rate_limiter*"

