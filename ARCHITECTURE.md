# EcoScooter - Архитектура системы

## Общая архитектура

```
┌─────────────────────────────────────────────────────────────────┐
│                         API Gateway (8080)                       │
│                    (JWT Authentication Filter)                   │
└──────────────┬──────────────────────────────────┬────────────────┘
               │                                  │
       ┌───────▼────────┐                ┌───────▼────────┐
       │  Auth Service  │                │ Other Services  │
       │     (8081)     │                │                 │
       │   + Redis      │                └─────────────────┘
       └────────────────┘
                                                    
┌──────────────────────────────────────────────────────────────────┐
│                    Service Discovery (Eureka)                     │
│                           (8761)                                  │
└──────────────────────────────────────────────────────────────────┘

┌────────────────┐    ┌────────────────┐    ┌────────────────┐
│ Scooter Service│    │ Rental Service │    │Billing Service │
│     (8082)     │◄───┤    (8083)      │    │    (8084)      │
│  PostgreSQL    │    │  PostgreSQL    │    │  PostgreSQL    │
└────────────────┘    └───────┬────────┘    └────────▲───────┘
      CRUD API           Feign│                      │
                               │                      │ Kafka
                               │                      │ Consumer
                               ▼                      │
                         ┌─────────────────────────────┘
                         │    Apache Kafka
                         │  (rental-events)
                         └─────────────────────

┌──────────────────────────────────────────────────────────────────┐
│                     Observability Stack                           │
├──────────────┬──────────────┬──────────────┬────────────────────┤
│   Jaeger     │  Prometheus  │   Grafana    │     Graylog        │
│  (Tracing)   │  (Metrics)   │ (Dashboards) │     (Logs)         │
│    :16686    │    :9090     │    :3000     │      :9000         │
└──────────────┴──────────────┴──────────────┴────────────────────┘
```

## Компоненты системы

### 1. Инфраструктурные сервисы

#### Eureka Discovery Server (8761)
- **Назначение**: Service Discovery
- **Функции**:
  - Регистрация всех микросервисов
  - Health checking
  - Load balancing metadata
- **Технологии**: Spring Cloud Netflix Eureka

#### Config Server (8888)
- **Назначение**: Централизованное управление конфигурацией
- **Функции**:
  - Хранение конфигураций (Native/Git)
  - Поддержка профилей
  - Динамическое обновление конфигураций
- **Технологии**: Spring Cloud Config

#### API Gateway (8080)
- **Назначение**: Единая точка входа
- **Функции**:
  - Маршрутизация запросов
  - JWT аутентификация
  - Rate limiting (опционально)
  - Request/Response logging
- **Технологии**: Spring Cloud Gateway
- **Роутинг**:
  - `/auth/**` → auth-service
  - `/scooters/**` → scooter-service
  - `/rentals/**` → rental-service
  - `/billing/**` → billing-service

### 2. Бизнес-сервисы

#### Auth Service (8081)
- **Назначение**: Аутентификация и авторизация
- **База данных**: Redis
- **Функции**:
  - Выдача JWT токенов
  - Хранение сессий в Redis
  - Валидация учетных данных
- **API Endpoints**:
  - `POST /auth/login` - Вход
  - `POST /auth/logout` - Выход
  - `GET /auth/health` - Health check

#### Scooter Service (8082)
- **Назначение**: Управление парком самокатов
- **База данных**: PostgreSQL (scooter_db)
- **Entities**:
  ```java
  Scooter {
    Long id
    String model
    Integer batteryLevel
    ScooterStatus status // AVAILABLE, RENTED, MAINTENANCE
  }
  ```
- **API Endpoints**:
  - `GET /scooters` - Все самокаты
  - `GET /scooters/{id}` - Самокат по ID
  - `GET /scooters/available` - Доступные самокаты
  - `PUT /scooters/{id}/status` - Обновить статус

#### Rental Service (8083)
- **Назначение**: Управление арендой
- **База данных**: PostgreSQL (rental_db)
- **Интеграции**:
  - **Синхронная**: FeignClient → Scooter Service
  - **Асинхронная**: Kafka Producer → rental-events topic
- **Entities**:
  ```java
  Rental {
    Long id
    Long scooterId
    String userId
    LocalDateTime startTime
    LocalDateTime endTime
    RentalStatus status // ACTIVE, COMPLETED, CANCELLED
  }
  ```
- **Business Logic Flow**:
  1. Проверка доступности самоката (Feign)
  2. Обновление статуса самоката на RENTED (Feign)
  3. Создание записи аренды
  4. Отправка события RentalStartedEvent в Kafka
