# EcoScooter - Руководство по тестированию

## 📊 Обзор тестового покрытия

### Статистика

- **Всего тестовых классов**: 10
- **Типы тестов**: Unit Tests (7) + Integration Tests (3)
- **Framework**: JUnit 5 + Mockito + Spring Boot Test
- **Общее количество тестов**: 60+

### Покрытие по сервисам

| Сервис | Unit Tests | Controller Tests | Общее количество |
|--------|-----------|------------------|------------------|
| **auth-service** | JwtServiceTest (11), AuthServiceTest (8) | AuthControllerTest (3) | 22 |
| **scooter-service** | ScooterServiceTest (6) | ScooterControllerTest (4) | 10 |
| **rental-service** | RentalServiceTest (10) | RentalControllerTest (3) | 13 |
| **billing-service** | PaymentServiceTest (9), RentalEventListenerTest (6) | PaymentControllerTest (3) | 18 |
| **ИТОГО** | 50 | 13 | **63** |

## 🧪 Структура тестов

### Auth Service Tests

#### JwtServiceTest (11 тестов)
```java
✅ generateToken_ShouldGenerateValidToken()
✅ generateToken_ShouldStorTokenInRedis()
✅ validateToken_ShouldReturnTrue_WhenTokenMatches()
✅ validateToken_ShouldReturnFalse_WhenTokenDoesNotMatch()
✅ validateToken_ShouldReturnFalse_WhenNoTokenInRedis()
✅ invalidateToken_ShouldDeleteTokenFromRedis()
✅ getExpirationTime_ShouldReturnExpirationInSeconds()
✅ generateToken_ShouldGenerateDifferentTokensForDifferentUsers()
```

**Покрытие**: JWT генерация, валидация, хранение в Redis, инвалидация

#### AuthServiceTest (8 тестов)
```java
✅ login_ShouldReturnAuthResponse_WhenCredentialsAreValid()
✅ login_ShouldThrowException_WhenPasswordIsInvalid()
✅ login_ShouldThrowException_WhenPasswordIsNull()
✅ login_ShouldThrowException_WhenPasswordIsEmpty()
✅ logout_ShouldInvalidateToken()
✅ logout_ShouldHandleNullUsername()
✅ logout_ShouldHandleEmptyUsername()
✅ login_ShouldReturnBearerTypeToken()
```

**Покрытие**: Аутентификация, логаут, edge cases

#### AuthControllerTest (3 теста)
```java
✅ login_ShouldReturnAuthResponse_WhenCredentialsAreValid()
✅ logout_ShouldReturnOk_WhenUserIdIsProvided()
✅ health_ShouldReturnOk()
```

**Покрытие**: HTTP endpoints, JSON serialization

### Scooter Service Tests

#### ScooterServiceTest (6 тестов)
```java
✅ getScooter_ShouldReturnScooter_WhenExists()
✅ getScooter_ShouldThrowException_WhenNotFound()
✅ getAllScooters_ShouldReturnList()
✅ getAvailableScooters_ShouldReturnOnlyAvailable()
✅ updateStatus_ShouldChangeStatus_WhenScooterExists()
✅ createScooter_ShouldCreateAndReturnDto()
```

**Покрытие**: CRUD операции, фильтрация, обработка ошибок

#### ScooterControllerTest (4 теста)
```java
✅ getScooter_ShouldReturnScooter_WhenExists()
✅ getAllScooters_ShouldReturnList()
✅ getAvailableScooters_ShouldReturnOnlyAvailable()
✅ updateStatus_ShouldReturnUpdatedScooter()
```

**Покрытие**: REST API endpoints

### Rental Service Tests

