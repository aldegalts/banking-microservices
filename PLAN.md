# Banking Microservices — План реализации

## Стек технологий

| Категория | Технология |
|-----------|-----------|
| Язык | Java 17 |
| Фреймворк | Spring Boot 3.x |
| ORM | Hibernate (Spring Data JPA) |
| БД | PostgreSQL |
| Миграции | Flyway |
| Брокер сообщений | Apache Kafka |
| API Gateway | Spring Cloud Gateway |
| Безопасность | Spring Security + JWT |
| Документация API | Swagger / OpenAPI 3 |
| Контейнеризация | Docker + Docker Compose |
| Тесты | JUnit 5 + Mockito (unit), Testcontainers (integration) |
| Логирование | SLF4J + Logback, correlation ID |

## Архитектура сервисов

```
[Client] → [API Gateway :8080]
              ├── [User Service :8081]        — пользователи, регистрация, JWT
              ├── [Account Service :8082]     — счета, балансы
              ├── [Transaction Service :8083] — переводы, пополнения, снятия
              └── [Notification Service :8084] — уведомления (Kafka consumer)

[Kafka] — асинхронная связь между Transaction Service → Notification Service
[PostgreSQL] — отдельная БД на каждый сервис
```

- **Service Discovery**: Docker DNS (имена контейнеров в docker-compose, без Eureka)
- **Каждый сервис** имеет свою БД (Database-per-service pattern)

## Что демонстрируется в каждом сервисе

| Навык | Где демонстрируется |
|-------|-------------------|
| Spring Boot | Все сервисы |
| Hibernate / JPA | user, account, transaction |
| Flyway | user, account, transaction |
| Swagger / OpenAPI | user, account, transaction |
| Валидация | user, account, transaction (Bean Validation) |
| Обработка ошибок | Все сервисы (GlobalExceptionHandler) |
| Security (JWT) | user-service (выдача), gateway (проверка) |
| Kafka | transaction → notification |
| Docker | Все сервисы + инфраструктура |
| Тесты (unit) | Все сервисы |
| Тесты (integration) | Testcontainers (PostgreSQL, Kafka) |
| Логирование | Все сервисы + correlation ID через gateway |

---

## Фазы реализации

### Фаза 1: Фундамент

#### 1. `feature/project-structure`
- [ ] Parent pom.xml (Spring Boot 3.x parent, общие зависимости, module management)
- [ ] Модули: api-gateway, user-service, account-service, transaction-service, notification-service
- [ ] Базовый `@SpringBootApplication` класс в каждом модуле
- [ ] application.yml заглушки с портами (8080–8084)
- [ ] .gitignore обновление

#### 2. `feature/api-gateway`
- [ ] Spring Cloud Gateway зависимости
- [ ] Маршруты к user-service, account-service, transaction-service
- [ ] Базовый application.yml с роутами
- [ ] CORS конфигурация

---

### Фаза 2: Основные сервисы

#### 3. `feature/user-service`
- [ ] Entity: User (id, email, password, firstName, lastName, role, createdAt, updatedAt)
- [ ] Flyway миграции (V1__create_users_table.sql)
- [ ] Repository, Service, Controller (CRUD)
- [ ] DTO (CreateUserRequest, UserResponse) + маппинг
- [ ] Bean Validation (@Email, @NotBlank, @Size и т.д.)
- [ ] GlobalExceptionHandler (MethodArgumentNotValidException, EntityNotFoundException и т.д.)
- [ ] Swagger/OpenAPI аннотации
- [ ] Unit-тесты (service layer — Mockito)
- [ ] Integration-тесты (Testcontainers + PostgreSQL)

#### 4. `feature/account-service`
- [ ] Entity: Account (id, userId, accountNumber, balance, currency, type, status, createdAt)
- [ ] Flyway миграции (V1__create_accounts_table.sql)
- [ ] Repository, Service, Controller (CRUD + getByUserId)
- [ ] DTO + валидация
- [ ] GlobalExceptionHandler
- [ ] Swagger/OpenAPI
- [ ] Межсервисное взаимодействие: вызов user-service через RestClient/WebClient для проверки userId
- [ ] Unit + Integration тесты

