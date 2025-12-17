# Multi-stage Dockerfile for EcoScooter microservices
# Build stage
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

# Copy Maven wrapper and pom files
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY infra-discovery/pom.xml infra-discovery/
COPY infra-config/pom.xml infra-config/
COPY infra-gateway/pom.xml infra-gateway/
COPY auth-service/pom.xml auth-service/
COPY scooter-service/pom.xml scooter-service/
COPY rental-service/pom.xml rental-service/
COPY billing-service/pom.xml billing-service/

# Download dependencies
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY infra-discovery/src infra-discovery/src
COPY infra-config/src infra-config/src
COPY infra-gateway/src infra-gateway/src
COPY auth-service/src auth-service/src
COPY scooter-service/src scooter-service/src
COPY rental-service/src rental-service/src
COPY billing-service/src billing-service/src

# Build the application (skip tests for faster builds)
ARG SERVICE_NAME
RUN ./mvnw clean package -pl ${SERVICE_NAME} -am -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Install curl for health checks
RUN apk add --no-cache curl

# Create non-root user
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy the JAR file from builder stage
ARG SERVICE_NAME
ARG JAR_FILE=${SERVICE_NAME}/target/*.jar
COPY --from=builder /app/${JAR_FILE} app.jar

# Expose port (will be overridden by K8s)
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# JVM options for container environment
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]

