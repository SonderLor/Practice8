# Spring Cloud Gateway - Подробное объяснение работы

## 🎯 Как работает маршрутизация?

### 1. Магия Spring Cloud Gateway

**Spring Cloud Gateway** - это реактивный API Gateway, который автоматически читает конфигурацию из `application.yaml` и создает маршруты БЕЗ необходимости писать код!

### 2. Где происходит маршрутизация?

```
┌─────────────────────────────────────────────────────────────┐
│  application.yaml                                            │
│  (Декларативная конфигурация)                               │
└─────────────────┬───────────────────────────────────────────┘
                  │
                  │ Автоматически загружается Spring Boot
                  ▼
┌─────────────────────────────────────────────────────────────┐
│  Spring Cloud Gateway Auto-Configuration                     │
│  org.springframework.cloud.gateway.config                    │
│  - GatewayAutoConfiguration                                  │
│  - GatewayClassPathWarningAutoConfiguration                  │
│  - GatewayLoadBalancerClientAutoConfiguration                │
└─────────────────┬───────────────────────────────────────────┘
                  │
                  │ Создает бины
                  ▼
┌─────────────────────────────────────────────────────────────┐
│  RouteDefinitionLocator                                      │
│  ├─ Читает routes из application.yaml                       │
│  └─ Создает RouteDefinition объекты                         │
└─────────────────┬───────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────┐
│  RouteLocator                                                │
│  ├─ Преобразует RouteDefinition → Route                     │
│  └─ Route содержит:                                          │
│     - Predicates (условия)                                   │
│     - Filters (обработчики)                                  │
│     - URI (куда отправлять)                                  │
└─────────────────┬───────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────┐
│  DispatcherHandler (WebFlux)                                 │
│  ├─ Принимает HTTP запрос                                    │
│  ├─ Находит подходящий Route через RoutePredicateHandler    │
│  └─ Применяет Filters                                        │
└─────────────────┬───────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────┐
│  FilteringWebHandler                                         │
│  ├─ Global Filters (для всех маршрутов)                     │
│  ├─ Route Filters (для конкретного маршрута)                │
│  └─ Выполняет фильтры в цепочке                             │
└─────────────────┬───────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────┐
│  LoadBalancerClientFilter                                    │
│  ├─ Разрешает lb://service-name через Eureka                │
│  └─ Получает реальный IP:PORT сервиса                       │
└─────────────────┬───────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────┐
│  NettyRoutingFilter                                          │
│  └─ Отправляет запрос в целевой микросервис                 │
└─────────────────────────────────────────────────────────────┘
```

## 📝 Пример нашей конфигурации

