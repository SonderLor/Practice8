# EcoScooter - Микросервисная система аренды самокатов

## 📋 Описание

Система EcoScooter представляет собой полноценную микросервисную архитектуру для управления арендой самокатов, построенную с использованием современных технологий Java и Spring Cloud.

## 🏗 Архитектура

### Инфраструктурные сервисы:
- **infra-discovery** (8761) - Eureka Server для Service Discovery
- **infra-config** (8888) - Config Server для централизованной конфигурации
- **infra-gateway** (8080) - API Gateway с JWT аутентификацией

### Бизнес-сервисы:
- **auth-service** (8081) - Сервис аутентификации с JWT и Redis
- **scooter-service** (8082) - Управление парком самокатов
- **rental-service** (8083) - Управление арендой (Feign + Kafka)
- **billing-service** (8084) - Биллинг и платежи (Kafka Consumer)

### Инфраструктура:
- **PostgreSQL** - Отдельная БД для каждого сервиса
- **Redis** - Хранение JWT токенов
- **Apache Kafka** - Асинхронный обмен сообщениями
- **Jaeger** - Distributed Tracing
- **Prometheus** - Сбор метрик
- **Grafana** - Визуализация метрик
- **Graylog** - Централизованное логирование

## 🛠 Технологический стек

- **Java**: 21
- **Spring Boot**: 3.3.5
- **Spring Cloud**: 2023.0.3
- **Build Tool**: Maven
- **Container**: Docker
- **Orchestration**: Kubernetes (Minikube)
- **Package Manager**: Helm

## 📦 Структура проекта

```
ecoscooter/
├── pom.xml                          # Root POM
├── Dockerfile                       # Multi-stage Dockerfile
├── .dockerignore
│
├── infra-discovery/                 # Eureka Server
├── infra-config/                    # Config Server
├── infra-gateway/                   # API Gateway
├── auth-service/                    # Auth Service
├── scooter-service/                 # Scooter Service
├── rental-service/                  # Rental Service
├── billing-service/                 # Billing Service
│
└── k8s/
    ├── helm/
    │   └── microservice/            # Generic Helm Chart
    │       ├── Chart.yaml
    │       ├── values.yaml
    │       └── templates/
    │           ├── deployment.yaml
    │           ├── service.yaml
    │           ├── hpa.yaml
    │           └── serviceaccount.yaml
    │
    └── stateful/                    # Stateful Services
        ├── postgresql.yaml
        ├── redis.yaml
        ├── kafka-zookeeper.yaml
        ├── jaeger.yaml
        ├── prometheus.yaml
        ├── grafana.yaml
        └── graylog.yaml
```

## 🚀 Быстрый старт

### Предварительные требования

```bash
# Java 21
java -version

# Maven 3.8+
mvn -version

# Docker
docker --version

# Kubernetes (Minikube)
minikube version

# Helm 3
helm version
```

### 1. Сборка проекта

```bash
# Сборка всех модулей
mvn clean package

# Сборка конкретного сервиса
mvn clean package -pl scooter-service -am
```

### 2. Запуск тестов

```bash
# Запуск всех тестов
mvn test

# Тесты для конкретного сервиса
mvn test -pl scooter-service
```

### 3. Локальный запуск

```bash
# Запустить в следующем порядке:
cd infra-discovery && mvn spring-boot:run
cd infra-config && mvn spring-boot:run
cd infra-gateway && mvn spring-boot:run
cd auth-service && mvn spring-boot:run
cd scooter-service && mvn spring-boot:run
cd rental-service && mvn spring-boot:run
cd billing-service && mvn spring-boot:run
```

### 4. Docker Build

```bash
# Build образа для каждого сервиса
docker build --build-arg SERVICE_NAME=infra-discovery -t ecoscooter/infra-discovery:1.0.0 .
docker build --build-arg SERVICE_NAME=infra-config -t ecoscooter/infra-config:1.0.0 .
docker build --build-arg SERVICE_NAME=infra-gateway -t ecoscooter/infra-gateway:1.0.0 .
docker build --build-arg SERVICE_NAME=auth-service -t ecoscooter/auth-service:1.0.0 .
docker build --build-arg SERVICE_NAME=scooter-service -t ecoscooter/scooter-service:1.0.0 .
docker build --build-arg SERVICE_NAME=rental-service -t ecoscooter/rental-service:1.0.0 .
docker build --build-arg SERVICE_NAME=billing-service -t ecoscooter/billing-service:1.0.0 .
```

### 5. Kubernetes/Minikube Deploy

#### Запуск Minikube

```bash
minikube start --cpus=4 --memory=8192
eval $(minikube docker-env)
```

#### Деплой Stateful сервисов

```bash
# PostgreSQL
kubectl apply -f k8s/stateful/postgresql.yaml

# Redis
kubectl apply -f k8s/stateful/redis.yaml

# Kafka & Zookeeper
kubectl apply -f k8s/stateful/kafka-zookeeper.yaml

# Observability Stack
kubectl apply -f k8s/stateful/jaeger.yaml
kubectl apply -f k8s/stateful/prometheus.yaml
kubectl apply -f k8s/stateful/grafana.yaml
kubectl apply -f k8s/stateful/graylog.yaml

# Проверка статуса
kubectl get pods
kubectl get pvc
```

