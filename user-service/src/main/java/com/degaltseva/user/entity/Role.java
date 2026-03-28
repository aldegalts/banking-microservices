package com.degaltseva.user.entity;

/**
 * Роли пользователей в системе.
 * Хранятся в БД как строки (EnumType.STRING в Entity).
 */
public enum Role {
    USER,
    ADMIN
}
