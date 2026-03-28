package com.degaltseva.user.dto;

import com.degaltseva.user.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO для ответа клиенту.
 * <p>
 * Обрати внимание — здесь НЕТ поля password.
 * Это главная причина использования DTO: мы контролируем,
 * какие данные уходят наружу. Entity содержит пароль,
 * но клиент его никогда не увидит.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private Role role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