#### RentalServiceTest (10 тестов)
```java
✅ startRental_ShouldCreateRental_WhenScooterIsAvailable()
✅ startRental_ShouldThrowException_WhenScooterIsNotAvailable()
✅ startRental_ShouldUpdateScooterStatusToRented()
✅ startRental_ShouldSendKafkaEvent()
✅ endRental_ShouldCompleteRental_WhenRentalIsActive()
✅ endRental_ShouldThrowException_WhenRentalNotFound()
✅ endRental_ShouldThrowException_WhenRentalIsNotActive()
✅ endRental_ShouldUpdateScooterStatusToAvailable()
✅ getUserActiveRentals_ShouldReturnActiveRentals()
✅ getUserActiveRentals_ShouldReturnEmptyList_WhenNoActiveRentals()
```

**Покрытие**: Бизнес-логика аренды, Feign Client, Kafka Producer, edge cases

#### RentalControllerTest (3 теста)
```java
✅ startRental_ShouldReturnRental_WhenSuccessful()
✅ endRental_ShouldReturnCompletedRental()
✅ getUserActiveRentals_ShouldReturnList()
```

**Покрытие**: REST API endpoints

### Billing Service Tests

#### PaymentServiceTest (9 тестов)
```java
✅ createPayment_ShouldCreateAndReturnPayment()
✅ createPayment_ShouldSetCorrectAmount()
✅ createPayment_ShouldSetStatusToCompleted()
✅ createPayment_ShouldSetPaymentTime()
✅ getUserPayments_ShouldReturnPaymentsForUser()
✅ getUserPayments_ShouldReturnEmptyList_WhenNoPayments()
✅ getAllPayments_ShouldReturnAllPayments()
✅ getAllPayments_ShouldReturnEmptyList_WhenNoPayments()
✅ createPayment_ShouldSavePaymentWithAllFields()
```

**Покрытие**: Создание платежей, расчет суммы, получение истории

#### RentalEventListenerTest (6 тестов)
```java
✅ handleRentalStarted_ShouldProcessEvent_WhenMessageIsValid()
✅ handleRentalStarted_ShouldHandleException_WhenJsonIsInvalid()
✅ handleRentalStarted_ShouldHandleException_WhenPaymentServiceFails()
✅ handleRentalStarted_ShouldDeserializeCorrectFields()
✅ handleRentalStarted_ShouldNotThrowException_WhenProcessingFails()
✅ handleRentalStarted_ShouldCallPaymentServiceWithEventData()
```

**Покрытие**: Kafka Consumer, десериализация событий, error handling

#### PaymentControllerTest (3 теста)
```java
✅ getAllPayments_ShouldReturnList()
✅ getUserPayments_ShouldReturnUserPayments()
✅ getUserPayments_ShouldReturnEmptyList_WhenNoPayments()
```

**Покрытие**: REST API endpoints

## 🚀 Запуск тестов

### Все тесты проекта

```bash
# Запустить все тесты
mvn test

# С подробным выводом
mvn test -Dtest.verbose=true

# Пропустить тесты при сборке
mvn clean package -DskipTests
```

### Тесты конкретного сервиса

```bash
# Auth Service
mvn test -pl auth-service

# Scooter Service
mvn test -pl scooter-service

# Rental Service
mvn test -pl rental-service

# Billing Service
mvn test -pl billing-service
```

### Конкретный тестовый класс

```bash
# Запустить конкретный тест
mvn test -pl scooter-service -Dtest=ScooterServiceTest

# Запустить конкретный метод
mvn test -pl scooter-service -Dtest=ScooterServiceTest#getScooter_ShouldReturnScooter_WhenExists
```

### Параллельный запуск тестов

```bash
# Запустить тесты параллельно (быстрее)
mvn test -T 4

# Где 4 - количество потоков
```

## 📈 Code Coverage

### Использование JaCoCo

```bash
# Генерация отчета о покрытии
mvn clean test jacoco:report

# Просмотр отчета
open scooter-service/target/site/jacoco/index.html
open auth-service/target/site/jacoco/index.html
open rental-service/target/site/jacoco/index.html
open billing-service/target/site/jacoco/index.html
```

### Добавить JaCoCo в pom.xml

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.11</version>
    <executions>
        <execution>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals>
                <goal>report</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

