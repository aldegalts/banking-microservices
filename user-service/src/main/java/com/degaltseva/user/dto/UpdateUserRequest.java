package com.degaltseva.user.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для обновления пользователя.
 * <p>
 * Обновлять можно только имя и фамилию.
 * Email и пароль не меняются через этот эндпоинт
 * (смена пароля — отдельная операция в Security).
 * <p>
 * Поля nullable — если поле не передано (null), оно не обновляется.
 * Валидация @Size срабатывает только если значение не null.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateUserRequest {

    @Size(max = 100, message = "Имя не должно превышать 100 символов")
    private String firstName;

    @Size(max = 100, message = "Фамилия не должна превышать 100 символов")
    private String lastName;
}
