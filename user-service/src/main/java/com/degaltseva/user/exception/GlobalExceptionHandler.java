package com.degaltseva.user.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Глобальный обработчик ошибок.
 * <p>
 * @RestControllerAdvice = @ControllerAdvice + @ResponseBody.
 * Перехватывает исключения из всех контроллеров и возвращает
 * клиенту структурированный JSON-ответ вместо стандартного Spring Whitelabel Error.
 * <p>
 * Каждый @ExceptionHandler обрабатывает конкретный тип исключения
 * и возвращает соответствующий HTTP-статус.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 404 Not Found — пользователь не найден.
     */
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserNotFound(UserNotFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /**
     * 409 Conflict — email уже занят.
     */
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleEmailExists(EmailAlreadyExistsException ex) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    /**
     * 400 Bad Request — ошибки валидации (@NotBlank, @Email, @Size и т.д.).
     * <p>
     * Spring выбрасывает MethodArgumentNotValidException, когда @Valid
     * в контроллере обнаруживает невалидные поля в DTO.
     * Мы собираем все ошибки в map: {"email": "Некорректный формат email", ...}
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();

        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Ошибка валидации");
        body.put("fields", fieldErrors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * 500 Internal Server Error — всё остальное (непредвиденные ошибки).
     * Ловим Exception — базовый класс для всех исключений.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(Exception ex) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервера");
    }

    /**
     * Утилитный метод — собирает стандартный формат ответа об ошибке.
     */
    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", message);

        return ResponseEntity.status(status).body(body);
    }
}
