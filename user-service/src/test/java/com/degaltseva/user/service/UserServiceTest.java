package com.degaltseva.user.service;

import com.degaltseva.user.dto.CreateUserRequest;
import com.degaltseva.user.dto.UpdateUserRequest;
import com.degaltseva.user.dto.UserResponse;
import com.degaltseva.user.entity.Role;
import com.degaltseva.user.entity.User;
import com.degaltseva.user.exception.EmailAlreadyExistsException;
import com.degaltseva.user.exception.UserNotFoundException;
import com.degaltseva.user.mapper.UserMapper;
import com.degaltseva.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit-тесты для UserService.
 * <p>
 * @ExtendWith(MockitoExtension.class) — подключает Mockito к JUnit 5.
 * Позволяет использовать @Mock и @InjectMocks.
 * <p>
 * @Mock — создаёт "подделку" (mock) класса. Методы мока по умолчанию
 * возвращают null/0/false. Мы задаём поведение через when(...).thenReturn(...).
 * <p>
 * @InjectMocks — создаёт реальный экземпляр UserService и внедряет в него моки.
 * <p>
 * Используем AssertJ (assertThat) вместо стандартного JUnit assertEquals,
 * потому что он читается как английский: assertThat(actual).isEqualTo(expected).
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    // === Тестовые данные — вынесены, чтобы не дублировать в каждом тесте ===

    private final UUID userId = UUID.randomUUID();

    private User createTestUser() {
        return User.builder()
                .id(userId)
                .email("test@example.com")
                .password("password123")
                .firstName("Иван")
                .lastName("Иванов")
                .role(Role.USER)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private UserResponse createTestResponse() {
        return UserResponse.builder()
                .id(userId)
                .email("test@example.com")
                .firstName("Иван")
                .lastName("Иванов")
                .role(Role.USER)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    // ==================== createUser ====================

    @Test
    @DisplayName("createUser — успешное создание пользователя")
    void createUser_Success() {
        // given — подготовка: задаём поведение моков
        CreateUserRequest request = CreateUserRequest.builder()
                .email("test@example.com")
                .password("password123")
                .firstName("Иван")
                .lastName("Иванов")
                .build();

        User user = createTestUser();
        UserResponse expectedResponse = createTestResponse();

        // when(...).thenReturn(...) — "когда вызовут этот метод, верни это"
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userMapper.toEntity(request)).thenReturn(user);
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(expectedResponse);

        // when — действие: вызываем тестируемый метод
        UserResponse actualResponse = userService.createUser(request);

        // then — проверка: результат соответствует ожиданиям
        assertThat(actualResponse).isNotNull();
        assertThat(actualResponse.getEmail()).isEqualTo("test@example.com");
        assertThat(actualResponse.getFirstName()).isEqualTo("Иван");

        // verify — проверяем, что моки были вызваны с правильными аргументами
        verify(userRepository).existsByEmail(request.getEmail());
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("createUser — email уже существует → EmailAlreadyExistsException")
    void createUser_EmailAlreadyExists() {
        // given
        CreateUserRequest request = CreateUserRequest.builder()
                .email("existing@example.com")
                .password("password123")
                .firstName("Иван")
                .lastName("Иванов")
                .build();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        // when & then — ожидаем исключение
        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(EmailAlreadyExistsException.class);

        // save() не должен вызываться, если email уже существует
        verify(userRepository, never()).save(any());
    }

    // ==================== getUserById ====================

    @Test
    @DisplayName("getUserById — пользователь найден")
    void getUserById_Success() {
        // given
        User user = createTestUser();
        UserResponse expectedResponse = createTestResponse();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(expectedResponse);

        // when
        UserResponse actualResponse = userService.getUserById(userId);

        // then
        assertThat(actualResponse).isNotNull();
        assertThat(actualResponse.getId()).isEqualTo(userId);
    }

    @Test
    @DisplayName("getUserById — пользователь не найден → UserNotFoundException")
    void getUserById_NotFound() {
        // given
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> userService.getUserById(userId))
                .isInstanceOf(UserNotFoundException.class);
    }

    // ==================== getAllUsers ====================

    @Test
    @DisplayName("getAllUsers — возвращает список пользователей")
    void getAllUsers_Success() {
        // given
        User user = createTestUser();
        UserResponse response = createTestResponse();

        when(userRepository.findAll()).thenReturn(List.of(user));
        when(userMapper.toResponse(user)).thenReturn(response);

        // when
        List<UserResponse> result = userService.getAllUsers();

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEmail()).isEqualTo("test@example.com");
    }

    // ==================== updateUser ====================

    @Test
    @DisplayName("updateUser — успешное обновление имени и фамилии")
    void updateUser_Success() {
        // given
        User user = createTestUser();
        UpdateUserRequest request = UpdateUserRequest.builder()
                .firstName("Пётр")
                .lastName("Петров")
                .build();

        UserResponse expectedResponse = UserResponse.builder()
                .id(userId)
                .email("test@example.com")
                .firstName("Пётр")
                .lastName("Петров")
                .role(Role.USER)
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toResponse(any(User.class))).thenReturn(expectedResponse);

        // when
        UserResponse actualResponse = userService.updateUser(userId, request);

        // then
        assertThat(actualResponse.getFirstName()).isEqualTo("Пётр");
        assertThat(actualResponse.getLastName()).isEqualTo("Петров");
    }

    @Test
    @DisplayName("updateUser — пользователь не найден → UserNotFoundException")
    void updateUser_NotFound() {
        // given
        UpdateUserRequest request = UpdateUserRequest.builder()
                .firstName("Пётр")
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> userService.updateUser(userId, request))
                .isInstanceOf(UserNotFoundException.class);
    }

    // ==================== deleteUser ====================

    @Test
    @DisplayName("deleteUser — успешное удаление")
    void deleteUser_Success() {
        // given
        when(userRepository.existsById(userId)).thenReturn(true);

        // when
        userService.deleteUser(userId);

        // then — проверяем, что deleteById был вызван ровно 1 раз
        verify(userRepository, times(1)).deleteById(userId);
    }

    @Test
    @DisplayName("deleteUser — пользователь не найден → UserNotFoundException")
    void deleteUser_NotFound() {
        // given
        when(userRepository.existsById(userId)).thenReturn(false);

        // when & then
        assertThatThrownBy(() -> userService.deleteUser(userId))
                .isInstanceOf(UserNotFoundException.class);

        verify(userRepository, never()).deleteById(any());
    }
}
