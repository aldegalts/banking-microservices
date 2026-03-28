package com.degaltseva.user.controller;

import com.degaltseva.user.dto.CreateUserRequest;
import com.degaltseva.user.dto.UpdateUserRequest;
import com.degaltseva.user.dto.UserResponse;
import com.degaltseva.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST-контроллер управления пользователями.
 * <p>
 * Контроллер — самый "тонкий" слой. Его задача:
 * 1) Принять HTTP-запрос
 * 2) Делегировать бизнес-логику в Service
 * 3) Вернуть ответ с правильным HTTP-статусом
 * <p>
 * Swagger-аннотации (@Tag, @Operation) — описывают API для автогенерации документации.
 * После запуска открой http://localhost:8081/swagger-ui.html — увидишь все эндпоинты.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Управление пользователями")
public class UserController {

    private final UserService userService;

    /**
     * POST /api/users — создать пользователя.
     *
     * @Valid — запускает Bean Validation на полях CreateUserRequest.
     * Если валидация не прошла, Spring выбросит MethodArgumentNotValidException
     * ДО вызова метода (запрос даже не дойдёт до userService).
     *
     * ResponseEntity.status(201) — возвращаем 201 Created (не 200 OK),
     * потому что по REST-конвенции создание ресурса = 201.
     */
    @PostMapping
    @Operation(summary = "Создать пользователя")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserResponse response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить пользователя по ID")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping
    @Operation(summary = "Получить список всех пользователей")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить пользователя")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    /**
     * DELETE возвращает 204 No Content — стандартная практика REST.
     * "Ресурс удалён, возвращать нечего."
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить пользователя")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