#### 5. `feature/transaction-service`
- [ ] Entity: Transaction (id, fromAccountId, toAccountId, amount, type, status, createdAt)
- [ ] Типы: TRANSFER, DEPOSIT, WITHDRAWAL
- [ ] Flyway миграции
- [ ] Бизнес-логика: проверка баланса, атомарные операции
- [ ] Вызов account-service для проверки/обновления балансов
- [ ] DTO + валидация
- [ ] GlobalExceptionHandler
- [ ] Swagger/OpenAPI
- [ ] Unit + Integration тесты

---

### Фаза 3: Безопасность

#### 6. `feature/security`
- [ ] User-service: Spring Security + BCrypt для паролей
- [ ] User-service: эндпоинты /api/auth/register, /api/auth/login
- [ ] User-service: генерация JWT (access token)
- [ ] API Gateway: JWT фильтр для проверки токена на входе
- [ ] Открытые маршруты: /api/auth/**, /swagger-ui/**, /v3/api-docs/**
- [ ] Закрытые маршруты: все остальные
- [ ] Тесты на security

---

### Фаза 4: Асинхронность

#### 7. `feature/kafka-integration`
- [ ] Kafka конфигурация (топик: transaction-events)
- [ ] Transaction-service: KafkaProducer — отправка события после успешной транзакции
- [ ] DTO события: TransactionEvent (transactionId, type, amount, fromAccount, toAccount, timestamp)
- [ ] Сериализация: JSON (Jackson)
- [ ] Тесты с EmbeddedKafka / Testcontainers

#### 8. `feature/notification-service`
- [ ] KafkaConsumer: слушает топик transaction-events
- [ ] Entity: Notification (id, userId, message, type, read, createdAt)
- [ ] Flyway миграции
- [ ] Логика формирования уведомлений по типу транзакции
- [ ] REST API: получение уведомлений пользователя, отметка как прочитанное
- [ ] Тесты

---

### Фаза 5: Инфраструктура и финализация

#### 9. `feature/docker`
- [ ] Dockerfile для каждого сервиса (multi-stage build)
- [ ] docker-compose.yml:
  - PostgreSQL (с отдельными БД для каждого сервиса)
  - Zookeeper + Kafka
  - Все 5 сервисов
- [ ] .env файл для переменных окружения
- [ ] health checks
- [ ] Volumes для PostgreSQL

#### 10. `feature/logging`
- [ ] logback-spring.xml конфигурация для каждого сервиса
- [ ] Структурированные логи (JSON формат)
- [ ] Correlation ID: генерация в gateway, передача через заголовки
- [ ] MDC (Mapped Diagnostic Context) фильтр
- [ ] Логирование входящих/исходящих запросов

#### 11. `feature/integration-tests`
- [ ] Полные e2e-сценарии с Testcontainers
- [ ] Сценарий: регистрация → создание счёта → перевод → проверка уведомления
- [ ] Тесты Kafka consumer/producer
- [ ] Тесты с security (JWT)

---

## Структура проекта

```
banking-microservices/
├── pom.xml                          (parent pom)
├── api-gateway/
│   ├── pom.xml
│   └── src/main/java/com/bank/gateway/
├── user-service/
│   ├── pom.xml
│   └── src/main/java/com/bank/user/
├── account-service/
│   ├── pom.xml
│   └── src/main/java/com/bank/account/
├── transaction-service/
│   ├── pom.xml
│   └── src/main/java/com/bank/transaction/
├── notification-service/
│   ├── pom.xml
│   └── src/main/java/com/bank/notification/
├── docker-compose.yml
├── .gitignore
└── PLAN.md
```

## Git Workflow

- Ветка `main` — стабильный код
- Каждая фича/фикс — в отдельной ветке (`feature/...`, `fix/...`)
- Merge в main после завершения фичи
- Коммиты: Conventional Commits (`feat:`, `fix:`, `refactor:`, `test:`, `docs:`, `chore:`)
