package com.zkdas.log_server.web.form;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

/**
 * Модель формы регистрации для передачи данных с веб-страницы на сервер.
 * <p>
 * Используется для валидации данных при создании нового пользователя.
 */
public class RegistrationForm {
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
    private String confirmPassword;

    // геттеры и сеттеры
    public String getUsername() {
        return this.username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return this.confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
