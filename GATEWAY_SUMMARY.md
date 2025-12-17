# API Gateway - Краткая сводка

## ✅ Что добавлено

### 1. Rate Limiting

**Зависимость**:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis-reactive</artifactId>
</dependency>
```

**Конфигурация** (`RateLimiterConfig.java`):
- IP-based rate limiting (по умолчанию)
- Альтернативы: User-based, API Key-based

**Лимиты по сервисам**:
- Auth Service: 10 req/sec (burst: 20)
- Scooter Service: 50 req/sec (burst: 100)
- Rental Service: 30 req/sec (burst: 60)
- Billing Service: 20 req/sec (burst: 40)

### 2. Обновленная конфигурация

**application.yaml** теперь включает для каждого route:
```yaml
filters:
  - name: JwtAuthenticationFilter       # JWT проверка
  - name: RequestRateLimiter            # Rate limiting
    args:
      redis-rate-limiter.replenishRate: 50
      redis-rate-limiter.burstCapacity: 100
      redis-rate-limiter.requestedTokens: 1
```

## 🔄 Как это работает

### Цепочка обработки запроса

```
Client Request
    ↓
API Gateway (port 8080)
    ↓
[1] RoutePredicateHandlerMapping
    └─ Находит маршрут по Path
    ↓
[2] JwtAuthenticationFilter
    └─ Проверяет JWT токен
    ↓
[3] RequestRateLimiter
    └─ Проверяет лимит запросов
    ↓
[4] LoadBalancerClientFilter
    └─ Разрешает lb://service через Eureka
    ↓
[5] NettyRoutingFilter
    └─ Отправляет запрос в сервис
    ↓
Target Microservice
```

## 📋 Компоненты Gateway

| Компонент | Файл | Назначение |
|-----------|------|------------|
| **Main App** | `GatewayApplication.java` | Entry point, @EnableDiscoveryClient |
| **JWT Filter** | `JwtAuthenticationFilter.java` | Проверка JWT токенов |
| **Rate Limiter** | `RateLimiterConfig.java` | Конфигурация лимитов |
| **Routes** | `application.yaml` | Декларативная маршрутизация |

## 🎯 Почему нет кода маршрутизации?

**Spring Cloud Gateway использует декларативную конфигурацию!**

Вместо написания Java кода:
```java
// ❌ Не нужно!
@Bean
public RouteLocator routes(RouteLocatorBuilder builder) {
    return builder.routes()
        .route("scooter", r -> r.path("/scooters/**")
            .uri("lb://scooter-service"))
        .build();
}
```

Просто пишем YAML:
```yaml
# ✅ Проще и понятнее!
spring:
  cloud:
    gateway:
      routes:
        - id: scooter-service
          uri: lb://scooter-service
          predicates:
            - Path=/scooters/**
```

**Spring Cloud Gateway автоматически**:
1. Читает конфигурацию из YAML
2. Создает Route объекты
3. Регистрирует Predicates и Filters
4. Настраивает маршрутизацию

## 🧪 Тестирование

### Проверка Rate Limiting

```bash
# Автоматический тест
./test-rate-limit.sh

# Ручной тест
for i in {1..120}; do
    curl -w "%{http_code}\n" http://localhost:8080/scooters/available
done

# Проверка Redis
redis-cli KEYS "request_rate_limiter*"
```

### Проверка JWT

```bash
# Без токена (должна быть ошибка 401)
curl http://localhost:8080/scooters/1

# С токеном
TOKEN=$(curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"password"}' | jq -r '.token')

curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/scooters/1
```

## 📊 Мониторинг

### Метрики Gateway

```bash
# Health check
curl http://localhost:8080/actuator/health

# Metrics
curl http://localhost:8080/actuator/metrics

# Routes
curl http://localhost:8080/actuator/gateway/routes
```

### Prometheus метрики

Gateway экспонирует метрики:
- `gateway.requests` - количество запросов
- `spring.cloud.gateway.requests` - детальная статистика
- `http.server.requests` - HTTP метрики

## 🔍 Внутреннее устройство

### Где живет код маршрутизации?

**В JAR файлах Spring Cloud Gateway!**

Путь: `~/.m2/repository/org/springframework/cloud/spring-cloud-gateway-server/`

Ключевые классы:
- `RouteDefinitionRouteLocator` - читает YAML
- `RoutePredicateHandlerMapping` - находит route
- `FilteringWebHandler` - выполняет фильтры
- `LoadBalancerClientFilter` - интеграция с Eureka
- `NettyRoutingFilter` - HTTP клиент

### Можно ли посмотреть код?

**Да!** В IDE:
1. Открой `pom.xml`
2. Maven → Dependencies → spring-cloud-gateway-server
3. Найди класс `RouteDefinitionRouteLocator`
4. Ctrl+Click → откроется source code из JAR

## 🎨 Кастомизация

### Добавить свой фильтр

```java
@Component
public class MyCustomFilter 
    extends AbstractGatewayFilterFactory<MyCustomFilter.Config> {
    
    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            // Ваша логика
            return chain.filter(exchange);
        };
    }
    
    public static class Config {
        // Параметры конфигурации
    }
}
```

Использование в YAML:
```yaml
filters:
  - name: MyCustomFilter
    args:
      param1: value1
```

### Изменить KeyResolver для Rate Limiting

В `RateLimiterConfig.java` раскомментируйте:
- `userKeyResolver()` - лимит по пользователю
- `apiKeyResolver()` - лимит по API ключу

## 📚 Дополнительная информация

- [GATEWAY_EXPLAINED.md](GATEWAY_EXPLAINED.md) - Подробное объяснение с диаграммами
- [Official Docs](https://docs.spring.io/spring-cloud-gateway/docs/current/reference/html/)
- [Rate Limiting](https://cloud.spring.io/spring-cloud-gateway/reference/html/#the-requestratelimiter-gatewayfilter-factory)

---

**API Gateway готов к production с JWT аутентификацией и Rate Limiting!** 🚀

