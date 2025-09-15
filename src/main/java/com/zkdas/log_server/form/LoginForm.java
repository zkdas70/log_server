package com.zkdas.log_server.form;

import jakarta.validation.constraints.NotEmpty;

public class LoginForm {

    @NotEmpty(message = "Введите логин")
    private String username;

    @NotEmpty(message = "Введите пароль")
    private String password;

    // геттеры и сеттеры
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
