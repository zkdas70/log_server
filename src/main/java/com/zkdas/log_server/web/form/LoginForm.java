package com.zkdas.log_server.web.form;

import com.zkdas.log_server.validators.valid_username.ValidUsername;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

/**
 * Модель формы логина для передачи данных с веб-страницы на сервер.
 * <p>
 * Используется для валидации входных данных пользователя при авторизации.
 */
public class LoginForm extends BaseAuthenticationForm{

    /**
     * Имя пользователя (логин).
     * <p>
     * Обязательное поле. Валидируется аннотацией {@link NotEmpty}.
     */
    @NotEmpty(message = "Введите логин")
    @Getter @Setter
    @ValidUsername
    private String username;
}
