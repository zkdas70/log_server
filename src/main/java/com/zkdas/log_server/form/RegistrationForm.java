package com.zkdas.log_server.form;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public class RegistrationForm {

    @NotEmpty(message = "Логин обязателен")
    private String username;

    @NotEmpty(message = "Пароль обязателен")
    @Size(min = 6, message = "Пароль должен быть не меньше 6 символов")
    private String password;

    @NotEmpty(message = "Повторите пароль")
    private String confirmPassword;

    // геттеры и сеттеры
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