#### Деплой Microservices через Helm

```bash
# Eureka Discovery
helm install infra-discovery ./k8s/helm/microservice \
  --set service.name=infra-discovery \
  --set service.port=8761 \
  --set image.repository=ecoscooter/infra-discovery \
  --set image.tag=1.0.0

# Config Server
helm install infra-config ./k8s/helm/microservice \
  --set service.name=infra-config \
  --set service.port=8888 \
  --set image.repository=ecoscooter/infra-config \
  --set image.tag=1.0.0

# API Gateway
helm install infra-gateway ./k8s/helm/microservice \
  --set service.name=infra-gateway \
  --set service.port=8080 \
  --set image.repository=ecoscooter/infra-gateway \
  --set image.tag=1.0.0

# Auth Service
helm install auth-service ./k8s/helm/microservice \
  --set service.name=auth-service \
  --set service.port=8081 \
  --set image.repository=ecoscooter/auth-service \
  --set image.tag=1.0.0

# Scooter Service
helm install scooter-service ./k8s/helm/microservice \
  --set service.name=scooter-service \
  --set service.port=8082 \
  --set image.repository=ecoscooter/scooter-service \
  --set image.tag=1.0.0

# Rental Service
helm install rental-service ./k8s/helm/microservice \
  --set service.name=rental-service \
  --set service.port=8083 \
  --set image.repository=ecoscooter/rental-service \
  --set image.tag=1.0.0

# Billing Service
helm install billing-service ./k8s/helm/microservice \
  --set service.name=billing-service \
  --set service.port=8084 \
  --set image.repository=ecoscooter/billing-service \
  --set image.tag=1.0.0
```

## 🔍 Мониторинг и Observability

### Доступ к UI

```bash
# Eureka Dashboard
kubectl port-forward svc/infra-discovery 8761:8761
# http://localhost:8761

# API Gateway Routes
curl http://localhost:8080/actuator/gateway/routes | jq

# Grafana
kubectl port-forward svc/grafana 3000:3000
# http://localhost:3000 (admin/admin)

# Jaeger UI
kubectl port-forward svc/jaeger 16686:16686
# http://localhost:16686

# Prometheus
kubectl port-forward svc/prometheus 9090:9090
# http://localhost:9090

# Graylog
kubectl port-forward svc/graylog 9000:9000
# http://localhost:9000 (admin/admin)
```

### Тестирование Rate Limiting

```bash
# Автоматический тест
./test-rate-limit.sh

# Проверка Redis
redis-cli KEYS "request_rate_limiter*"
```

## 📡 API Endpoints

### Auth Service
```bash
# Login
POST http://localhost:8080/auth/login
Content-Type: application/json

{
  "username": "user1",
  "password": "password"
}
```

### Scooter Service
```bash
# Get all scooters
GET http://localhost:8080/scooters

# Get scooter by ID
GET http://localhost:8080/scooters/{id}

# Update scooter status
PUT http://localhost:8080/scooters/{id}/status
Authorization: Bearer {token}
```

### Rental Service
```bash
# Start rental
POST http://localhost:8080/rentals/start
Authorization: Bearer {token}
Content-Type: application/json

{
  "scooterId": 1,
  "userId": "user1"
}

# End rental
POST http://localhost:8080/rentals/{id}/end
Authorization: Bearer {token}
```

### Billing Service
```bash
# Get user payments
GET http://localhost:8080/billing/payments/user/{userId}
Authorization: Bearer {token}
```

## 🧪 Тестирование

```bash
# Unit tests
mvn test

# Integration tests
mvn verify

# Specific service tests
mvn test -pl scooter-service
```

## 📊 Метрики и Healthchecks

Все сервисы экспонируют Actuator endpoints:

```bash
# Health
GET http://localhost:8080/actuator/health

# Metrics (Prometheus format)
GET http://localhost:8080/actuator/prometheus

# Info
GET http://localhost:8080/actuator/info
```

## 🔐 Security

- JWT токены для аутентификации
- Токены хранятся в Redis
- API Gateway валидирует токены
- Все межсервисные коммуникации через Service Discovery

## 📝 Логирование

- Централизованное логирование через Graylog
- GELF UDP appender на порту 12201
- MDC поля для трассировки
- Структурированные логи в JSON

## 🔄 CI/CD

Для автоматизации деплоя можно использовать:
- GitLab CI/CD
- GitHub Actions
- Jenkins
- ArgoCD

## 🤝 Contributing

1. Fork the repository
2. Create feature branch
3. Commit changes
4. Push to branch
5. Create Pull Request

## 📄 License

MIT License

## 👥 Authors

EcoScooter Development Team

## 📞 Support

Для вопросов и поддержки создавайте Issues в репозитории.

