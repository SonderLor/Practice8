# API Gateway - Визуальный Flow запроса

## 🎬 Пример: Получение списка самокатов

### Запрос клиента
```bash
curl -H "Authorization: Bearer eyJhbGc..." \
     http://localhost:8080/scooters/available
```

---

## 📊 Детальный Flow с кодом

### Шаг 1: Входящий запрос

```
┌─────────────────────────────────────────────────────────────┐
│  HTTP Request                                                │
│  GET http://localhost:8080/scooters/available                │
│  Header: Authorization: Bearer eyJhbGc...                    │
│  Header: User-Agent: curl/7.68.0                            │
└─────────────────────────────────────────────────────────────┘
                          │
                          ▼
```

**Класс**: `reactor.netty.http.server.HttpServerOperations`
- Netty принимает TCP подключение
- Создает `ServerWebExchange` (Reactive context)

---

### Шаг 2: DispatcherHandler

```
┌─────────────────────────────────────────────────────────────┐
│  org.springframework.web.reactive.DispatcherHandler          │
│                                                               │
│  public Mono<Void> handle(ServerWebExchange exchange) {      │
│      return this.handlerMappings                             │
│          .findFirst(mapping -> mapping.supports(exchange))   │
│          .flatMap(handler -> handler.handle(exchange));      │
│  }                                                            │
└─────────────────────────────────────────────────────────────┘
                          │
                          ▼
```

**Действие**: Ищет подходящий HandlerMapping

---

### Шаг 3: RoutePredicateHandlerMapping

```
┌─────────────────────────────────────────────────────────────┐
│  RoutePredicateHandlerMapping                                │
│                                                               │
│  protected Mono<Route> lookupRoute(ServerWebExchange) {     │
│      return this.routeLocator.getRoutes()                    │
│          .filter(route -> {                                  │
│              // Проверяет каждый Predicate                   │
│              return route.getPredicate().test(exchange);     │
│          })                                                   │
│          .next();  // Первый подходящий                      │
│  }                                                            │
│                                                               │
│  Проверка Predicates:                                        │
│  ┌──────────────────────────────────────────┐               │
│  │ Route: auth-service                       │               │
│  │ Path=/auth/** → ✗ НЕ ПОДХОДИТ            │               │
│  └──────────────────────────────────────────┘               │
│  ┌──────────────────────────────────────────┐               │
│  │ Route: scooter-service                    │               │
│  │ Path=/scooters/** → ✓ ПОДХОДИТ!          │               │
│  └──────────────────────────────────────────┘               │
│                                                               │
│  Выбран маршрут: scooter-service                             │
└─────────────────────────────────────────────────────────────┘
                          │
                          ▼
```

**Где конфигурация?** 

`application.yaml`:
```yaml
- id: scooter-service
  uri: lb://scooter-service
  predicates:
    - Path=/scooters/**  # ← Этот Predicate
```

**Как Spring его читает?**

`RouteDefinitionRouteLocator.java`:
```java
@Override
public Flux<Route> getRoutes() {
    return this.routeDefinitionLocator  // Читает из YAML
        .getRouteDefinitions()
        .map(this::convertToRoute);      // Преобразует в Route
}
```

---

### Шаг 4: FilteringWebHandler

```
┌─────────────────────────────────────────────────────────────┐
│  FilteringWebHandler                                         │
│                                                               │
│  Route route = exchange.getAttribute(GATEWAY_ROUTE_ATTR);    │
│  List<GatewayFilter> filters = route.getFilters();          │
│                                                               │
│  Filters для scooter-service:                                │
│  1. JwtAuthenticationFilter                                  │
│  2. RequestRateLimiter                                       │
│  3. LoadBalancerClientFilter (глобальный)                   │
│  4. NettyRoutingFilter (глобальный)                         │
│                                                               │
│  return new DefaultGatewayFilterChain(filters)               │
│      .filter(exchange);                                      │
└─────────────────────────────────────────────────────────────┘
                          │
                          ▼
```

---

### Шаг 5: JwtAuthenticationFilter (Наш кастомный)

