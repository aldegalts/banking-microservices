package com.degaltseva.user.mapper;

import com.degaltseva.user.dto.CreateUserRequest;
import com.degaltseva.user.dto.UserResponse;
import com.degaltseva.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * MapStruct маппер — конвертирует Entity <-> DTO.
 * <p>
 * При компиляции MapStruct сгенерирует класс UserMapperImpl,
 * который просто вызывает getters/setters:
 * <pre>
 *     user.setEmail(request.getEmail());
 *     user.setFirstName(request.getFirstName());
 *     ...
 * </pre>
 * <p>
 * componentModel = SPRING — сгенерированный класс будет помечен @Component,
 * и Spring сможет его внедрить через @Autowired / конструктор.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    /**
     * CreateUserRequest → User Entity.
     * MapStruct автоматически маппит поля с одинаковыми именами:
     * request.email → user.email, request.firstName → user.firstName и т.д.
     * Поля, которых нет в DTO (id, role, createdAt) — останутся null.
     */
    User toEntity(CreateUserRequest request);

    /**
     * User Entity → UserResponse DTO.
     * Поле password НЕ попадёт в ответ, потому что в UserResponse его нет.
     */
    UserResponse toResponse(User user);
}
