# EcoScooter - Руководство по настройке и развертыванию

## Предварительная настройка

### 1. Установка необходимых инструментов

#### macOS
```bash
# Homebrew
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"

# Java 21
brew install openjdk@21

# Maven
brew install maven

# Docker Desktop
brew install --cask docker

# Minikube
brew install minikube

# Kubectl
brew install kubectl

# Helm
brew install helm
```

#### Linux
```bash
# Java 21
sudo apt update
sudo apt install openjdk-21-jdk

# Maven
sudo apt install maven

# Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# Minikube
curl -LO https://storage.googleapis.com/minikube/releases/latest/minikube-linux-amd64
sudo install minikube-linux-amd64 /usr/local/bin/minikube

# Kubectl
curl -LO "https://dl.k8s.io/release/$(curl -L -s https://dl.k8s.io/release/stable.txt)/bin/linux/amd64/kubectl"
sudo install -o root -g root -m 0755 kubectl /usr/local/bin/kubectl

# Helm
curl https://raw.githubusercontent.com/helm/helm/main/scripts/get-helm-3 | bash
```

### 2. Настройка локального окружения

#### Настройка PostgreSQL (для локального запуска)
```bash
# Создание баз данных
psql -U postgres <<EOF
CREATE DATABASE scooter_db;
CREATE DATABASE rental_db;
CREATE DATABASE billing_db;
EOF
```

#### Настройка Redis (для локального запуска)
```bash
# macOS
brew install redis
brew services start redis

# Linux
sudo apt install redis-server
sudo systemctl start redis
```

#### Настройка Kafka (для локального запуска)
```bash
# Скачать Kafka
wget https://downloads.apache.org/kafka/3.6.1/kafka_2.13-3.6.1.tgz
tar -xzf kafka_2.13-3.6.1.tgz
cd kafka_2.13-3.6.1

# Запустить Zookeeper
bin/zookeeper-server-start.sh config/zookeeper.properties &

# Запустить Kafka
bin/kafka-server-start.sh config/server.properties &

# Создать топик
bin/kafka-topics.sh --create --topic rental-events --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
```

## Варианты развертывания

### Вариант 1: Локальный запуск (Development)

```bash
# 1. Сборка проекта
mvn clean package

# 2. Запуск сервисов (в отдельных терминалах)
# Терминал 1
cd infra-discovery && mvn spring-boot:run

# Терминал 2
cd infra-config && mvn spring-boot:run

# Терминал 3
cd infra-gateway && mvn spring-boot:run

# Терминал 4
cd auth-service && mvn spring-boot:run

# Терминал 5
cd scooter-service && mvn spring-boot:run

# Терминал 6
cd rental-service && mvn spring-boot:run

# Терминал 7
cd billing-service && mvn spring-boot:run
```

### Вариант 2: Docker Compose (Testing)

```bash
# Сборка всех образов
./build-all.sh

# Запуск через docker-compose
docker-compose up -d

# Просмотр логов
docker-compose logs -f

# Остановка
docker-compose down
```

### Вариант 3: Kubernetes/Minikube (Production-like)

```bash
# 1. Запуск Minikube
minikube start --cpus=4 --memory=8192

# 2. Сборка образов
./build-all.sh

# 3. Развертывание
./deploy-k8s.sh

# 4. Проверка статуса
kubectl get pods
kubectl get services

# 5. Доступ к сервисам
kubectl port-forward svc/infra-gateway 8080:8080
kubectl port-forward svc/grafana 3000:3000
kubectl port-forward svc/jaeger 16686:16686

# 6. Очистка (при необходимости)
./cleanup-k8s.sh
```

## Проверка работоспособности

### 1. Health Checks

```bash
# Eureka
curl http://localhost:8761/actuator/health

# API Gateway
curl http://localhost:8080/actuator/health

# Scooter Service
curl http://localhost:8082/actuator/health
```

### 2. Тестирование API

#### Получение JWT токена
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user1",
    "password": "password"
  }'

# Сохранить токен
export TOKEN="<your_token_here>"
```

#### Получение списка самокатов
```bash
curl http://localhost:8080/scooters \
  -H "Authorization: Bearer $TOKEN"
```

#### Начало аренды
```bash
curl -X POST http://localhost:8080/rentals/start \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "scooterId": 1,
    "userId": "user1"
  }'
```

### 3. Мониторинг

#### Grafana
```bash
# URL: http://localhost:3000
# Login: admin
# Password: admin

# Добавить дашборды:
# - Spring Boot 2.1 Statistics (ID: 11378)
# - JVM (Micrometer) (ID: 4701)
```

#### Jaeger
```bash
# URL: http://localhost:16686
# Выбрать сервис и посмотреть трассировку запросов
```

#### Prometheus
```bash
# URL: http://localhost:9090
# Проверить targets: http://localhost:9090/targets
```

#### Graylog
```bash
# URL: http://localhost:9000
# Login: admin
# Password: admin

# Настроить Input для GELF UDP на порту 12201
```

## Troubleshooting

### Проблема: Сервис не может подключиться к Eureka
```bash
# Проверить статус Eureka
kubectl logs -l app=infra-discovery

# Проверить переменные окружения
kubectl describe pod <pod-name>

# Перезапустить под
kubectl delete pod <pod-name>
```

### Проблема: Out of Memory в Minikube
```bash
# Увеличить память
minikube delete
minikube start --cpus=6 --memory=12288
```

### Проблема: Образы не найдены в Minikube
```bash
# Использовать Docker daemon Minikube
eval $(minikube docker-env)

# Пересобрать образы
./build-all.sh
```

### Проблема: Kafka не получает сообщения
```bash
# Проверить логи Kafka
kubectl logs -l app=kafka

# Проверить топики
kubectl exec -it kafka-0 -- kafka-topics --list --bootstrap-server localhost:9092

# Проверить consumer group
kubectl exec -it kafka-0 -- kafka-consumer-groups --bootstrap-server localhost:9092 --describe --group billing-service-group
```

## Best Practices

### Development
- Использовать Spring DevTools для hot reload
- Запускать только необходимые сервисы локально
- Использовать профили Spring (`dev`, `test`, `prod`)

### Testing
- Запускать unit тесты перед коммитом: `mvn test`
- Использовать Testcontainers для интеграционных тестов
- Проверять code coverage: `mvn jacoco:report`

### Production
- Настроить HPA для автоскейлинга
- Использовать ConfigMaps и Secrets
- Настроить Resource Limits/Requests
- Включить Health Checks и Readiness Probes
- Настроить централизованное логирование
- Использовать Ingress для внешнего доступа

## Дополнительные ресурсы

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Cloud Documentation](https://spring.io/projects/spring-cloud)
- [Kubernetes Documentation](https://kubernetes.io/docs/)
- [Helm Documentation](https://helm.sh/docs/)
- [Minikube Documentation](https://minikube.sigs.k8s.io/docs/)

