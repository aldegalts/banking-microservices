package com.degaltseva.user.controller;

import com.degaltseva.user.dto.CreateUserRequest;
import com.degaltseva.user.dto.UpdateUserRequest;
import com.degaltseva.user.dto.UserResponse;
import com.degaltseva.user.entity.Role;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Интеграционные тесты — проверяют весь путь запроса:
 * HTTP → Controller → Service → Repository → PostgreSQL (в Docker)
 * <p>
 * В отличие от unit-тестов, здесь всё настоящее: реальный Spring Context,
 * реальная БД, реальные HTTP-запросы. Это ловит ошибки, которые
 * unit-тесты пропустят: неправильный SQL, проблемы маппинга, ошибки конфигурации.
 *
 * <p>@SpringBootTest(RANDOM_PORT) — поднимает всё приложение на случайном порту.
 * Случайный порт нужен, чтобы тесты не конфликтовали, если запущены параллельно.
 *
 * <p>@Testcontainers — Testcontainers управляет Docker-контейнерами:
 * запустит PostgreSQL перед тестами, остановит после.
 *
 * <p>@ActiveProfiles("test") — подключает application-test.yml.
 *
 * <p>@TestMethodOrder — тесты выполняются в заданном порядке (Order).
 * Обычно тесты должны быть независимыми, но здесь мы тестируем CRUD-сценарий:
 * create → get → update → delete. Порядок важен, потому что каждый шаг
 * зависит от предыдущего.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserControllerIntegrationTest {

    /**
     * PostgreSQL контейнер — Testcontainers скачает Docker-образ
     * и запустит настоящий PostgreSQL. Работает как локальная БД,
     * но изолированно — после тестов контейнер удаляется.
     */
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("test_db")
            .withUsername("test")
            .withPassword("test");

    @Autowired
    private TestRestTemplate restTemplate;

    /**
     * Сохраняем ID созданного пользователя — используем в последующих тестах.
     */
    private static UUID createdUserId;

    /**
     * @DynamicPropertySource — подставляет параметры подключения к БД
     * во время запуска контекста. Порт контейнера случайный, поэтому
     * мы не можем указать его в application.yml заранее.
     */
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    // ==================== CREATE ====================

    @Test
    @Order(1)
    @DisplayName("POST /api/users — создание пользователя → 201 Created")
    void createUser_ReturnsCreated() {
        // given — формируем запрос
        CreateUserRequest request = CreateUserRequest.builder()
                .email("integration@test.com")
                .password("password123")
                .firstName("Анна")
                .lastName("Петрова")
                .build();

        // when — отправляем POST-запрос
        ResponseEntity<UserResponse> response = restTemplate.postForEntity(
                "/api/users", request, UserResponse.class);

        // then — проверяем ответ
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getEmail()).isEqualTo("integration@test.com");
        assertThat(response.getBody().getFirstName()).isEqualTo("Анна");
        assertThat(response.getBody().getRole()).isEqualTo(Role.USER);
        assertThat(response.getBody().getId()).isNotNull();

        // Сохраняем ID для следующих тестов
        createdUserId = response.getBody().getId();
    }

    @Test
    @Order(2)
    @DisplayName("POST /api/users — дублирующий email → 409 Conflict")
    void createUser_DuplicateEmail_ReturnsConflict() {
        CreateUserRequest request = CreateUserRequest.builder()
                .email("integration@test.com") // тот же email
                .password("password456")
                .firstName("Другое")
                .lastName("Имя")
                .build();

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/users", request, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    @Order(3)
    @DisplayName("POST /api/users — невалидный email → 400 Bad Request")
    void createUser_InvalidEmail_ReturnsBadRequest() {
        CreateUserRequest request = CreateUserRequest.builder()
                .email("not-an-email")
                .password("password123")
                .firstName("Иван")
                .lastName("Иванов")
                .build();

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/users", request, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    // ==================== GET ====================

    @Test
    @Order(4)
    @DisplayName("GET /api/users/{id} — получение по ID → 200 OK")
    void getUserById_ReturnsOk() {
        ResponseEntity<UserResponse> response = restTemplate.getForEntity(
                "/api/users/" + createdUserId, UserResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getEmail()).isEqualTo("integration@test.com");
    }

    @Test
    @Order(5)
    @DisplayName("GET /api/users/{id} — несуществующий ID → 404 Not Found")
    void getUserById_NotFound() {
        UUID randomId = UUID.randomUUID();

        ResponseEntity<Map> response = restTemplate.getForEntity(
                "/api/users/" + randomId, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @Order(6)
    @DisplayName("GET /api/users — список пользователей → 200 OK")
    void getAllUsers_ReturnsOk() {
        ResponseEntity<UserResponse[]> response = restTemplate.getForEntity(
                "/api/users", UserResponse[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().length).isGreaterThanOrEqualTo(1);
    }

    // ==================== UPDATE ====================

    @Test
    @Order(7)
    @DisplayName("PUT /api/users/{id} — обновление → 200 OK")
    void updateUser_ReturnsOk() {
        UpdateUserRequest request = UpdateUserRequest.builder()
                .firstName("Мария")
                .lastName("Сидорова")
                .build();

        ResponseEntity<UserResponse> response = restTemplate.exchange(
                "/api/users/" + createdUserId,
                HttpMethod.PUT,
                new HttpEntity<>(request),
                UserResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getFirstName()).isEqualTo("Мария");
        assertThat(response.getBody().getLastName()).isEqualTo("Сидорова");
        // email не должен измениться
        assertThat(response.getBody().getEmail()).isEqualTo("integration@test.com");
    }

    // ==================== DELETE ====================

    @Test
    @Order(8)
    @DisplayName("DELETE /api/users/{id} — удаление → 204 No Content")
    void deleteUser_ReturnsNoContent() {
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/users/" + createdUserId,
                HttpMethod.DELETE,
                null,
                Void.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    @Order(9)
    @DisplayName("GET /api/users/{id} — после удаления → 404 Not Found")
    void getUserById_AfterDelete_NotFound() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                "/api/users/" + createdUserId, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