### application.yaml

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: scooter-service              # Уникальный ID маршрута
          uri: lb://scooter-service        # Load Balanced через Eureka
          predicates:                       # Условия для применения маршрута
            - Path=/scooters/**            # Если путь начинается с /scooters/
          filters:                          # Обработчики для этого маршрута
            - name: JwtAuthenticationFilter
            - name: RequestRateLimiter
              args:
                redis-rate-limiter.replenishRate: 50
                redis-rate-limiter.burstCapacity: 100
```

### Что происходит под капотом?

#### 1. **Spring Boot видит `@EnableDiscoveryClient`**

```java
@SpringBootApplication
@EnableDiscoveryClient  // ← Активирует Eureka Client
public class GatewayApplication {
    // Никакого кода маршрутизации!
}
```

#### 2. **Auto-Configuration создает бины**

Spring Cloud Gateway автоматически создает:
- `RouteDefinitionLocator` - читает routes из YAML
- `RouteLocator` - создает Route объекты
- `RoutePredicateHandlerMapping` - сопоставляет запросы с маршрутами
- `FilteringWebHandler` - выполняет цепочку фильтров

#### 3. **Запрос проходит через цепочку**

```
HTTP Request: GET /scooters/1
     ↓
[1] DispatcherHandler принимает запрос
     ↓
[2] RoutePredicateHandlerMapping ищет подходящий Route
     - Проверяет: Path=/scooters/** ✓ (совпадает!)
     - Выбирает: scooter-service route
     ↓
[3] FilteringWebHandler применяет фильтры:
     ↓
[3.1] JwtAuthenticationFilter
     - Извлекает JWT токен
     - Проверяет валидность
     - Добавляет X-User-Id header
     ↓
[3.2] RequestRateLimiter
     - Проверяет лимит для IP
     - Если превышен → 429 Too Many Requests
     - Если OK → пропускает дальше
     ↓
[3.3] LoadBalancerClientFilter
     - Разрешает lb://scooter-service
     - Eureka: scooter-service → 192.168.1.10:8082
     ↓
[3.4] NettyRoutingFilter
     - Отправляет: GET http://192.168.1.10:8082/scooters/1
     ↓
Response ← Scooter Service
     ↓
HTTP Response → Client
```

## 🔧 Где "живет" код маршрутизации?

### В зависимостях Spring Cloud Gateway!

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-gateway</artifactId>
</dependency>
```

Этот стартер содержит:

1. **`org.springframework.cloud.gateway.route.RouteDefinitionRouteLocator`**
   ```java
   // Этот класс читает application.yaml и создает маршруты!
   public class RouteDefinitionRouteLocator implements RouteLocator {
       
       @Override
       public Flux<Route> getRoutes() {
           // Читает spring.cloud.gateway.routes из конфигурации
           return routeDefinitionLocator.getRouteDefinitions()
               .map(this::convertToRoute);  // Преобразует в Route
       }
   }
   ```

2. **`org.springframework.cloud.gateway.handler.RoutePredicateHandlerMapping`**
   ```java
   // Этот класс находит подходящий маршрут для запроса
   public class RoutePredicateHandlerMapping extends AbstractHandlerMapping {
       
       @Override
       protected Mono<Object> getHandlerInternal(ServerWebExchange exchange) {
           // Перебирает все маршруты
           return lookupRoute(exchange)  // Находит подходящий Route
               .map(r -> new FilteringWebHandler(r.getFilters()));
       }
   }
   ```

3. **`org.springframework.cloud.gateway.filter.FilteringWebHandler`**
   ```java
   // Этот класс выполняет цепочку фильтров
   public class FilteringWebHandler implements WebHandler {
       
       @Override
       public Mono<Void> handle(ServerWebExchange exchange) {
           Route route = exchange.getAttribute(GATEWAY_ROUTE_ATTR);
           List<GatewayFilter> filters = route.getFilters();
           
           // Создает цепочку фильтров и выполняет их
           return new DefaultGatewayFilterChain(filters).filter(exchange);
       }
   }
   ```

## 🎨 Наши кастомные компоненты

### 1. JwtAuthenticationFilter

**Файл**: `infra-gateway/src/main/java/com/ecoscooter/gateway/filter/JwtAuthenticationFilter.java`

```java
@Component
public class JwtAuthenticationFilter 
    extends AbstractGatewayFilterFactory<JwtAuthenticationFilter.Config> {
    
    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            // Наша логика валидации JWT
            String token = extractToken(exchange);
            if (validateToken(token)) {
                return chain.filter(exchange);  // Продолжить
            } else {
                return unauthorized(exchange);   // 401
            }
        };
    }
}
```

**Как Spring его находит?**
1. `@Component` - Spring сканирует и создает бин
2. Наследует `AbstractGatewayFilterFactory`
3. Spring Cloud Gateway автоматически регистрирует его как фильтр
4. В YAML мы можем использовать: `- name: JwtAuthenticationFilter`

### 2. RateLimiterConfig

**Файл**: `infra-gateway/src/main/java/com/ecoscooter/gateway/config/RateLimiterConfig.java`

```java
@Configuration
public class RateLimiterConfig {
    
    @Bean
    public KeyResolver ipKeyResolver() {
        return exchange -> {
            String ip = exchange.getRequest()
                .getRemoteAddress()
                .getAddress()
                .getHostAddress();
            return Mono.just(ip);
        };
    }
}
```

**Как это работает?**
- `RequestRateLimiter` (встроенный фильтр) ищет бин типа `KeyResolver`
- Наш `ipKeyResolver` определяет, как идентифицировать клиента
- Redis хранит счетчики для каждого IP

## 🔄 Полный flow для запроса

### Запрос: `GET http://localhost:8080/scooters/1`

```
1. Tomcat/Netty получает TCP подключение
   └─> Создает ServerWebExchange (Reactive)

2. DispatcherHandler.handle(exchange)
   └─> WebFlux точка входа

3. RoutePredicateHandlerMapping.getHandler(exchange)
   ├─> Получает все Routes из RouteLocator
   ├─> Проверяет Predicates для каждого Route:
   │   ├─ scooter-service: Path=/scooters/** ✓ MATCH!
   │   ├─ auth-service: Path=/auth/** ✗
   │   └─ rental-service: Path=/rentals/** ✗
   └─> Выбирает: scooter-service route

4. FilteringWebHandler.handle(exchange)
   ├─> Получает список фильтров из Route
   └─> Создает цепочку: DefaultGatewayFilterChain

5. Выполнение фильтров (в порядке):
   
   [Global Filters] - применяются ко всем маршрутам
   ├─> ForwardRoutingFilter
   ├─> LoadBalancerClientFilter
   └─> NettyRoutingFilter
   
   [Route Filters] - только для этого маршрута
   ├─> JwtAuthenticationFilter
   │   ├─> Проверяет Authorization header
   │   ├─> Валидирует JWT токен
   │   └─> Добавляет X-User-Id header
   │
   └─> RequestRateLimiter
       ├─> Вызывает ipKeyResolver → получает IP
       ├─> Проверяет в Redis: requests_for_192.168.1.1
       ├─> replenishRate: 50 req/sec
       ├─> burstCapacity: 100 req
       └─> Если лимит превышен → 429 Too Many Requests

6. LoadBalancerClientFilter.filter(exchange, chain)
   ├─> Видит URI: lb://scooter-service
   ├─> Спрашивает Eureka: где scooter-service?
   ├─> Eureka отвечает: [192.168.1.10:8082, 192.168.1.11:8082]
   ├─> Load Balancer выбирает: 192.168.1.10:8082
   └─> Заменяет URI: http://192.168.1.10:8082/scooters/1

7. NettyRoutingFilter.filter(exchange, chain)
   ├─> Создает HTTP клиент (Netty)
   ├─> Отправляет: GET http://192.168.1.10:8082/scooters/1
   ├─> Headers: Authorization, X-User-Id, ...
   └─> Ожидает ответ

8. Response от Scooter Service
   └─> Передается обратно через цепочку фильтров
       └─> Возвращается клиенту
```

## 📊 Rate Limiting параметры

### Что означают параметры?

```yaml
redis-rate-limiter.replenishRate: 50      # Пополнение: 50 токенов/сек
redis-rate-limiter.burstCapacity: 100     # Максимум: 100 токенов
redis-rate-limiter.requestedTokens: 1     # Стоимость запроса: 1 токен
```

### Алгоритм Token Bucket

```
┌─────────────────────────────────────┐
│  Token Bucket для IP 192.168.1.1   │
│                                     │
│  Capacity: 100 токенов              │
│  Current:   75 токенов ████████▓▓▓  │
│                                     │
│  Replenish: +50 токенов/сек         │
└─────────────────────────────────────┘

Запрос 1: Стоимость 1 токен
  ├─ Tokens: 75 - 1 = 74 ✓ Разрешено

Запрос 2: Стоимость 1 токен  
  ├─ Tokens: 74 - 1 = 73 ✓ Разрешено

... через 1 секунду ...
  ├─ Пополнение: 73 + 50 = 100 (max)

... 150 запросов за 1 секунду ...
  ├─ Tokens: 100 - 100 = 0
  └─ Запрос 101: ✗ 429 Too Many Requests
```

### Наши лимиты для сервисов

| Сервис | replenishRate | burstCapacity | Примечание |
|--------|---------------|---------------|------------|
| **auth-service** | 10 req/sec | 20 | Низкий лимит (login редко) |
| **scooter-service** | 50 req/sec | 100 | Высокий (частые запросы) |
| **rental-service** | 30 req/sec | 60 | Средний (бизнес-логика) |
| **billing-service** | 20 req/sec | 40 | Низкий (просмотр платежей) |

## 🧪 Тестирование Rate Limiting

```bash
# Отправить 100 запросов за 1 секунду
for i in {1..100}; do
    curl -w "%{http_code}\n" http://localhost:8080/scooters &
done

# Первые 100: 200 OK
# После 100: 429 Too Many Requests

# Проверить Redis
redis-cli
> KEYS request_rate_limiter*
> GET "request_rate_limiter.192.168.1.1.timestamp"
> GET "request_rate_limiter.192.168.1.1.tokens"
```

## 💡 Почему нет Java кода для маршрутизации?

**Ответ**: Spring Cloud Gateway следует принципу **Configuration over Code**.

### Старый подход (Spring Cloud Zuul):

```java
@Configuration
public class ZuulConfig {
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("scooter-service", r -> r
                .path("/scooters/**")
                .filters(f -> f.rewritePath(...))
                .uri("lb://scooter-service"))
            .build();
    }
}
```

### Новый подход (Spring Cloud Gateway):

```yaml
# Просто YAML конфигурация!
spring:
  cloud:
    gateway:
      routes:
        - id: scooter-service
          uri: lb://scooter-service
          predicates:
            - Path=/scooters/**
```

**Преимущества**:
- ✅ Проще читать и понимать
- ✅ Можно изменить без перекомпиляции
- ✅ Можно вынести в Config Server
- ✅ Меньше кода = меньше багов

## 📚 Где искать код?

Если хочешь посмотреть, как это работает внутри:

1. **Maven Dependencies → spring-cloud-gateway-server**
   ```
   ~/.m2/repository/org/springframework/cloud/spring-cloud-gateway-server/
   ```

2. **Ключевые классы**:
   - `RouteDefinitionRouteLocator.java` - читает YAML
   - `RoutePredicateHandlerMapping.java` - находит маршрут
   - `FilteringWebHandler.java` - выполняет фильтры
   - `LoadBalancerClientFilter.java` - Eureka integration
   - `NettyRoutingFilter.java` - HTTP клиент

3. **В IDE**:
   - Ctrl+Click на `@EnableDiscoveryClient`
   - Ctrl+Click на `spring-cloud-gateway-starter`
   - Посмотри classpath: External Libraries

## 🎯 Итого

1. **Маршрутизация НЕ в Java коде** - она в application.yaml
2. **Spring Cloud Gateway читает YAML** автоматически
3. **Создает Route объекты** под капотом
4. **Применяет фильтры** в цепочке
5. **Наши кастомные фильтры** (JwtAuthenticationFilter) работают как часть этой цепочки
6. **Rate Limiting** теперь добавлен для всех сервисов!

---

**Теперь у нас полноценный API Gateway с JWT аутентификацией и Rate Limiting!** 🚀

