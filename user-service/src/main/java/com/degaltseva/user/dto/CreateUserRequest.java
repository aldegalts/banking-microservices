package com.degaltseva.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для создания пользователя.
 * <p>
 * Аннотации валидации (@NotBlank, @Email, @Size) проверяются автоматически,
 * когда в контроллере параметр помечен @Valid.
 * Если валидация не прошла — Spring выбросит MethodArgumentNotValidException,
 * которую мы перехватим в GlobalExceptionHandler и вернём 400 с описанием ошибок.
 *
 * <p>@Data от Lombok = @Getter + @Setter + @ToString + @EqualsAndHashCode
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateUserRequest {

    @NotBlank(message = "Email обязателен")
    @Email(message = "Некорректный формат email")
    private String email;

    @NotBlank(message = "Пароль обязателен")
    @Size(min = 6, max = 100, message = "Пароль должен содержать от 6 до 100 символов")
    private String password;

    @NotBlank(message = "Имя обязательно")
    @Size(max = 100, message = "Имя не должно превышать 100 символов")
    private String firstName;

    @NotBlank(message = "Фамилия обязательна")
    @Size(max = 100, message = "Фамилия не должна превышать 100 символов")
    private String lastName;
}
