package com.degaltseva.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа User Service.
 * <p>
 * Отвечает за управление пользователями:
 * регистрация, аутентификация (JWT), CRUD операции.
 */
@SpringBootApplication
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