- **API Endpoints**:
  - `POST /rentals/start` - Начать аренду
  - `POST /rentals/{id}/end` - Завершить аренду
  - `GET /rentals/user/{userId}` - Активные аренды пользователя

#### Billing Service (8084)
- **Назначение**: Обработка платежей
- **База данных**: PostgreSQL (billing_db)
- **Интеграции**:
  - **Kafka Consumer**: Слушает rental-events topic
- **Entities**:
  ```java
  Payment {
    Long id
    Long rentalId
    Long scooterId
    String userId
    BigDecimal amount
    LocalDateTime paymentTime
    PaymentStatus status // PENDING, COMPLETED, FAILED
  }
  ```
- **Business Logic**:
  - Получение события RentalStartedEvent
  - Расчет стоимости
  - Создание платежа
- **API Endpoints**:
  - `GET /billing/payments` - Все платежи
  - `GET /billing/payments/user/{userId}` - Платежи пользователя

## Паттерны и практики

### 1. Communication Patterns

#### Синхронная коммуникация (Feign)
```
Rental Service ──HTTP──> Scooter Service
                         (GET /scooters/{id})
                         (PUT /scooters/{id}/status)
```

#### Асинхронная коммуникация (Kafka)
```
Rental Service ──Kafka──> Billing Service
               (RentalStartedEvent)
               {
                 rentalId: Long
                 scooterId: Long
                 userId: String
                 startTime: LocalDateTime
               }
```

### 2. Resilience Patterns

#### Circuit Breaker
- Применяется к Feign Client
- Fallback механизмы при сбое

#### Retry
- Автоматические повторные попытки
- Exponential backoff

#### Timeout
- Request timeout: 5000ms
- Connection timeout: 5000ms

### 3. Data Management Patterns

#### Database per Service
- Каждый сервис имеет свою БД
- Независимое масштабирование
- Изоляция данных

#### Event Sourcing (частично)
- События в Kafka как источник истины
- Возможность replay событий

### 4. Security Patterns

#### JWT Authentication
```
Client → API Gateway → Service
  |         |
  Token     Validate + Forward
            (X-User-Id header)
```

#### Token Storage
- JWT токены в Redis
- TTL = 1 час
- Возможность инвалидации

## Observability

### 1. Distributed Tracing (Jaeger)
- Trace ID пробрасывается через все сервисы
- OpenTelemetry для отправки спанов
- Визуализация полного flow запроса

### 2. Metrics (Prometheus + Grafana)
**Метрики каждого сервиса**:
- JVM метрики (memory, GC, threads)
- HTTP метрики (request rate, latency, errors)
- Database метрики (connection pool, query time)
- Custom business метрики

**Дашборды Grafana**:
- System Overview
- Service Health
- Database Performance
- Kafka Lag

### 3. Logging (Graylog)
**Структура логов**:
```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "level": "INFO",
  "application": "rental-service",
  "message": "Rental started",
  "traceId": "abc123",
  "spanId": "def456",
  "userId": "user1",
  "rentalId": 42
}
```

**MDC Fields**:
- `traceId`
- `spanId`
- `userId`
- Custom fields

## Scalability

### Horizontal Scaling
- HPA на основе CPU/Memory
- Min replicas: 2
- Max replicas: 10

### Load Balancing
- Client-side (Ribbon/Spring Cloud LoadBalancer)
- Server-side (Kubernetes Service)

### Caching
- Redis для JWT токенов
- Потенциально: кэш для frequently accessed data

## Deployment Strategy

### Rolling Update
```yaml
strategy:
  type: RollingUpdate
  rollingUpdate:
    maxSurge: 1
    maxUnavailable: 0
```

### Health Checks
- **Liveness Probe**: Проверка жизнеспособности
- **Readiness Probe**: Готовность принимать трафик
- **Startup Probe**: Для медленно стартующих приложений

## Performance Considerations

### Database
- Connection pooling (HikariCP)
- Indexes на frequently queried columns
- Read replicas для read-heavy операций

### Kafka
- Partitioning для параллельной обработки
- Consumer groups для load distribution
- Compression для уменьшения network overhead

### JVM Tuning
```bash
-XX:+UseContainerSupport
-XX:MaxRAMPercentage=75.0
-XX:+ExitOnOutOfMemoryError
```

## Future Enhancements

1. **API Gateway**:
   - Rate limiting
   - Request validation
   - API versioning

2. **Services**:
   - CQRS pattern
   - Event Sourcing полностью
   - GraphQL API

3. **Security**:
   - OAuth2/OIDC
   - mTLS между сервисами
   - Secret management (Vault)

4. **Infrastructure**:
   - Service Mesh (Istio)
   - GitOps (ArgoCD)
   - Chaos Engineering (Chaos Monkey)

