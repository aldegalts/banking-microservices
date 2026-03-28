package com.degaltseva.user.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity — Java-представление таблицы "users" в БД.
 * Hibernate автоматически маппит поля этого класса на колонки таблицы.
 *
 * <p>Lombok-аннотации генерируют boilerplate-код при компиляции:
 * <ul>
 *     <li>@Getter/@Setter — геттеры и сеттеры для всех полей</li>
 *     <li>@NoArgsConstructor — пустой конструктор (требование JPA)</li>
 *     <li>@AllArgsConstructor — конструктор со всеми полями</li>
 *     <li>@Builder — паттерн Builder для удобного создания объектов</li>
 * </ul>
 */
@Entity
@Table(name = "users") // Явно указываем имя таблицы ("user" — зарезервированное слово в PostgreSQL)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    /**
     * UUID — безопаснее чем auto-increment (BIGINT):
     * - Нельзя угадать ID другого пользователя (1, 2, 3... vs случайный UUID)
     * - Можно генерировать на стороне приложения без обращения к БД
     *
     * GenerationType.AUTO — Hibernate сам выберет стратегию генерации.
     * Для UUID в PostgreSQL это будет gen_random_uuid().
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    /**
     * unique=true — Hibernate при validate проверит наличие UNIQUE constraint.
     * nullable=false — NOT NULL. Дублирует SQL-миграцию, но:
     * 1) Hibernate validate проверит соответствие
     * 2) Служит документацией в Java-коде
     */
    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    /**
     * @Enumerated(STRING) — сохраняет в БД строку "USER"/"ADMIN",
     * а не число 0/1 (ORDINAL). Строка надёжнее: если порядок enum изменится,
     * данные в БД не сломаются.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    /**
     * @CreationTimestamp — Hibernate автоматически ставит текущее время при INSERT.
     * updatable=false — запрещает изменение при UPDATE.
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * @UpdateTimestamp — Hibernate автоматически обновляет время при каждом UPDATE.
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
