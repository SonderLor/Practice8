#!/bin/bash

# Wrapper script to run tests with correct JAVA_HOME

# Set JAVA_HOME to Java 21
export JAVA_HOME=$(/usr/libexec/java_home -v 21)

echo "======================================"
echo "Running EcoScooter Tests"
echo "======================================"
echo "Java version:"
java -version
echo ""
echo "======================================"

# Run tests
if [ "$1" == "" ]; then
    # Run all tests
    mvn clean test
elif [ "$1" == "-s" ] || [ "$1" == "--service" ]; then
    # Run tests for specific service
    if [ "$2" == "" ]; then
        echo "Usage: ./test.sh -s <service-name>"
        echo "Example: ./test.sh -s auth-service"
        exit 1
    fi
    mvn clean test -pl "$2"
elif [ "$1" == "-f" ] || [ "$1" == "--fast" ]; then
    # Run tests without clean
    mvn test
elif [ "$1" == "-c" ] || [ "$1" == "--coverage" ]; then
    # Run tests with coverage
    mvn clean test jacoco:report
    echo ""
    echo "Coverage reports generated in:"
    find . -name "index.html" -path "*/site/jacoco/*" | while read file; do
        echo "  - $file"
    done
else
    echo "Usage:"
    echo "  ./test.sh              - Run all tests"
    echo "  ./test.sh -s <service> - Run tests for specific service"
    echo "  ./test.sh -f           - Fast (skip clean)"
    echo "  ./test.sh -c           - Run with coverage report"
    exit 1
fi

EXIT_CODE=$?

echo ""
if [ $EXIT_CODE -eq 0 ]; then
    echo "✅ All tests passed!"
else
    echo "❌ Some tests failed. Check output above."
fi

exit $EXIT_CODE