```
┌─────────────────────────────────────────────────────────────┐
│  JwtAuthenticationFilter.java                                │
│                                                               │
│  @Override                                                    │
│  public GatewayFilter apply(Config config) {                 │
│      return (exchange, chain) -> {                           │
│                                                               │
│          // 1. Извлечь заголовок                             │
│          String authHeader = exchange.getRequest()           │
│              .getHeaders()                                    │
│              .getFirst("Authorization");                     │
│                                                               │
│          // 2. Проверка формата                              │
│          if (authHeader == null ||                           │
│              !authHeader.startsWith("Bearer ")) {            │
│              exchange.getResponse()                          │
│                  .setStatusCode(HttpStatus.UNAUTHORIZED);    │
│              return exchange.getResponse().setComplete();    │
│          }                                                    │
│                                                               │
│          // 3. Извлечь токен                                 │
│          String token = authHeader.substring(7);             │
│                                                               │
│          // 4. Валидация JWT                                 │
│          SecretKey key = Keys.hmacShaKeyFor(                 │
│              jwtSecret.getBytes(StandardCharsets.UTF_8));    │
│          Claims claims = Jwts.parser()                       │
│              .verifyWith(key)                                │
│              .build()                                         │
│              .parseSignedClaims(token)                       │
│              .getPayload();                                  │
│                                                               │
│          // 5. Добавить X-User-Id                            │
│          String username = claims.getSubject();              │
│          ServerHttpRequest modifiedRequest = exchange        │
│              .getRequest()                                    │
│              .mutate()                                        │
│              .header("X-User-Id", username)                  │
│              .build();                                        │
│                                                               │
│          // 6. Продолжить цепочку                            │
│          return chain.filter(exchange.mutate()               │
│              .request(modifiedRequest).build());             │
│      };                                                       │
│  }                                                            │
│                                                               │
│  ✓ Токен валиден                                             │
│  ✓ Добавлен header: X-User-Id: user1                        │
└─────────────────────────────────────────────────────────────┘
                          │
                          ▼
```

---

### Шаг 6: RequestRateLimiter

```
┌─────────────────────────────────────────────────────────────┐
│  RequestRateLimiterGatewayFilterFactory                      │
│                                                               │
│  1. Получить ключ через KeyResolver                          │
│     ┌────────────────────────────────────┐                  │
│     │ RateLimiterConfig.ipKeyResolver()  │                  │
│     │                                     │                  │
│     │ String ip = exchange.getRequest()  │                  │
│     │     .getRemoteAddress()             │                  │
│     │     .getAddress()                   │                  │
│     │     .getHostAddress();              │                  │
│     │ return Mono.just(ip);               │                  │
│     │                                     │                  │
│     │ IP = "192.168.1.1"                  │                  │
│     └────────────────────────────────────┘                  │
│                                                               │
│  2. Проверить лимит в Redis                                  │
│     ┌────────────────────────────────────┐                  │
│     │ RedisRateLimiter                   │                  │
│     │                                     │                  │
│     │ Key: request_rate_limiter.         │                  │
│     │      192.168.1.1.tokens            │                  │
│     │                                     │                  │
│     │ replenishRate: 50 req/sec          │                  │
│     │ burstCapacity: 100 req             │                  │
│     │ requestedTokens: 1                 │                  │
│     │                                     │                  │
│     │ Current tokens: 75                 │                  │
│     │ After request: 74                  │                  │
│     │                                     │                  │
│     │ ✓ Разрешено                        │                  │
│     └────────────────────────────────────┘                  │
│                                                               │
│  Если лимит превышен → 429 Too Many Requests                 │
│  Если OK → продолжить цепочку                                │
└─────────────────────────────────────────────────────────────┘
                          │
                          ▼
```

**Где конфигурация?**

`application.yaml`:
```yaml
filters:
  - name: RequestRateLimiter
    args:
      redis-rate-limiter.replenishRate: 50
      redis-rate-limiter.burstCapacity: 100
      redis-rate-limiter.requestedTokens: 1
```

**Redis структура**:
```
Key: request_rate_limiter.192.168.1.1.tokens
Value: 74
TTL: 1 second

Key: request_rate_limiter.192.168.1.1.timestamp
Value: 1702750823
TTL: 1 second
```

---

### Шаг 7: LoadBalancerClientFilter

```
┌─────────────────────────────────────────────────────────────┐
│  LoadBalancerClientFilter                                    │
│                                                               │
│  URI originalUri = exchange.getAttribute(                    │
│      GATEWAY_REQUEST_URL_ATTR);                              │
│                                                               │
│  originalUri = "lb://scooter-service"                        │
│                                                               │
│  1. Спросить Eureka                                          │
│     ┌────────────────────────────────────┐                  │
│     │ Eureka Server (port 8761)          │                  │
│     │                                     │                  │
│     │ GET /eureka/apps/SCOOTER-SERVICE   │                  │
│     │                                     │                  │
│     │ Response:                           │                  │
│     │ [                                   │                  │
│     │   "192.168.1.10:8082",             │                  │
│     │   "192.168.1.11:8082"              │                  │
│     │ ]                                   │                  │
│     └────────────────────────────────────┘                  │
│                                                               │
│  2. Load Balancer выбирает инстанс                           │
│     ┌────────────────────────────────────┐                  │
│     │ Round Robin Algorithm              │                  │
│     │                                     │                  │
│     │ Выбран: 192.168.1.10:8082          │                  │
│     └────────────────────────────────────┘                  │
│                                                               │
│  3. Заменить URI                                             │
│     lb://scooter-service/scooters/available                  │
│          ↓                                                    │
│     http://192.168.1.10:8082/scooters/available              │
└─────────────────────────────────────────────────────────────┘
                          │
                          ▼
```

