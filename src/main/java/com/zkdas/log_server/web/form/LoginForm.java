package com.zkdas.log_server.web.form;

import jakarta.validation.constraints.NotEmpty;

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
    private String username;

    /**
     * Пароль пользователя.
     * <p>
     * Обязательное поле. Валидируется аннотацией {@link NotEmpty}.
     */
    @NotEmpty(message = "Введите пароль")
    private String password;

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
}
