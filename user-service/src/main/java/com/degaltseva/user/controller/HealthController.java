package com.degaltseva.user.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Простой health-эндпоинт для проверки доступности сервиса.
 * <p>
 * Позволяет убедиться, что:
 * 1) Сервис запущен и отвечает
 * 2) Gateway корректно маршрутизирует запросы к этому сервису
 */
@RestController
@RequestMapping("/api/users")
public class HealthController {

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "service", "user-service",
                "status", "UP"
        ));
    }
}
