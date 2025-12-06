package com.zkdas.log_server.web.form;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

public class BaseAuthenticationForm {
    /**
     * Пароль пользователя.
     * <p>
     * Обязательное поле. Валидируется аннотацией {@link NotEmpty}.
     */
    @NotEmpty(message = "Введите пароль")
    @Getter
    @Setter
    private String password;
}
