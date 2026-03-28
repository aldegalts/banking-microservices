package com.degaltseva.user.exception;

import java.util.UUID;

/**
 * Выбрасывается, когда пользователь не найден по ID.
 * GlobalExceptionHandler перехватит и вернёт 404 Not Found.
 */
public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(UUID id) {
        super("Пользователь с ID " + id + " не найден");
    }
}
