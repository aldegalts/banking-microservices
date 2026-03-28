-- V1: Создание таблицы пользователей
-- Flyway выполнит этот скрипт автоматически при первом старте приложения.

CREATE TABLE users (
    -- UUID вместо BIGINT — безопаснее (нельзя угадать ID другого пользователя)
    -- gen_random_uuid() — встроенная функция PostgreSQL для генерации UUID
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,

    -- Роль хранится как строка. Enum в PostgreSQL — удобен, но сложнее мигрировать
    -- при добавлении новых ролей. VARCHAR гибче для начала.
    role VARCHAR(20) NOT NULL DEFAULT 'USER',

    -- Временные метки — created_at заполняется при INSERT, updated_at — при UPDATE
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

-- Индекс на email — ускоряет поиск при логине (WHERE email = ?)
-- UNIQUE constraint уже создаёт индекс, но явный индекс делает намерение очевидным
