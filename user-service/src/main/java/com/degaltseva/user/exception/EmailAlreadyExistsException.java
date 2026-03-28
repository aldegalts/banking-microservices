package com.degaltseva.user.exception;

/**
 * Выбрасывается при попытке создать пользователя с уже существующим email.
 * GlobalExceptionHandler перехватит и вернёт 409 Conflict.
 */
public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String email) {
        super("Пользователь с email " + email + " уже существует");
    }
}
