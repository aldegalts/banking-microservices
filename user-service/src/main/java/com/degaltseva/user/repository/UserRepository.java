package com.degaltseva.user.repository;

import com.degaltseva.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository — интерфейс доступа к таблице users.
 * <p>
 * Наследуя JpaRepository, мы получаем готовые методы:
 * - save(User) — INSERT или UPDATE
 * - findById(UUID) — SELECT по ID
 * - findAll() — SELECT все записи
 * - deleteById(UUID) — DELETE по ID
 * - count() — COUNT(*)
 * и другие.
 * <p>
 * Кастомные методы — Spring Data генерирует SQL по имени метода:
 * findByEmail → SELECT * FROM users WHERE email = ?
 * existsByEmail → SELECT COUNT(*) > 0 FROM users WHERE email = ?
 */
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Поиск пользователя по email.
     * Optional — чтобы явно обработать случай "не найден" (вместо null).
     */
    Optional<User> findByEmail(String email);

    /**
     * Проверка существования пользователя с таким email.
     * Используем перед созданием, чтобы вернуть 409 Conflict вместо ошибки БД.
     */
    boolean existsByEmail(String email);
}
