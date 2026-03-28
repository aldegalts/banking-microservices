package com.degaltseva.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа API Gateway.
 * <p>
 * Gateway — единая точка входа для всех клиентских запросов.
 * Он маршрутизирует запросы к нужному микросервису,
 * а в будущем будет проверять JWT-токены и добавлять correlation ID.
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
