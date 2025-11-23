package com.zkdas.log_server.web.service;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;

/**
 * Сервис для генерации криптографически стойких токенов.
 * <p>
 * Формирует строку фиксированной длины из набора допустимых символов.
 * Используется класс {@link SecureRandom} для обеспечения достаточного уровня случайности.
 */
@Service // TODO добавить шифрование для токенов
public class TokenGenerator {
    /**
     * Набор символов, которые могут использоваться при генерации токена.
     */
    private static final String _CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()-_=+[]{}|;:,.<>?";
    /**
     * Длина формируемого токена.
     */
    private static final int _STRING_LENGTH = 100; // TODO вынести в конфиг

    /**
     * Генерирует случайный токен фиксированной длины.
     * <p>
     * Каждый символ выбирается на основе криптографически стойкого генератора случайных чисел.
     *
     * @return сгенерированная строка токена
     */
    public String generate_token() {
        SecureRandom secure_random = new SecureRandom();
        StringBuilder string_builder = new StringBuilder(_STRING_LENGTH);

        for (int i = 0; i < _STRING_LENGTH; i++) {
            int random_index = secure_random.nextInt(_CHARACTERS.length());
            string_builder.append(_CHARACTERS.charAt(random_index));
        }

        return string_builder.toString();
    };
}
