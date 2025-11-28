package com.zkdas.log_server.web.service;


import java.security.SecureRandom;

/**
 * Сервис для генерации криптографически стойких токенов.
 * <p>
 * Формирует строку фиксированной длины из набора допустимых символов.
 * Используется класс {@link SecureRandom} для обеспечения достаточного уровня случайности.
 * Реализован как Singleton с двойной проверкой. Если бы не задние, как сервис, являлся-бы сингл тоном и обеспечивал бы большую скорость доступа, и удобство управления
 */
// TODO добавить шифрование для токенов
public class TokenGenerator {
    // экземпляр Singleton
    private static volatile TokenGenerator _instance;

    // набор символов, которые могут использоваться при генерации токена
    private static final String _CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()-_=+[]{}|;:,.<>?";
    // длина формируемого токена
    private static final int _STRING_LENGTH = 100;

    // криптографически стойкий генератор случайных чисел
    private final SecureRandom _secure_random;

    // приватный конструктор
    private TokenGenerator() {
        this._secure_random = new SecureRandom();
    }

    /**
     * Получение единственного экземпляра класса.
     * <p>
     * Используется двойная проверка для потокобезопасности.
     *
     * @return экземпляр TokenGenerator
     */
    public static TokenGenerator get_instance() {
        if (_instance == null) {
            synchronized (TokenGenerator.class) {
                if (_instance == null) {
                    _instance = new TokenGenerator();
                }
            }
        }
        return _instance;
    }

    /**
     * Генерирует случайный токен фиксированной длины.
     *
     * @return сгенерированная строка токена
     */
    public String generate_token() {
        StringBuilder string_builder = new StringBuilder(_STRING_LENGTH);

        for (int i = 0; i < _STRING_LENGTH; i++) {
            int random_index = this._secure_random.nextInt(_CHARACTERS.length());
            string_builder.append(_CHARACTERS.charAt(random_index));
        }

        return string_builder.toString();
    }
}

