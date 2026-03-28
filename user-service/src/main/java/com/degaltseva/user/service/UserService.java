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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Сервисный слой — бизнес-логика управления пользователями.
 * <p>
 * Правило: Controller никогда не обращается к Repository напрямую.
 * Вся логика (проверки, трансформации, правила) — здесь.
 *
 * <p>@RequiredArgsConstructor (Lombok) — генерирует конструктор для final-полей.
 * Spring внедряет зависимости через этот конструктор (constructor injection).
 * Это предпочтительнее @Autowired на полях, потому что:
 * 1) Поля можно сделать final (иммутабельность)
 * 2) Легче тестировать (передаём моки через конструктор)
 *
 * <p>@Transactional(readOnly = true) на уровне класса — все методы по умолчанию
 * работают в read-only транзакции (Hibernate оптимизирует: не делает dirty-checking).
 * Методы, которые изменяют данные, переопределяют @Transactional без readOnly.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    /**
     * Создание пользователя.
     * @Transactional без readOnly — метод изменяет данные (INSERT).
     */
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        // Проверяем уникальность email ДО сохранения.
        // Лучше вернуть понятную ошибку 409, чем дать БД выбросить ConstraintViolationException.
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(request.getEmail());
        }

        User user = userMapper.toEntity(request);
        user.setRole(Role.USER); // Новый пользователь всегда USER

        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    public UserResponse getUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        return userMapper.toResponse(user);
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    /**
     * Обновление пользователя (частичное).
     * Обновляем только те поля, которые переданы (не null).
     */
    @Transactional
    public UserResponse updateUser(UUID id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        // Обновляем только переданные поля (partial update)
        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }

        // save() не обязателен — Hibernate автоматически обнаруживает изменения
        // в managed entity и делает UPDATE при commit транзакции (dirty checking).
        // Но явный save() делает намерение очевидным.
        User updatedUser = userRepository.save(user);
        return userMapper.toResponse(updatedUser);
    }

    @Transactional
    public void deleteUser(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        userRepository.deleteById(id);
    }
}