---

### Шаг 8: NettyRoutingFilter

```
┌─────────────────────────────────────────────────────────────┐
│  NettyRoutingFilter                                          │
│                                                               │
│  URI requestUrl = exchange.getRequiredAttribute(             │
│      GATEWAY_REQUEST_URL_ATTR);                              │
│                                                               │
│  requestUrl = http://192.168.1.10:8082/scooters/available    │
│                                                               │
│  1. Создать HTTP клиент (Netty)                              │
│     HttpClient httpClient = HttpClient.create();             │
│                                                               │
│  2. Подготовить запрос                                       │
│     GET /scooters/available HTTP/1.1                         │
│     Host: 192.168.1.10:8082                                  │
│     Authorization: Bearer eyJhbGc...                         │
│     X-User-Id: user1                   ← Добавлен Gateway   │
│     User-Agent: curl/7.68.0                                  │
│                                                               │
│  3. Отправить запрос                                         │
│     Mono<ClientResponse> responseMono = httpClient           │
│         .get()                                                │
│         .uri(requestUrl)                                     │
│         .send();                                             │
│                                                               │
│  4. Ждать ответ (асинхронно)                                 │
└─────────────────────────────────────────────────────────────┘
                          │
                          ▼
```

---

### Шаг 9: Scooter Service обрабатывает запрос

```
┌─────────────────────────────────────────────────────────────┐
│  Scooter Service (192.168.1.10:8082)                        │
│                                                               │
│  @GetMapping("/available")                                   │
│  public List<ScooterDto> getAvailableScooters() {           │
│      return scooterService.getAvailableScooters();          │
│  }                                                            │
│                                                               │
│  Response:                                                    │
│  HTTP/1.1 200 OK                                             │
│  Content-Type: application/json                              │
│                                                               │
│  [                                                            │
│    {                                                          │
│      "id": 1,                                                │
│      "model": "Xiaomi M365",                                 │
│      "batteryLevel": 80,                                     │
│      "status": "AVAILABLE"                                   │
│    },                                                         │
│    {                                                          │
│      "id": 2,                                                │
│      "model": "Ninebot ES2",                                 │
│      "batteryLevel": 100,                                    │
│      "status": "AVAILABLE"                                   │
│    }                                                          │
│  ]                                                            │
└─────────────────────────────────────────────────────────────┘
                          │
                          ▼
```

---

### Шаг 10: Возврат ответа клиенту

```
┌─────────────────────────────────────────────────────────────┐
│  Response проходит обратно через цепочку фильтров            │
│                                                               │
│  NettyRoutingFilter                                          │
│      ↓ (получает ответ от сервиса)                          │
│  LoadBalancerClientFilter                                    │
│      ↓ (без изменений)                                       │
│  RequestRateLimiter                                          │
│      ↓ (без изменений)                                       │
│  JwtAuthenticationFilter                                     │
│      ↓ (без изменений)                                       │
│  FilteringWebHandler                                         │
│      ↓                                                        │
│  DispatcherHandler                                           │
│      ↓                                                        │
│  Netty HTTP Server                                           │
│      ↓                                                        │
│  Client                                                       │
│                                                               │
│  HTTP/1.1 200 OK                                             │
│  Content-Type: application/json                              │
│  [{"id":1,"model":"Xiaomi M365",...}]                       │
└─────────────────────────────────────────────────────────────┘
```

---

## 🎯 Итого: Где происходит маршрутизация?

### Ответ на ваш вопрос:

**Маршрутизация происходит в классах Spring Cloud Gateway, которые автоматически читают YAML конфигурацию!**

1. **application.yaml** ← Вы пишете здесь
2. **Spring Boot Auto-Configuration** ← Автоматически загружается
3. **RouteDefinitionLocator** ← Читает YAML
4. **RouteLocator** ← Создает Route объекты
5. **RoutePredicateHandlerMapping** ← Находит маршрут
6. **FilteringWebHandler** ← Выполняет фильтры

### Вы НЕ пишете код маршрутизации, потому что:

- ✅ Spring Cloud Gateway делает это автоматически
- ✅ Декларативный подход проще
- ✅ Можно изменить без перекомпиляции
- ✅ Легче понимать и поддерживать

### Но вы МОЖЕТЕ писать код, если хотите:

```java
@Configuration
public class RouteConfig {
    @Bean
    public RouteLocator customRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("scooter-service", r -> r
                .path("/scooters/**")
                .filters(f -> f.filter(new JwtAuthenticationFilter()))
                .uri("lb://scooter-service"))
            .build();
    }
}
```

**Но это не рекомендуется!** YAML проще и понятнее.

---

**Полное время обработки запроса**: ~50-100ms
- JWT validation: 5-10ms
- Rate limiting check: 2-5ms
- Eureka lookup: 1-2ms (кэшируется)
- HTTP request to service: 30-70ms
- Response processing: 5-10ms

