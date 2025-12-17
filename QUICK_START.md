# EcoScooter - Quick Start Guide

## 🚀 Быстрый старт за 5 минут

### Вариант 1: Локальный запуск с Docker

```bash
# 1. Запустить инфраструктуру (PostgreSQL, Redis, Kafka)
docker-compose -f docker-compose-infra.yml up -d

# 2. Собрать проект
mvn clean package -DskipTests

# 3. Запустить сервисы (по очереди в отдельных терминалах)
cd infra-discovery && mvn spring-boot:run     # Терминал 1
cd infra-gateway && mvn spring-boot:run       # Терминал 2  
cd auth-service && mvn spring-boot:run        # Терминал 3
cd scooter-service && mvn spring-boot:run     # Терминал 4
cd rental-service && mvn spring-boot:run      # Терминал 5
cd billing-service && mvn spring-boot:run     # Терминал 6

# 4. Проверить Eureka Dashboard
open http://localhost:8761
```

### Вариант 2: Kubernetes/Minikube (рекомендуется)

```bash
# 1. Запустить Minikube
minikube start --cpus=4 --memory=8192

# 2. Собрать Docker образы
eval $(minikube docker-env)
./build-all.sh

# 3. Развернуть все сервисы
./deploy-k8s.sh

# 4. Проверить статус
kubectl get pods

# 5. Получить доступ к API Gateway
kubectl port-forward svc/infra-gateway 8080:8080

# 6. Получить доступ к Grafana
kubectl port-forward svc/grafana 3000:3000
```

## 📡 Тестирование API

### 1. Получить JWT токен

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "user1", "password": "password"}' | jq

# Сохранить токен
export TOKEN="eyJhbGciOiJIUzI1NiJ9..."
```

### 2. Получить список самокатов

```bash
curl http://localhost:8080/scooters \
  -H "Authorization: Bearer $TOKEN" | jq
```

### 3. Начать аренду

```bash
curl -X POST http://localhost:8080/rentals/start \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"scooterId": 1, "userId": "user1"}' | jq
```

### 4. Завершить аренду

```bash
curl -X POST http://localhost:8080/rentals/1/end \
  -H "Authorization: Bearer $TOKEN" | jq
```

### 5. Проверить платежи

```bash
curl http://localhost:8080/billing/payments/user/user1 \
  -H "Authorization: Bearer $TOKEN" | jq
```

## 🔍 Мониторинг

### Доступ к UI компонентам

```bash
# Eureka Dashboard
open http://localhost:8761

# Grafana (admin/admin)
kubectl port-forward svc/grafana 3000:3000
open http://localhost:3000

# Jaeger UI
kubectl port-forward svc/jaeger 16686:16686
open http://localhost:16686

# Prometheus
kubectl port-forward svc/prometheus 9090:9090
open http://localhost:9090

# Graylog (admin/admin)
kubectl port-forward svc/graylog 9000:9000
open http://localhost:9000
```

## 📊 Health Checks

```bash
# Проверить здоровье всех сервисов
for port in 8761 8080 8081 8082 8083 8084; do
  echo "Port $port:"
  curl -s http://localhost:$port/actuator/health | jq
done
```

## 🧪 Запуск тестов

```bash
# Все тесты
mvn test

# Только Scooter Service
mvn test -pl scooter-service

# С coverage
mvn test jacoco:report
open scooter-service/target/site/jacoco/index.html
```

## 🐛 Troubleshooting

### Сервис не запускается
```bash
# Проверить логи
kubectl logs -l app=rental-service

# Проверить events
kubectl get events --sort-by='.lastTimestamp'

# Описание pod
kubectl describe pod rental-service-xxx
```

### База данных недоступна
```bash
# Проверить PostgreSQL
kubectl exec -it postgresql-0 -- psql -U postgres -l

# Пересоздать базы
kubectl delete pod postgresql-0
```

### Kafka не работает
```bash
# Проверить Kafka
kubectl logs -l app=kafka

# Список топиков
kubectl exec kafka-0 -- kafka-topics --list --bootstrap-server localhost:9092
```

## 🧹 Очистка

```bash
# Удалить все из Kubernetes
./cleanup-k8s.sh

# Остановить Minikube
minikube stop

# Удалить Minikube
minikube delete
```

## 📚 Дополнительные ресурсы

- [README.md](README.md) - Полная документация
- [SETUP.md](SETUP.md) - Детальное руководство по установке
- [ARCHITECTURE.md](ARCHITECTURE.md) - Описание архитектуры
- [PROJECT_STRUCTURE.txt](PROJECT_STRUCTURE.txt) - Структура проекта

## 💡 Полезные команды

```bash
# Просмотр всех pods
kubectl get pods -o wide

# Просмотр всех services
kubectl get svc

# Логи конкретного pod
kubectl logs -f rental-service-xxx

# Exec в pod
kubectl exec -it rental-service-xxx -- bash

# Port forward для любого сервиса
kubectl port-forward svc/<service-name> <local-port>:<service-port>

# Просмотр метрик HPA
kubectl get hpa

# Масштабирование
kubectl scale deployment rental-service --replicas=3

# Обновление образа
kubectl set image deployment/rental-service rental-service=ecoscooter/rental-service:2.0.0
```

## ⚡ Performance Tips

1. **Для разработки**: Запускайте только нужные сервисы локально
2. **Для тестирования**: Используйте Minikube с достаточными ресурсами (4 CPU, 8GB RAM)
3. **Для production**: Настройте автоскейлинг, мониторинг и алерты

## 🎯 Следующие шаги

1. ✅ Запустить систему
2. ✅ Протестировать API
3. ✅ Посмотреть метрики в Grafana
4. ✅ Проверить трассировку в Jaeger
5. ✅ Изучить логи в Graylog
6. 📝 Создать свои сервисы
7. 📝 Настроить CI/CD
8. 📝 Добавить интеграционные тесты

---

**Успешной разработки!** 🚀

