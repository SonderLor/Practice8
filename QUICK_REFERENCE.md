# EcoScooter - Быстрая справка

## 🚀 Запуск проекта

### Локально
```bash
# 1. Установить JAVA_HOME (уже сделано)
echo $JAVA_HOME  # Должно показать Java 21

# 2. Запустить тесты
./test.sh

# 3. Запустить сервисы (по порядку)
cd infra-discovery && mvn spring-boot:run   # 8761
cd infra-gateway && mvn spring-boot:run     # 8080
cd auth-service && mvn spring-boot:run      # 8081
cd scooter-service && mvn spring-boot:run   # 8082
```

### Kubernetes
```bash
minikube start --cpus=4 --memory=8192
eval $(minikube docker-env)
./build-all.sh
./deploy-k8s.sh
```

## 📡 API Примеры

### 1. Логин
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"password"}' | jq

# Сохранить токен
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"password"}' | jq -r '.token')
```

### 2. Получить самокаты
```bash
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/scooters | jq
```

### 3. Начать аренду
```bash
curl -X POST http://localhost:8080/rentals/start \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"scooterId":1,"userId":"user1"}' | jq
```

## 🔍 Мониторинг

| Компонент | URL | Credentials |
|-----------|-----|-------------|
| Eureka | http://localhost:8761 | - |
| Gateway Actuator | http://localhost:8080/actuator | - |
| Grafana | http://localhost:3000 | admin/admin |
| Jaeger | http://localhost:16686 | - |
| Prometheus | http://localhost:9090 | - |
| Graylog | http://localhost:9000 | admin/admin |

## 🧪 Тестирование

```bash
# Все тесты
./test.sh

# Конкретный сервис
./test.sh -s scooter-service

# С coverage
./test.sh -c

# Rate limiting
./test-rate-limit.sh
```

## 📊 API Gateway

### Маршрутизация (YAML-based)
Файл: `infra-gateway/src/main/resources/application.yaml`

### Rate Limits
- auth-service: 10 req/sec (burst: 20)
- scooter-service: 50 req/sec (burst: 100)
- rental-service: 30 req/sec (burst: 60)
- billing-service: 20 req/sec (burst: 40)

### Фильтры
1. **JwtAuthenticationFilter** - JWT валидация
2. **RequestRateLimiter** - Rate limiting (Redis)

## 📚 Документация

| Файл | Описание |
|------|----------|
| `README.md` | Основная документация |
| `QUICK_START.md` | Быстрый старт |
| `ARCHITECTURE.md` | Архитектура системы |
| `TESTING.md` | Руководство по тестированию |
| `GATEWAY_EXPLAINED.md` | ⭐ Подробно о Gateway |
| `GATEWAY_FLOW.md` | Визуальный flow запроса |
| `GATEWAY_SUMMARY.md` | Краткая сводка по Gateway |

## 🔧 Порты

| Сервис | Порт | Описание |
|--------|------|----------|
| Eureka | 8761 | Service Discovery |
| Config | 8888 | Config Server |
| Gateway | 8080 | API Gateway |
| Auth | 8081 | JWT + Redis |
| Scooter | 8082 | CRUD самокатов |
| Rental | 8083 | Аренда (Feign + Kafka) |
| Billing | 8084 | Платежи (Kafka Consumer) |
| PostgreSQL | 5432 | Базы данных |
| Redis | 6379 | Токены + Rate Limiting |
| Kafka | 9092 | Брокер сообщений |
| Jaeger | 16686 | UI трассировки |
| Prometheus | 9090 | Метрики |
| Grafana | 3000 | Дашборды |
| Graylog | 9000 | Логи |

## 🛠 Troubleshooting

### Тесты не запускаются
```bash
# Проверить JAVA_HOME
echo $JAVA_HOME
java -version

# Должно быть Java 21
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
```

### Rate limiting не работает
```bash
# Проверить Redis
redis-cli ping  # Должно вернуть PONG

# Проверить ключи
redis-cli KEYS "request_rate_limiter*"
```

### Gateway возвращает 503
```bash
# Проверить Eureka
curl http://localhost:8761/eureka/apps | jq

# Все сервисы должны быть зарегистрированы
```

## 💡 Полезные команды

### Maven
```bash
mvn clean package              # Собрать
mvn test                        # Тесты
mvn spring-boot:run            # Запустить
mvn dependency:tree            # Зависимости
```

### Docker
```bash
docker ps                       # Запущенные контейнеры
docker logs <container>         # Логи
docker exec -it <container> sh  # Войти в контейнер
```

### Kubernetes
```bash
kubectl get pods               # Список подов
kubectl logs -f <pod>          # Логи
kubectl describe pod <pod>     # Детали
kubectl port-forward svc/<name> <port>:<port>  # Проброс порта
```

### Redis
```bash
redis-cli                      # Подключиться
KEYS *                         # Все ключи
GET <key>                      # Получить значение
FLUSHALL                       # Очистить все
```

## 📞 Контакты

При проблемах обратитесь к документации или создайте issue.

---

**Удачной разработки!** 🚀

