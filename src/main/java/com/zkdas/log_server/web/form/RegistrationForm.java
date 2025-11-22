package com.zkdas.log_server.web.form;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Модель формы регистрации для передачи данных с веб-страницы на сервер.
 * <p>
 * Используется для валидации данных при создании нового пользователя.
 */
@Setter
@Getter
public class RegistrationForm {
    // геттеры и сеттеры
    /**
     * Логин пользователя.
     * <p>
     * Обязательное поле. Валидируется аннотацией {@link NotEmpty}.
     */
    @NotEmpty(message = "Логин обязателен")
    private String username;

    /**
     * Пароль пользователя.
     * <p>
     * Обязательное поле. Должен быть не меньше 10 символов.
     * Валидируется аннотациями {@link NotEmpty} и {@link Size}.
     */
    @NotEmpty(message = "Пароль обязателен")
    @Size(min = 10, message = "Пароль должен быть не меньше 10 символов")
    private String password;

    /**
     * Подтверждение пароля.
     * <p>
     * Обязательное поле. Используется для проверки совпадения с основным паролем.
     */
    @NotEmpty(message = "Повторите пароль")
    private String confirm_password;

}