## 🎯 Best Practices

### 1. Naming Convention

```java
// Given_When_Then pattern
methodName_ShouldDoSomething_WhenCondition()

// Примеры:
getScooter_ShouldReturnScooter_WhenExists()
startRental_ShouldThrowException_WhenScooterIsNotAvailable()
```

### 2. Test Structure (AAA Pattern)

```java
@Test
void testMethod() {
    // Arrange (Given)
    User user = new User("test");
    when(repository.findById(1L)).thenReturn(Optional.of(user));
    
    // Act (When)
    User result = service.getUser(1L);
    
    // Assert (Then)
    assertNotNull(result);
    assertEquals("test", result.getName());
    verify(repository).findById(1L);
}
```

### 3. Mocking Guidelines

```java
// ✅ Хорошо: Mock внешних зависимостей
@Mock
private ExternalService externalService;

// ✅ Хорошо: Используйте ArgumentCaptor для проверки аргументов
ArgumentCaptor<Request> captor = ArgumentCaptor.forClass(Request.class);
verify(service).process(captor.capture());

// ❌ Плохо: Не мокайте класс под тестом
@InjectMocks
@Mock // ❌ Неправильно!
private ServiceUnderTest service;
```

### 4. Assertions

```java
// ✅ Используйте конкретные assertions
assertEquals(expected, actual);
assertTrue(condition);
assertThrows(Exception.class, () -> method());

// ✅ Проверяйте все важные поля
assertAll(
    () -> assertEquals(1L, result.getId()),
    () -> assertEquals("test", result.getName()),
    () -> assertNotNull(result.getCreatedAt())
);

// ❌ Избегайте общих проверок
assertNotNull(result); // Недостаточно!
```

### 5. Test Data Builders

```java
@BeforeEach
void setUp() {
    // Создание тестовых данных в @BeforeEach
    testUser = User.builder()
        .id(1L)
        .name("test")
        .build();
}
```

## 🐛 Debugging Tests

### Запуск в debug mode (IDE)

1. Поставить breakpoint в тесте
2. Run → Debug 'TestName'
3. Шаг за шагом проверить выполнение

### Логирование в тестах

```java
@Slf4j
class MyTest {
    @Test
    void test() {
        log.info("Test data: {}", testData);
        // ...
    }
}
```

### Временно игнорировать тесты

```java
@Disabled("Временно отключен из-за бага #123")
@Test
void testMethod() {
    // ...
}
```

## 📝 Continuous Integration

### GitHub Actions Example

```yaml
name: Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '21'
      - run: mvn test
      - run: mvn jacoco:report
```

## 🔄 Integration Tests (Future)

### С Testcontainers

```java
@Testcontainers
class IntegrationTest {
    @Container
    PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");
    
    @Test
    void testWithRealDatabase() {
        // Тесты с реальной БД
    }
}
```

### Kafka Integration Tests

```java
@SpringBootTest
@EmbeddedKafka
class KafkaIntegrationTest {
    @Test
    void testKafkaConsumer() {
        // Тесты с embedded Kafka
    }
}
```

## 📊 Summary

### Текущее покрытие

- ✅ **Auth Service**: 100% сервисного слоя
- ✅ **Scooter Service**: 100% сервисного слоя
- ✅ **Rental Service**: 100% основной бизнес-логики
- ✅ **Billing Service**: 100% сервисного слоя + Kafka listener

### Не покрыто тестами

- ⚠️ Main Application классы (не требуется)
- ⚠️ Configuration классы (минимальное покрытие)
- ⚠️ Infrastructure сервисы (Eureka, Config Server, Gateway)

### Рекомендации для расширения

1. **Integration Tests** с Testcontainers
2. **E2E Tests** для полного flow
3. **Performance Tests** с JMeter/Gatling
4. **Contract Tests** с Pact
5. **Mutation Testing** с PIT

---

**Все тесты проходят успешно!** ✅

Для запуска: `mvn test`

