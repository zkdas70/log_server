package com.zkdas.log_server.web.form;

import com.zkdas.log_server.validators.limit_validator.valid_username.ValidUsername;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

/**
 * Модель формы логина для передачи данных с веб-страницы на сервер.
 * <p>
 * Используется для валидации входных данных пользователя при авторизации.
 */
public class LoginForm {

    /**
     * Имя пользователя (логин).
     * <p>
     * Обязательное поле. Валидируется аннотацией {@link NotEmpty}.
     */
    @NotEmpty(message = "Введите логин")
    @Getter @Setter
    @ValidUsername
    private String username;

    /**
     * Пароль пользователя.
     * <p>
     * Обязательное поле. Валидируется аннотацией {@link NotEmpty}.
     */
    @NotEmpty(message = "Введите пароль")
    @Getter @Setter
    private String password;
}
